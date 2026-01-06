package org.jsp.LoginAndRegister.Controller;

import org.jsp.LoginAndRegister.Entity.Empleado;
import org.jsp.LoginAndRegister.Repository.EmpleadoRepository;
import org.jsp.LoginAndRegister.Repository.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/empleados")
public class EmpleadoController {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private RolRepository rolRepository;

    // LISTAR
    @GetMapping
    public String listarEmpleados(Model model) {
        configurarModelo(model, new Empleado(), false);
        return "empleados";
    }

    // GUARDAR
    @PostMapping("/guardar")
    public String guardarEmpleado(@ModelAttribute Empleado empleado, Model model) {
        try {
            // Lógica de contraseña
            if (empleado.getId_empleado() != null
                    && (empleado.getContrasena_hash() == null || empleado.getContrasena_hash().isEmpty())) {
                // Es una edición y no se ingresó nueva clave, mantener la actual
                Optional<Empleado> actual = empleadoRepository.findById(empleado.getId_empleado());
                if (actual.isPresent()) {
                    empleado.setContrasena_hash(actual.get().getContrasena_hash());
                    // Mantenemos también fecha creación si se pierde
                    if (empleado.getFecha_creacion() == null) {
                        empleado.setFecha_creacion(actual.get().getFecha_creacion());
                    }
                }
            } else {
                // Es creación o cambio de clave
                if (empleado.getContrasena_hash() == null || empleado.getContrasena_hash().isEmpty()) {
                    // Default password "1234"
                    empleado.setContrasena_hash("1234");
                }
                // Si ya tiene contraseña, se guarda tal cual (texto plano)
            }

            if (empleado.getFecha_creacion() == null) {
                empleado.setFecha_creacion(LocalDate.now());
            }

            empleadoRepository.save(empleado);
            return "redirect:/empleados";
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            model.addAttribute("error", "Error: Documento, Email o Usuario ya existen.");
            configurarModelo(model, empleado, false);
            return "empleados";
        } catch (Exception e) {
            model.addAttribute("error", "Error inesperado: " + e.getMessage());
            configurarModelo(model, empleado, false);
            return "empleados";
        }
    }

    // EDITAR
    @GetMapping("/editar/{id}")
    public String editarEmpleado(@PathVariable Long id, Model model) {
        Optional<Empleado> empleado = empleadoRepository.findById(id);
        if (empleado.isPresent()) {
            configurarModelo(model, empleado.get(), false);
            return "empleados";
        }
        return "redirect:/empleados";
    }

    // VER
    @GetMapping("/ver/{id}")
    public String verEmpleado(@PathVariable Long id, Model model) {
        Optional<Empleado> empleado = empleadoRepository.findById(id);
        if (empleado.isPresent()) {
            configurarModelo(model, empleado.get(), true);
            return "empleados";
        }
        return "redirect:/empleados";
    }

    // ELIMINAR (Hard Delete)
    @GetMapping("/eliminar/{id}")
    public String eliminarEmpleado(@PathVariable Long id,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            if (empleadoRepository.existsById(id)) {
                empleadoRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("success", "Empleado eliminado permanentemente.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Empleado no encontrado.");
            }
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    "No se puede eliminar: El empleado tiene ventas registradas.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar: " + e.getMessage());
        }
        return "redirect:/empleados";
    }

    // BUSCAR
    @GetMapping("/buscar")
    public String buscarEmpleados(@RequestParam String busqueda, Model model) {
        List<Empleado> empleados = empleadoRepository.findAll();
        String query = busqueda.toLowerCase();

        List<Empleado> filtrados = empleados.stream()
                .filter(e -> e.getNombres().toLowerCase().contains(query) ||
                        e.getApellidos().toLowerCase().contains(query) ||
                        e.getDocumento_identidad().contains(query) ||
                        e.getNombre_usuario().toLowerCase().contains(query))
                .toList();

        model.addAttribute("listaEmpleados", filtrados);
        model.addAttribute("listaRoles", rolRepository.findAll());
        model.addAttribute("empleado", new Empleado());
        model.addAttribute("readonly", false);
        return "empleados";
    }

    private void configurarModelo(Model model, Empleado empleado, boolean readonly) {
        model.addAttribute("empleado", empleado);
        model.addAttribute("listaEmpleados", empleadoRepository.findAll());
        model.addAttribute("listaRoles", rolRepository.findAll());
        model.addAttribute("readonly", readonly);
    }
}