package org.jsp.LoginAndRegister.Controller;

import jakarta.servlet.http.HttpSession;
import org.jsp.LoginAndRegister.Entity.*;
import org.jsp.LoginAndRegister.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    // Catálogo Público
    @GetMapping("/catalogo")
    public String catalogo(Model model) {
        // Mostrar solo productos activos
        List<Producto> productos = productoRepository.findAll().stream()
                .filter(Producto::getActivo)
                .toList();
        model.addAttribute("productos", productos);
        return "catalogo"; // Crear template
    }

    // Ver Carrito
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Map<Long, Integer> cart = getCartFromSession(session);
        List<Map<String, Object>> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Optional<Producto> p = productoRepository.findById(entry.getKey());
            if (p.isPresent()) {
                Producto prod = p.get();
                BigDecimal subtotal = prod.getPrecio_venta().multiply(new BigDecimal(entry.getValue()));
                total = total.add(subtotal);

                Map<String, Object> item = new HashMap<>();
                item.put("producto", prod);
                item.put("cantidad", entry.getValue());
                item.put("subtotal", subtotal);
                items.add(item);
            }
        }

        model.addAttribute("items", items);
        model.addAttribute("total", total);
        return "cart"; // Crear template
    }

    // Agregar al carrito
    @GetMapping("/add/{id}")
    public String addToCart(@PathVariable Long id, HttpSession session) {
        Map<Long, Integer> cart = getCartFromSession(session);
        cart.put(id, cart.getOrDefault(id, 0) + 1);
        return "redirect:/cart/catalogo";
    }

    // Eliminar del carrito
    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Long id, HttpSession session) {
        Map<Long, Integer> cart = getCartFromSession(session);
        cart.remove(id);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam String metodoPago,
            @RequestParam String clienteNombre,
            @RequestParam String clienteDoc,
            HttpSession session, Model model) {

        Map<Long, Integer> cart = getCartFromSession(session);
        if (cart.isEmpty()) {
            return "redirect:/cart?error=empty";
        }

        // 1. Obtener o Crear Cliente (Simplificado: Si existe doc, usa ese, sino crea)
        Cliente cliente = clienteRepository.findAll().stream()
                .filter(c -> c.getNumero_documento().equals(clienteDoc))
                .findFirst()
                .orElse(null);

        if (cliente == null) {
            cliente = new Cliente();
            cliente.setNombres(clienteNombre);
            cliente.setApellidos("Cliente Web");
            cliente.setNumero_documento(clienteDoc);
            cliente.setTipo_documento("CC");
            cliente.setEmail(clienteDoc + "@web.com"); // Dummy
            cliente.setEstado(true);
            cliente.setFecha_registro(LocalDate.now());
            cliente = clienteRepository.save(cliente);
        }

        // 2. Obtener Empleado (Default Admin o primero activo)
        Empleado empleado = empleadoRepository.findAll().stream()
                .findFirst() // Debería ser un usuario específico para ventas web
                .orElseThrow(() -> new RuntimeException("No hay empleados para asignar venta"));

        // 3. Crear Venta
        Venta venta = new Venta();
        venta.setCliente(cliente);
        venta.setEmpleado(empleado);
        venta.setFecha_venta(LocalDate.now());
        venta.setNumero_factura("WEB-" + System.currentTimeMillis());
        venta.setEstado("pagada"); // Asumimos pago inmediato exitoso
        venta.setMetodo_pago(metodoPago);
        venta.setObservaciones("Venta Web");

        // Calcular Totales
        BigDecimal totalVenta = BigDecimal.ZERO;

        // Guardar Venta primero para tener ID (si estrategia es IDENTITY)
        // Pero necesitamos totales primero? No, JPA guarda y actualiza.
        // Asignaré 0 temporalmente
        venta.setSubtotal(BigDecimal.ZERO);
        venta.setTotal(BigDecimal.ZERO);
        venta = ventaRepository.save(venta);

        // 4. Procesar Detalles y Stock
        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Producto prod = productoRepository.findById(entry.getKey()).orElse(null);
            if (prod != null) {
                // Verificar Stock
                if (prod.getStock_actual() < entry.getValue()) {
                    throw new RuntimeException("Sin stock suficiente para " + prod.getNombre());
                }

                // Descontar Inventario
                prod.setStock_actual(prod.getStock_actual() - entry.getValue());
                productoRepository.save(prod);

                // Crear Detalle
                DetalleVenta detalle = new DetalleVenta();
                detalle.setVenta(venta);
                detalle.setProducto(prod);
                detalle.setCantidad(entry.getValue());
                detalle.setPrecio_unitario(prod.getPrecio_venta());
                BigDecimal subtotal = prod.getPrecio_venta().multiply(new BigDecimal(entry.getValue()));
                detalle.setSubtotal(subtotal);

                detalleVentaRepository.save(detalle);

                totalVenta = totalVenta.add(subtotal);
            }
        }

        // Actualizar Total Venta
        venta.setSubtotal(totalVenta); // Asumiendo subtotal = total por ahora (sin impuestos separados explícitos)
        venta.setTotal(totalVenta);
        ventaRepository.save(venta);

        // Vaciar carrito
        cart.clear();

        return "redirect:/cart/success";
    }

    @GetMapping("/success")
    public String success() {
        return "success"; // Crear template
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getCartFromSession(HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }
}
