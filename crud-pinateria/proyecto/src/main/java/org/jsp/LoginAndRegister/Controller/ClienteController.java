package org.jsp.LoginAndRegister.Controller;

import org.jsp.LoginAndRegister.Entity.Cliente;
import org.jsp.LoginAndRegister.Repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteRepository clienteRepository;

    // LISTAR
    @GetMapping
    public String listarClientes(Model model) {
        configurarModelo(model, new Cliente(), false);
        return "clientes";
    }

    // GUARDAR
    @PostMapping("/guardar")
    public String guardarCliente(@ModelAttribute Cliente cliente, Model model) {
        try {
            if (cliente.getFecha_registro() == null) {
                cliente.setFecha_registro(LocalDate.now());
            }
            clienteRepository.save(cliente);
            return "redirect:/clientes";
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            model.addAttribute("error", "Error: El documento o email ya están registrados en el sistema.");
            configurarModelo(model, cliente, false);
            return "clientes";
        } catch (Exception e) {
            model.addAttribute("error", "Ocurrió un error inesperado: " + e.getMessage());
            configurarModelo(model, cliente, false);
            return "clientes";
        }
    }

    // EDITAR
    @GetMapping("/editar/{id}")
    public String editarCliente(@PathVariable Long id, Model model) {
        Optional<Cliente> cliente = clienteRepository.findById(id);
        if (cliente.isPresent()) {
            configurarModelo(model, cliente.get(), false);
            return "clientes";
        }
        return "redirect:/clientes";
    }

    // VER
    @GetMapping("/ver/{id}")
    public String verCliente(@PathVariable Long id, Model model) {
        Optional<Cliente> cliente = clienteRepository.findById(id);
        if (cliente.isPresent()) {
            configurarModelo(model, cliente.get(), true);
            return "clientes";
        }
        return "redirect:/clientes";
    }

    // ELIMINAR
    @GetMapping("/eliminar/{id}")
    public String eliminarCliente(@PathVariable Long id) {
        clienteRepository.deleteById(id);
        return "redirect:/clientes";
    }

    // BUSCAR
    @GetMapping("/buscar")
    public String buscarClientes(@RequestParam String busqueda, Model model) {
        List<Cliente> clientes = clienteRepository.findAll();
        String query = busqueda.toLowerCase();

        List<Cliente> filtrados = clientes.stream()
                .filter(c -> c.getNombres().toLowerCase().contains(query) ||
                        c.getApellidos().toLowerCase().contains(query) ||
                        c.getNumero_documento().contains(query) ||
                        c.getEmail().toLowerCase().contains(query))
                .toList();

        model.addAttribute("listaClientes", filtrados);
        model.addAttribute("cliente", new Cliente());
        model.addAttribute("readonly", false);
        return "clientes";
    }

    private void configurarModelo(Model model, Cliente cliente, boolean readonly) {
        model.addAttribute("cliente", cliente);
        model.addAttribute("listaClientes", clienteRepository.findAll());
        model.addAttribute("readonly", readonly);
    }
}