package com.farmacia.pharmasys_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.util.List;

@Entity
@Table(name = "productos")
@Getter // Reemplaza @Data por estos tres para mayor control
@Setter
@ToString(onlyExplicitlyIncluded = true) // Solo incluirá lo que digamos
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include // Solo incluimos el ID
    private Long id;

    @ToString.Include // Y el nombre
    private String nombre;
    
    private String descripcion;
    private Double precioCompra;
    private Double precioVenta;
    private Integer stockMinimo;

    @ManyToOne
    private Categoria categoria;

    @ManyToOne
    private Laboratorio laboratorio;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL)
    // NO PONEMOS @ToString.Include aquí, esto evita el bucle infinito y el error de Hibernate
    private List<Lote> lotes;

    // Este método es vital para que el ComboBox no falle
    @Override
    public String toString() {
        return nombre != null ? nombre : "";
    }
}