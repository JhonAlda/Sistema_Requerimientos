package com.gestionalmacen.dto.response;

import java.time.LocalDateTime;

public record AuditoriaResponse(
    Long id,
    String usuario,
    String username,
    String accion,
    String entidadNombre,
    String entidadId,
    String detalle,
    LocalDateTime fecha
) {}
