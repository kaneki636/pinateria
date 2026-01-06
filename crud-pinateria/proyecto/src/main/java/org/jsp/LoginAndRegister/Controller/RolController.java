package org.jsp.LoginAndRegister.Controller;

import org.jsp.LoginAndRegister.Entity.Rol;
import org.jsp.LoginAndRegister.Repository.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/roles")
public class RolController {

    @Autowired
    private RolRepository rolRepository;

    // LISTAR
    @GetMapping
    public String listarRoles(Model model) {
        configurarModelo(model, new Rol(), false);
        return "roles";
    }

    // GUARDAR
    @PostMapping("/guardar")
    public String guardarRol(@ModelAttribute Rol rol) {
        rolRepository.save(rol);
        return "redirect:/roles";
    }

    // EDITAR
    @GetMapping("/editar/{id}")
    public String editarRol(@PathVariable Long id, Model model) {
        Optional<Rol> rol = rolRepository.findById(id);
        if (rol.isPresent()) {
            configurarModelo(model, rol.get(), false);
            return "roles";
        }
        return "redirect:/roles";
    }

    // VER
    @GetMapping("/ver/{id}")
    public String verRol(@PathVariable Long id, Model model) {
        Optional<Rol> rol = rolRepository.findById(id);
        if (rol.isPresent()) {
            configurarModelo(model, rol.get(), true);
            return "roles";
        }
        return "redirect:/roles";
    }

    // ELIMINAR
    @GetMapping("/eliminar/{id}")
    public String eliminarRol(@PathVariable Long id) {
        rolRepository.deleteById(id);
        return "redirect:/roles";
    }

    // BUSCAR
    @GetMapping("/buscar")
    public String buscarRoles(@RequestParam String busqueda, Model model) {
        List<Rol> roles = rolRepository.findAll();
        String query = busqueda.toLowerCase();

        List<Rol> filtrados = roles.stream()
                .filter(r -> r.getNombre_rol().toLowerCase().contains(query))
                .toList();

        model.addAttribute("listaRoles", filtrados);
        model.addAttribute("rol", new Rol());
        model.addAttribute("readonly", false);
        return "roles";
    }

    private void configurarModelo(Model model, Rol rol, boolean readonly) {
        model.addAttribute("rol", rol);
        model.addAttribute("listaRoles", rolRepository.findAll());
        model.addAttribute("readonly", readonly);
    }
}