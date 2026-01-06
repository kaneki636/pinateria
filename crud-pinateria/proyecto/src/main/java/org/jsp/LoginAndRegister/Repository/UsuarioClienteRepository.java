package org.jsp.LoginAndRegister.Repository;

import org.jsp.LoginAndRegister.Entity.UsuarioCliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioClienteRepository extends JpaRepository<UsuarioCliente, Long> {
    UsuarioCliente findByNombreUsuarioAndContrasena(String nombreUsuario, String contrasena);

    java.util.Optional<UsuarioCliente> findByNombreUsuario(String nombreUsuario);
}
