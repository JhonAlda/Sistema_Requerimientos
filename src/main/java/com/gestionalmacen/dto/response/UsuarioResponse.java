package com.gestionalmacen.dto.response;

import java.util.List;

public record UsuarioResponse(
    Long id,
    String nombres,
    String username,
    String email,
    Long rolId,
    String rol,
    Long sedeId,
    Boolean activo,
    List<Long> areaIds
) {
    /** Constructor compatible con respuestas que todavía no incluyen áreas asignadas. */
    public UsuarioResponse(Long id, String nombres, String username, String email,
                           Long rolId, String rol, Long sedeId, Boolean activo) {
        this(id, nombres, username, email, rolId, rol, sedeId, activo, List.of());
    }
}
