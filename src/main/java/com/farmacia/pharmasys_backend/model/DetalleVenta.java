package com.farmacia.pharmasys_backend.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "detalle_ventas")
@Data
public class DetalleVenta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    private Venta venta;
    
    @ManyToOne
    private Producto producto;
    
    private Integer cantidad;
    private Double precioUnitario;
}