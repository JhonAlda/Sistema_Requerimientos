package com.gestionalmacen.dto.vista;

import java.math.BigDecimal;

/** Fila de vw_DetalleRequerimientos. */
public record VistaDetalleRequerimiento(Long detalleId, Long requerimientoId, String numero, Long productoId,
        String producto, String unidad, BigDecimal cantidadSolicitada, BigDecimal cantidadDespachada,
        BigDecimal cantidadPendiente) {}
