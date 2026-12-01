package com.gestionalmacen.dto.vista;

import java.time.LocalDateTime;

/** Fila de vw_RequerimientosGeneral. */
public record VistaRequerimiento(Long requerimientoId, String numero, LocalDateTime fechaSolicitud,
        Long areaId, String area, String almacen, String solicitante, String usuario, String estado,
        String observaciones) {}
