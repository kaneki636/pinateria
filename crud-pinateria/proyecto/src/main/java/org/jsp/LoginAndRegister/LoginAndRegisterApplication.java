package org.jsp.LoginAndRegister;

import org.jsp.LoginAndRegister.Entity.Empleado;
import org.jsp.LoginAndRegister.Entity.Rol;
import org.jsp.LoginAndRegister.Repository.EmpleadoRepository;
import org.jsp.LoginAndRegister.Repository.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.LocalDate;
import java.util.Optional;

@SpringBootApplication
public class LoginAndRegisterApplication implements CommandLineRunner {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private org.jsp.LoginAndRegister.Repository.ClienteRepository clienteRepository;

    @Autowired
    private org.jsp.LoginAndRegister.Repository.UsuarioClienteRepository usuarioClienteRepository;

    public static void main(String[] args) {
        SpringApplication.run(LoginAndRegisterApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("--- VERIFICANDO DATOS DE INICIO ---");

        // 0. Asegurar Rol Administrador
        Rol adminRol = rolRepository.findAll().stream()
                .filter(r -> "Administrador".equalsIgnoreCase(r.getNombre_rol()))
                .findFirst().orElse(null);

        if (adminRol == null) {
            adminRol = new Rol();
            adminRol.setNombre_rol("Administrador");
            adminRol.setEstado(true);
            adminRol = rolRepository.save(adminRol);
            System.out.println("✅ Rol Administrador creado.");
        }

        // 1. Asegurar Usuario Admin (admin/admin123)
        Optional<Empleado> adminOpt = empleadoRepository.findByNombreUsuario("admin");
        if (adminOpt.isEmpty()) {
            Empleado admin = new Empleado();
            admin.setNombres("Administrador");
            admin.setApellidos("Sistema");
            admin.setTipo_documento("CC");
            admin.setDocumento_identidad("1000000000");
            admin.setEmail("admin@pinateria.com");
            admin.setTelefono("3000000000");
            admin.setFecha_contratacion(LocalDate.now());
            admin.setRol(adminRol);
            admin.setEstado(true);
            admin.setFecha_creacion(LocalDate.now());
            admin.setNombre_usuario("admin");
            admin.setContrasena_hash("admin123");
            empleadoRepository.save(admin);
            System.out.println("✅ Admin creado: admin / admin123");
        }

        // 2. Asegurar Empleado de Prueba (Vendedor) (vendedor/1234)
        if (empleadoRepository.findByNombreUsuario("vendedor").isEmpty()) {
            try {
                Rol rolEmpleado = rolRepository.findAll().stream()
                        .filter(r -> r.getNombre_rol().equalsIgnoreCase("EMPLEADO"))
                        .findFirst().orElse(null);

                if (rolEmpleado != null) {
                    Empleado emp = new Empleado();
                    emp.setNombres("Vendedor");
                    emp.setApellidos("Test");
                    emp.setTipo_documento("CC");
                    emp.setDocumento_identidad("10001");
                    emp.setEmail("vendedor@pinateria.com");
                    emp.setNombre_usuario("vendedor");
                    emp.setContrasena_hash("{noop}1234");
                    emp.setRol(rolEmpleado);
                    emp.setFecha_contratacion(LocalDate.now());
                    emp.setFecha_creacion(LocalDate.now());
                    emp.setEstado(true);
                    empleadoRepository.save(emp);
                    System.out.println("✅ Empleado creado: vendedor / 1234");
                } else {
                    System.err.println("❌ No se encontró el rol EMPLEADO.");
                }
            } catch (Exception e) {
                System.err.println("Error al crear empleado: " + e.getMessage());
            }
        }

        // 3. Asegurar Cliente de Prueba (cliente@test.com/1234)
        if (usuarioClienteRepository.findAll().stream()
                .noneMatch(u -> u.getNombreUsuario().equals("cliente@test.com"))) {
            try {
                Rol rolCliente = rolRepository.findAll().stream()
                        .filter(r -> r.getNombre_rol().equalsIgnoreCase("CLIENTE"))
                        .findFirst().orElse(null);

                if (rolCliente != null) {
                    // Crear Entidad Cliente
                    org.jsp.LoginAndRegister.Entity.Cliente cliente = new org.jsp.LoginAndRegister.Entity.Cliente();
                    cliente.setNombres("Cliente");
                    cliente.setApellidos("Frecuente");
                    cliente.setTipo_documento("CC");
                    cliente.setNumero_documento("20002");
                    cliente.setEmail("cliente@test.com");
                    cliente.setFecha_registro(LocalDate.now());
                    cliente.setEstado(true);
                    cliente = clienteRepository.save(cliente);

                    // Crear Usuario Login
                    org.jsp.LoginAndRegister.Entity.UsuarioCliente usuario = new org.jsp.LoginAndRegister.Entity.UsuarioCliente();
                    usuario.setCliente(cliente);
                    usuario.setNombreUsuario("cliente@test.com");
                    usuario.setContrasena("{noop}1234");
                    usuario.setRol(rolCliente);
                    usuario.setEstado(true);
                    usuarioClienteRepository.save(usuario);
                    System.out.println("✅ Cliente creado: cliente@test.com / 1234");
                }
            } catch (Exception e) {
                System.err.println("Error al crear cliente: " + e.getMessage());
            }
        }
    }
}