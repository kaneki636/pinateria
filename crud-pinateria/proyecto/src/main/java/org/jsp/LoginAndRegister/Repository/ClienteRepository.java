package org.jsp.LoginAndRegister.Repository;

import org.jsp.LoginAndRegister.Entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    java.util.Optional<Cliente> findByEmail(String email);
}