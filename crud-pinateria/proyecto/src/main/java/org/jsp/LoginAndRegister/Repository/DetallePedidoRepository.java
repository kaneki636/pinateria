package org.jsp.LoginAndRegister.Repository;

import org.jsp.LoginAndRegister.Entity.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {
    @org.springframework.data.jpa.repository.Query("SELECT d FROM DetallePedido d WHERE d.pedido.cliente.email = :email")
    java.util.List<DetallePedido> findByPedido_Cliente_Email(
            @org.springframework.data.repository.query.Param("email") String email);

    @org.springframework.data.jpa.repository.Query("SELECT d FROM DetallePedido d WHERE d.pedido.id_pedido = :idPedido")
    java.util.List<DetallePedido> findByPedidoId(
            @org.springframework.data.repository.query.Param("idPedido") Long idPedido);
}
