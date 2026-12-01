package com.gestionalmacen.dto.vista;

import java.math.BigDecimal;

/** Fila de vw_DetalleDespachos. */
public record VistaDetalleDespacho(Long detalleDespachoId, Long despachoId, String numeroRequerimiento,
        String producto, String unidad, BigDecimal cantidadSolicitada, BigDecimal cantidadEntregada) {}
