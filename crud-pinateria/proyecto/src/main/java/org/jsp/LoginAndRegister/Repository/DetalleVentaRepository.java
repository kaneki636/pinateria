package org.jsp.LoginAndRegister.Repository;

import org.jsp.LoginAndRegister.Entity.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    @org.springframework.data.jpa.repository.Query("SELECT d FROM DetalleVenta d WHERE d.venta.id_venta = :idVenta")
    java.util.List<DetalleVenta> findByVentaId(
            @org.springframework.data.repository.query.Param("idVenta") Long idVenta);
}