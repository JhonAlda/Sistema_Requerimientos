package com.gestionalmacen.dto.vista;

import java.time.LocalDateTime;

/** Fila de vw_DespachosGeneral. */
public record VistaDespacho(Long despachoId, String numeroRequerimiento, String despachador,
        String usuarioDespachador, LocalDateTime fechaInicio, LocalDateTime fechaFin, String estado) {}
