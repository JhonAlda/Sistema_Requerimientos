package com.gestionalmacen.service.impl;

import com.gestionalmacen.exception.ResourceNotFoundException;
import com.gestionalmacen.exception.BusinessRuleException;
import com.gestionalmacen.entity.Inventario;
import com.gestionalmacen.entity.Producto;
import com.gestionalmacen.repository.AlmacenRepository;
import com.gestionalmacen.repository.InventarioRepository;
import com.gestionalmacen.repository.MovimientoInventarioRepository;
import com.gestionalmacen.repository.ProductoRepository;
import com.gestionalmacen.service.interfaces.AlmacenProductoService;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AlmacenProductoServiceImpl implements AlmacenProductoService {
    private final InventarioRepository inventarioRepository;
    private final AlmacenRepository almacenRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoInventarioRepository movimientoRepository;

    public AlmacenProductoServiceImpl(InventarioRepository inventarioRepository,
                                      AlmacenRepository almacenRepository,
                                      ProductoRepository productoRepository,
                                      MovimientoInventarioRepository movimientoRepository) {
        this.inventarioRepository = inventarioRepository;
        this.almacenRepository = almacenRepository;
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Override
    public List<Long> productoIdsPorAlmacen(Long almacenId) {
        if (!almacenRepository.existsById(almacenId)) {
            throw new ResourceNotFoundException("Almacén no encontrado: " + almacenId);
        }
        return inventarioRepository.findProductoIdsByAlmacenId(almacenId);
    }

    @Override
    @Transactional
    public List<Long> asignarProductos(Long almacenId, List<Long> productoIds) {
        var almacen = almacenRepository.findById(almacenId)
            .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + almacenId));
        Set<Long> seleccionados = new HashSet<>(productoIds == null ? List.of() : productoIds);

        for (Inventario inventario : inventarioRepository.findByAlmacenId(almacenId)) {
            Long productoId = inventario.getProducto().getId();
            if (!seleccionados.contains(productoId)) {
                if (inventario.getExistencia().compareTo(BigDecimal.ZERO) != 0 ||
                    movimientoRepository.existsByInventarioId(inventario.getId())) {
                    throw new BusinessRuleException("No se puede desasignar el producto " + inventario.getProducto().getNombre()
                        + ": tiene existencias o movimientos registrados.");
                }
                inventarioRepository.delete(inventario);
            }
        }

        for (Long productoId : seleccionados) {
            if (inventarioRepository.findByAlmacenIdAndProductoId(almacenId, productoId).isPresent()) continue;
            Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + productoId));
            inventarioRepository.save(Inventario.builder()
                .almacen(almacen).producto(producto).existencia(BigDecimal.ZERO).build());
        }
        return inventarioRepository.findProductoIdsByAlmacenId(almacenId);
    }
}