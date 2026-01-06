package org.jsp.LoginAndRegister.Controller;

import org.jsp.LoginAndRegister.Entity.Pedido;
import org.jsp.LoginAndRegister.Repository.ClienteRepository;
import org.jsp.LoginAndRegister.Repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private org.jsp.LoginAndRegister.Repository.DetallePedidoRepository detallePedidoRepository;

    @GetMapping("/mis-pedidos")
    public String misPedidos(Model model, java.security.Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        String email = principal.getName();

        // Fetch all bought items directly
        List<org.jsp.LoginAndRegister.Entity.DetallePedido> misDetalles = detallePedidoRepository
                .findByPedido_Cliente_Email(email);

        // Calculate total spent from details
        double totalGastado = misDetalles.stream()
                .mapToDouble(d -> d.getSubtotal().doubleValue())
                .sum();

        model.addAttribute("listaDetalles", misDetalles);
        model.addAttribute("totalGastado", totalGastado);
        return "mis-pedidos";
    }

    // LISTAR
    @GetMapping
    public String listarPedidos(Model model) {
        configurarModelo(model, new Pedido(), false);
        return "pedidos";
    }

    // GUARDAR
    @PostMapping("/guardar")
    public String guardarPedido(@ModelAttribute Pedido pedido) {
        if (pedido.getFecha_pedido() == null) {
            pedido.setFecha_pedido(LocalDate.now());
        }
        pedidoRepository.save(pedido);
        return "redirect:/pedidos";
    }

    // EDITAR
    @GetMapping("/editar/{id}")
    public String editarPedido(@PathVariable Long id, Model model) {
        Optional<Pedido> pedido = pedidoRepository.findById(id);
        if (pedido.isPresent()) {
            configurarModelo(model, pedido.get(), false);
            return "pedidos";
        }
        return "redirect:/pedidos";
    }

    // VER
    @GetMapping("/ver/{id}")
    public String verPedido(@PathVariable Long id, Model model) {
        Optional<Pedido> pedido = pedidoRepository.findById(id);
        if (pedido.isPresent()) {
            configurarModelo(model, pedido.get(), true);
            // Cargar detalles
            model.addAttribute("detalles", detallePedidoRepository.findByPedidoId(id));
            return "pedidos";
        }
        return "redirect:/pedidos";
    }

    // ELIMINAR
    @GetMapping("/eliminar/{id}")
    public String eliminarPedido(@PathVariable Long id) {
        pedidoRepository.deleteById(id);
        return "redirect:/pedidos";
    }

    // BUSCAR
    @GetMapping("/buscar")
    public String buscarPedidos(@RequestParam String busqueda, Model model) {
        List<Pedido> pedidos = pedidoRepository.findAll();
        String query = busqueda.toLowerCase();

        List<Pedido> filtrados = pedidos.stream()
                .filter(p -> p.getNumero_pedido().toLowerCase().contains(query) ||
                        p.getCliente().getNombres().toLowerCase().contains(query) ||
                        p.getEstado().toLowerCase().contains(query))
                .toList();

        model.addAttribute("listaPedidos", filtrados);
        model.addAttribute("listaClientes", clienteRepository.findAll());
        model.addAttribute("pedido", new Pedido());
        model.addAttribute("readonly", false);
        return "pedidos";
    }

    private void configurarModelo(Model model, Pedido pedido, boolean readonly) {
        model.addAttribute("pedido", pedido);
        model.addAttribute("listaPedidos", pedidoRepository.findAll());
        model.addAttribute("listaClientes", clienteRepository.findAll());
        model.addAttribute("readonly", readonly);
    }
}