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

    @Autowired
    private org.jsp.LoginAndRegister.Repository.UsuarioClienteRepository usuarioClienteRepository;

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
            // 1. Validar si ya existe el usuario (Email o Documento)
            if (usuarioClienteRepository.findByNombreUsuario(email).isPresent() ||
                    clienteRepository.findByEmail(email).isPresent()) {
                return "redirect:/register?error=true&msg=UserExists";
            }

            // 2. Buscar/Crear Rol CLIENTE
            Rol rolCliente = rolRepository.findAll().stream()
                    .filter(r -> r.getNombre_rol().equalsIgnoreCase("CLIENTE"))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Rol CLIENTE no encontrado"));

            // 3. Crear Entidad CLIENTE (Datos personales)
            org.jsp.LoginAndRegister.Entity.Cliente cliente = new org.jsp.LoginAndRegister.Entity.Cliente();
            cliente.setNombres(firstname);
            cliente.setApellidos(lastname);
            cliente.setNumero_documento(numeroDocumento);
            cliente.setTipo_documento("CC"); // Default
            cliente.setEmail(email);
            cliente.setEstado(true);
            cliente.setFecha_registro(LocalDate.now());
            cliente.setPassword(password); // GUARDAR CONTRASEÑA EN CLIENTE TAMBIÉN

            cliente = clienteRepository.save(cliente); // Guardamos Cliente primero

            // 4. Crear Entidad USUARIO_CLIENTE (Credenciales)
            org.jsp.LoginAndRegister.Entity.UsuarioCliente usuario = new org.jsp.LoginAndRegister.Entity.UsuarioCliente();
            usuario.setCliente(cliente);
            usuario.setNombreUsuario(email); // Username es el email
            usuario.setContrasena(password); // CONTRASEÑA EN TEXTO PLANO
            usuario.setRol(rolCliente);
            usuario.setEstado(true);

            usuarioClienteRepository.save(usuario);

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

    @GetMapping("/logout-success")
    public String logoutSuccess() {
        return "logout_success";
    }
}