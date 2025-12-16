package org.jsp.LoginAndRegister.Controller;

import org.jsp.LoginAndRegister.Entity.Rol;
import org.jsp.LoginAndRegister.Repository.ClienteRepository;
import org.jsp.LoginAndRegister.Repository.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
public class LoginController {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private org.jsp.LoginAndRegister.Repository.ProductoRepository productoRepository;

    @Autowired
    private org.jsp.LoginAndRegister.Repository.VentaRepository ventaRepository;

    @Autowired
    private org.jsp.LoginAndRegister.Repository.EmpleadoRepository empleadoRepository;

    // Mostrar página de login
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // Registro - Página
    @GetMapping("/register")
    public String registerPage() {
        return "registro";
    }

    // Registro - Proceso
    @PostMapping("/register")
    public String processRegister(@RequestParam String firstname,
            @RequestParam String lastname,
            @RequestParam String numeroDocumento,
            @RequestParam String email,
            @RequestParam String password,
            Model model) {
        try {
            // BUSCAR/CREAR ROL EMPLEADO (O CLIENTE SI SE PREFIERE, PERO SOLICITÓ GUARDAR EN
            // EMPLEADO)
            // Asumiremos rol EMPLEADO para que pueda loguear si la seguridad busca
            // empleados
            Rol rolDefault = rolRepository.findAll().stream()
                    .filter(r -> r.getNombre_rol().equalsIgnoreCase("EMPLEADO")) // O "CLIENTE" si existe rol cliente
                                                                                 // para empleados
                    .findFirst()
                    .orElse(null);

            if (rolDefault == null) {
                // Fallback a rol CLIENTE si existe
                rolDefault = rolRepository.findAll().stream()
                        .filter(r -> r.getNombre_rol().equalsIgnoreCase("CLIENTE"))
                        .findFirst().orElse(null);
            }

            if (rolDefault == null && !rolRepository.findAll().isEmpty()) {
                rolDefault = rolRepository.findAll().get(0);
            }

            // CREAR EMPLEADO
            org.jsp.LoginAndRegister.Entity.Empleado empleado = new org.jsp.LoginAndRegister.Entity.Empleado();
            empleado.setNombres(firstname);
            empleado.setApellidos(lastname);
            empleado.setTipo_documento("CC");
            empleado.setDocumento_identidad(numeroDocumento);
            empleado.setEmail(email);
            empleado.setNombre_usuario(email); // Usamos email como user por defecto
            empleado.setContrasena_hash("{noop}" + password);
            empleado.setFecha_contratacion(LocalDate.now());
            empleado.setFecha_creacion(LocalDate.now());
            empleado.setEstado(true);
            empleado.setRol(rolDefault);

            // Validar unicidad (simple trylogic)
            if (empleadoRepository.findByNombreUsuario(email).isPresent()) {
                return "redirect:/register?error=true&msg=UserExists";
            }

            empleadoRepository.save(empleado);

            return "redirect:/login?registered=true";

        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/register?error=true";
        }
    }

    // Dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model, org.springframework.security.core.Authentication auth) {
        // Lógica de redirección por rol
        if (auth != null) {
            String role = auth.getAuthorities().stream()
                    .findFirst().get().getAuthority();

            if (role.equals("ROLE_EMPLEADO")) {
                model.addAttribute("cantProductos", productoRepository.count());
                model.addAttribute("cantVentas", ventaRepository.count());
                model.addAttribute("cantClientes", clienteRepository.count());
                return "dashboard-empleado";
            } else if (role.equals("ROLE_CLIENTE")) {
                // Para clientes, podríamos cargar sus pedidos recientes
                // UsuarioCliente usuario = ... obtener por auth.getName()
                return "dashboard-cliente";
            }
        }

        // Default: ADMIN
        // Contadores dinámicos
        model.addAttribute("cantProductos", productoRepository.count());
        model.addAttribute("cantClientes", clienteRepository.count());
        model.addAttribute("cantEmpleados", empleadoRepository.count());
        model.addAttribute("cantVentas", ventaRepository.count());
        model.addAttribute("cantRoles", rolRepository.count());
        return "dashboard-pinata";
    }

    // Redirección root
    @GetMapping("/")
    public String root() {
        return "index";
    }
}