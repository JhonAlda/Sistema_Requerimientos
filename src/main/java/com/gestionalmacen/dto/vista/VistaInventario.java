package com.gestionalmacen.dto.vista;

import java.math.BigDecimal;

/** Fila de vw_InventarioGeneral. */
public record VistaInventario(Long inventarioId, Long almacenId, String almacen, Long productoId,
        String producto, String unidad, BigDecimal existencia, BigDecimal stockMinimo, boolean stockBajo) {}
