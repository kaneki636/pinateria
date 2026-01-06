package org.jsp.LoginAndRegister.Security;

import org.jsp.LoginAndRegister.Entity.Empleado;
import org.jsp.LoginAndRegister.Entity.UsuarioCliente;
import org.jsp.LoginAndRegister.Repository.EmpleadoRepository;
import org.jsp.LoginAndRegister.Repository.UsuarioClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private UsuarioClienteRepository usuarioClienteRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. Buscar en Empleados (Admin/Empleado)
        // Nota: Asumimos que los nombres de usuario son únicos en todo el sistema.
        Empleado empleado = empleadoRepository.findAll().stream()
                .filter(e -> e.getNombre_usuario().equals(username))
                .findFirst()
                .orElse(null);

        if (empleado != null) {
            String role = empleado.getRol().getNombre_rol().toUpperCase();

            return User.builder()
                    .username(empleado.getNombre_usuario())
                    .password(empleado.getContrasena_hash()) // Texto plano directo
                    .roles(role.replace("ROLE_", ""))
                    .build();
        }

        // 2. Buscar en Clientes (UsuarioCliente)
        UsuarioCliente clienteFound = usuarioClienteRepository.findAll().stream()
                .filter(c -> c.getNombreUsuario().equals(username))
                .findFirst()
                .orElse(null);

        if (clienteFound != null) {
            return User.builder()
                    .username(clienteFound.getNombreUsuario())
                    .password(clienteFound.getContrasena()) // Password is now BCrypt hash
                    .roles("CLIENTE")
                    .build();
        }

        throw new UsernameNotFoundException("Usuario no encontrado: " + username);
    }
}
