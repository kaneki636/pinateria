package org.jsp.LoginAndRegister.Controller;

import org.jsp.LoginAndRegister.Entity.Venta;
import org.jsp.LoginAndRegister.Repository.ClienteRepository;
import org.jsp.LoginAndRegister.Repository.EmpleadoRepository;
import org.jsp.LoginAndRegister.Repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/ventas")
public class VentaController {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private org.jsp.LoginAndRegister.Repository.DetalleVentaRepository detalleVentaRepository;

    // LISTAR
    @GetMapping
    public String listarVentas(Model model) {
        configurarModelo(model, new Venta(), false);
        return "ventas";
    }

    // GUARDAR
    @PostMapping("/guardar")
    public String guardarVenta(@ModelAttribute Venta venta, Model model) {
        try {
            if (venta.getFecha_venta() == null) {
                venta.setFecha_venta(LocalDate.now());
            }
            if (venta.getSubtotal() == null) {
                venta.setSubtotal(venta.getTotal()); // Fallback
            }
            ventaRepository.save(venta);
            return "redirect:/ventas";
        } catch (Exception e) {
            model.addAttribute("error", "Error al guardar la venta: " + e.getMessage());
            configurarModelo(model, venta, false);
            return "ventas";
        }
    }

    // EDITAR
    @GetMapping("/editar/{id}")
    public String editarVenta(@PathVariable Long id, Model model) {
        Optional<Venta> venta = ventaRepository.findById(id);
        if (venta.isPresent()) {
            configurarModelo(model, venta.get(), false);
            return "ventas";
        }
        return "redirect:/ventas";
    }

    // VER
    @GetMapping("/ver/{id}")
    public String verVenta(@PathVariable Long id, Model model) {
        Optional<Venta> venta = ventaRepository.findById(id);
        if (venta.isPresent()) {
            configurarModelo(model, venta.get(), true);
            // Cargar detalles
            model.addAttribute("detalles", detalleVentaRepository.findByVentaId(id));
            return "ventas";
        }
        return "redirect:/ventas";
    }

    // ELIMINAR
    @GetMapping("/eliminar/{id}")
    public String eliminarVenta(@PathVariable Long id,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            // 1. Eliminar detalles primero (Cascade manual)
            List<org.jsp.LoginAndRegister.Entity.DetalleVenta> detalles = detalleVentaRepository.findByVentaId(id);
            detalleVentaRepository.deleteAll(detalles);

            // 2. Eliminar la venta
            ventaRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Venta eliminada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se puede eliminar la venta: " + e.getMessage());
        }
        return "redirect:/ventas";
    }

    // BUSCAR
    @GetMapping("/buscar")
    public String buscarVentas(@RequestParam String busqueda, Model model) {
        List<Venta> ventas = ventaRepository.findAll();
        String query = busqueda.toLowerCase();

        List<Venta> filtradas = ventas.stream()
                .filter(v -> v.getNumero_factura().toLowerCase().contains(query) ||
                        v.getCliente().getNombres().toLowerCase().contains(query) ||
                        v.getEmpleado().getNombres().toLowerCase().contains(query))
                .toList();

        model.addAttribute("listaVentas", filtradas);
        model.addAttribute("listaClientes", clienteRepository.findAll());
        model.addAttribute("listaEmpleados", empleadoRepository.findAll());
        model.addAttribute("venta", new Venta());
        model.addAttribute("readonly", false);
        return "ventas";
    }

    private void configurarModelo(Model model, Venta venta, boolean readonly) {
        model.addAttribute("venta", venta);
        model.addAttribute("listaVentas", ventaRepository.findAll());
        model.addAttribute("listaClientes", clienteRepository.findAll());
        model.addAttribute("listaEmpleados", empleadoRepository.findAll());
        model.addAttribute("readonly", readonly);
    }
}