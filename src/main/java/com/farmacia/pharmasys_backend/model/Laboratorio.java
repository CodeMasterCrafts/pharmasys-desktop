package com.farmacia.pharmasys_backend.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "laboratorios")
@Data
public class Laboratorio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String contacto;
}