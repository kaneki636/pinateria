package org.jsp.LoginAndRegister.Controller;

import org.jsp.LoginAndRegister.Entity.UsuarioCliente;
import org.jsp.LoginAndRegister.Repository.ClienteRepository;
import org.jsp.LoginAndRegister.Repository.RolRepository;
import org.jsp.LoginAndRegister.Repository.UsuarioClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/usuarios")
public class UsuarioClienteController {

    @Autowired
    private UsuarioClienteRepository usuarioRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private RolRepository rolRepository;

    // LISTAR
    @GetMapping
    public String listarUsuarios(Model model) {
        configurarModelo(model, new UsuarioCliente(), false);
        return "usuarios";
    }

    // GUARDAR
    @PostMapping("/guardar")
    public String guardarUsuario(@ModelAttribute UsuarioCliente usuario, Model model) {
        try {
            // Validación contraseña
            if (usuario.getIdUsuario() != null
                    && (usuario.getContrasena() == null || usuario.getContrasena().isEmpty())) {
                // Edición sin cambio de clave
                Optional<UsuarioCliente> actual = usuarioRepository.findById(usuario.getIdUsuario());
                if (actual.isPresent()) {
                    usuario.setContrasena(actual.get().getContrasena());
                }
            } else {
                // Nuevo o cambio de clave
                if (usuario.getContrasena() == null || usuario.getContrasena().isEmpty()) {
                    usuario.setContrasena("{noop}123456");
                } else if (!usuario.getContrasena().startsWith("{")) {
                    usuario.setContrasena("{noop}" + usuario.getContrasena());
                }
            }

            usuarioRepository.save(usuario);
            return "redirect:/usuarios";
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            model.addAttribute("error", "Error: El nombre de usuario ya está en uso.");
            configurarModelo(model, usuario, false);
            return "usuarios";
        } catch (Exception e) {
            model.addAttribute("error", "Error inesperado: " + e.getMessage());
            configurarModelo(model, usuario, false);
            return "usuarios";
        }
    }

    // EDITAR
    @GetMapping("/editar/{id}")
    public String editarUsuario(@PathVariable Long id, Model model) {
        Optional<UsuarioCliente> usuario = usuarioRepository.findById(id);
        if (usuario.isPresent()) {
            configurarModelo(model, usuario.get(), false);
            return "usuarios";
        }
        return "redirect:/usuarios";
    }

    // VER
    @GetMapping("/ver/{id}")
    public String verUsuario(@PathVariable Long id, Model model) {
        Optional<UsuarioCliente> usuario = usuarioRepository.findById(id);
        if (usuario.isPresent()) {
            configurarModelo(model, usuario.get(), true);
            return "usuarios";
        }
        return "redirect:/usuarios";
    }

    // ELIMINAR
    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id) {
        usuarioRepository.deleteById(id);
        return "redirect:/usuarios";
    }

    // BUSCAR
    @GetMapping("/buscar")
    public String buscarUsuarios(@RequestParam String busqueda, Model model) {
        List<UsuarioCliente> usuarios = usuarioRepository.findAll();
        String query = busqueda.toLowerCase();

        List<UsuarioCliente> filtrados = usuarios.stream()
                .filter(u -> u.getNombreUsuario().toLowerCase().contains(query) ||
                        u.getCliente().getNombres().toLowerCase().contains(query))
                .toList();

        model.addAttribute("listaUsuarios", filtrados);
        model.addAttribute("listaClientes", clienteRepository.findAll());
        model.addAttribute("listaRoles", rolRepository.findAll());
        model.addAttribute("usuario", new UsuarioCliente());
        model.addAttribute("readonly", false);
        return "usuarios";
    }

    private void configurarModelo(Model model, UsuarioCliente usuario, boolean readonly) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("listaUsuarios", usuarioRepository.findAll());
        model.addAttribute("listaClientes", clienteRepository.findAll());
        model.addAttribute("listaRoles", rolRepository.findAll());
        model.addAttribute("readonly", readonly);
    }
}