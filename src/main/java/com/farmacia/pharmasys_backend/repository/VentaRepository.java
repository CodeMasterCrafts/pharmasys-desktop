package com.farmacia.pharmasys_backend.repository;

import com.farmacia.pharmasys_backend.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {
    // Aquí podrías luego buscar ventas por fecha para tus reportes
}