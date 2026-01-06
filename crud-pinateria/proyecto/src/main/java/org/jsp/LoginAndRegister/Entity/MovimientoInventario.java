package org.jsp.LoginAndRegister.Entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "movimiento_inventario")
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_movimiento;

    // Relación con Producto
    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(nullable = false, length = 20)
    private String tipo_movimiento; // ENTRADA / SALIDA

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false)
    private Integer stock_anterior;

    @Column(nullable = false)
    private Integer stock_nuevo;

    @Column(length = 255)
    private String motivo;

    // Relación con Empleado
    @ManyToOne
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(nullable = false)
    private LocalDate fecha_movimiento;

    // Constructor vacío
    public MovimientoInventario() {
    }

    // Getters y Setters
    public Long getId_movimiento() {
        return id_movimiento;
    }

    public void setId_movimiento(Long id_movimiento) {
        this.id_movimiento = id_movimiento;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public String getTipo_movimiento() {
        return tipo_movimiento;
    }

    public void setTipo_movimiento(String tipo_movimiento) {
        this.tipo_movimiento = tipo_movimiento;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Integer getStock_anterior() {
        return stock_anterior;
    }

    public void setStock_anterior(Integer stock_anterior) {
        this.stock_anterior = stock_anterior;
    }

    public Integer getStock_nuevo() {
        return stock_nuevo;
    }

    public void setStock_nuevo(Integer stock_nuevo) {
        this.stock_nuevo = stock_nuevo;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    public LocalDate getFecha_movimiento() {
        return fecha_movimiento;
    }

    public void setFecha_movimiento(LocalDate fecha_movimiento) {
        this.fecha_movimiento = fecha_movimiento;
    }
}