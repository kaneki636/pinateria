package org.jsp.LoginAndRegister.Repository;

import org.jsp.LoginAndRegister.Entity.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
    @org.springframework.data.jpa.repository.Query("SELECT e FROM Empleado e WHERE e.nombre_usuario = :nombre_usuario AND e.contrasena_hash = :contrasena_hash")
    Empleado findByNombre_usuarioAndContrasena_hash(
            @org.springframework.data.repository.query.Param("nombre_usuario") String nombre_usuario,
            @org.springframework.data.repository.query.Param("contrasena_hash") String contrasena_hash);

    @org.springframework.data.jpa.repository.Query("SELECT e FROM Empleado e WHERE e.nombre_usuario = :nombre_usuario")
    java.util.Optional<Empleado> findByNombreUsuario(
            @org.springframework.data.repository.query.Param("nombre_usuario") String nombre_usuario);
}