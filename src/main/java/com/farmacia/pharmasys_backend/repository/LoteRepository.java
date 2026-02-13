package com.farmacia.pharmasys_backend.repository;

import com.farmacia.pharmasys_backend.model.Lote;
import com.farmacia.pharmasys_backend.model.Producto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoteRepository extends JpaRepository<Lote, Long> {
    // Busca lotes que vencen antes de una fecha determinada
    List<Lote> findByFechaVencimientoBefore(LocalDate fecha);
    // En LoteRepository.java
    List<Lote> findByProductoOrderByFechaVencimientoAsc(Producto producto);
}