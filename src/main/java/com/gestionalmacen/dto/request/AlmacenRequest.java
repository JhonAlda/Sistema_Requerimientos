package com.gestionalmacen.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** {@code activo} es opcional: null conserva el estado actual; false/true desactiva o reactiva al actualizar. */
public record AlmacenRequest(
    @NotNull @Positive Long sedeId,
    @NotBlank @Size(max = 30) @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Solo letras, números, guion y guion bajo") String codigo,
    @NotBlank @Size(max = 150) String nombre,
    Boolean activo
) {}
