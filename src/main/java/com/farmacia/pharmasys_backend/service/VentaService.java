package com.farmacia.pharmasys_backend.service;

import com.farmacia.pharmasys_backend.model.*;
import com.farmacia.pharmasys_backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DetalleVentaRepository detalleRepository;

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Transactional
public Venta realizarVenta(Venta venta, List<DetalleVenta> detalles) {
    // 1. Validar stock total de todos los productos antes de empezar
    for (DetalleVenta detalle : detalles) {
        int stockTotal = loteRepository.findByProductoOrderByFechaVencimientoAsc(detalle.getProducto())
                .stream()
                .mapToInt(Lote::getCantidad)
                .sum();
        
        if (stockTotal < detalle.getCantidad()) {
            throw new RuntimeException("Stock insuficiente para: " + detalle.getProducto().getNombre() + 
                                       " (Disponible: " + stockTotal + ")");
        }
    }

    // 2. Si hay stock para todo, proceder a guardar
    venta.setFecha(LocalDate.now());
    Venta ventaGuardada = ventaRepository.save(venta);

    for (DetalleVenta detalle : detalles) {
        descontarStock(detalle.getProducto(), detalle.getCantidad());
        detalle.setVenta(ventaGuardada);
        detalleRepository.save(detalle);
    }
    return ventaGuardada;
}

    private void descontarStock(Producto producto, int cantidadAVender) {
        // Buscar lotes del producto ordenados por fecha de vencimiento (ASC)
        // Nota: Deberás agregar este método en LoteRepository
        List<Lote> lotes = loteRepository.findByProductoOrderByFechaVencimientoAsc(producto);

        int restante = cantidadAVender;
        for (Lote lote : lotes) {
            if (restante <= 0) break;

            int stockLote = lote.getCantidad();
            if (stockLote >= restante) {
                lote.setCantidad(stockLote - restante);
                restante = 0;
            } else {
                restante -= stockLote;
                lote.setCantidad(0);
            }
            loteRepository.save(lote);
        }

        if (restante > 0) {
            throw new RuntimeException("No hay suficiente stock para el producto: " + producto.getNombre());
        }
    }
}