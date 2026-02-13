package com.farmacia.pharmasys_backend.repository;

import com.farmacia.pharmasys_backend.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository // <--- Verifica que esta línea exista
public interface ProductoRepository extends JpaRepository<Producto, Long> {
}