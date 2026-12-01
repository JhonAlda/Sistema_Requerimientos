package com.gestionalmacen.controller;

import com.gestionalmacen.dto.vista.*;
import com.gestionalmacen.enums.EstadoRequerimientoNombre;
import com.gestionalmacen.exception.BusinessRuleException;
import com.gestionalmacen.repository.vista.VistaRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Consultas de solo lectura sobre las vistas SQL. Cada endpoint verifica un requerimiento funcional. */
@RestController
@RequestMapping("/api/vistas")
@PreAuthorize("hasAnyRole('ALMACENERO','SUPERVISOR','ADMINISTRADOR')")
public class VistaController {
    private final VistaRepository repo;

    public VistaController(VistaRepository repo) {
        this.repo = repo;
    }

    /** vw_RequerimientosGeneral: RF-01 y RF-08. */
    @GetMapping("/requerimientos")
    public ResponseEntity<List<VistaRequerimiento>> requerimientos(
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        positivo(areaId, "areaId");
        String estadoNormalizado = null;
        if (estado != null && !estado.isBlank()) {
            try {
                estadoNormalizado = EstadoRequerimientoNombre.valueOf(estado.trim().toUpperCase()).name();
            } catch (IllegalArgumentException e) {
                throw new BusinessRuleException("Estado no válido: " + estado);
            }
        }
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new BusinessRuleException("La fecha inicial no puede ser posterior a la fecha final");
        }
        return ResponseEntity.ok(repo.requerimientos(areaId, estadoNormalizado, desde, hasta));
    }

    /** vw_DetalleRequerimientos: RF-02 y RF-05. */
    @GetMapping("/requerimientos/detalle")
    public ResponseEntity<List<VistaDetalleRequerimiento>> detalleRequerimientos(
            @RequestParam(required = false) Long requerimientoId,
            @RequestParam(defaultValue = "false") boolean soloPendientes) {
        positivo(requerimientoId, "requerimientoId");
        return ResponseEntity.ok(repo.detalleRequerimientos(requerimientoId, soloPendientes));
    }

    /** vw_DespachosGeneral: RF-03. */
    @GetMapping("/despachos")
    @PreAuthorize("hasAnyRole('ALMACENERO','SUPERVISOR','ADMINISTRADOR')")
    public ResponseEntity<List<VistaDespacho>> despachos(@RequestParam(required = false) String numeroRequerimiento) {
        return ResponseEntity.ok(repo.despachos(numeroRequerimiento));
    }

    /** vw_DetalleDespachos: RF-04. */
    @GetMapping("/despachos/detalle")
    @PreAuthorize("hasAnyRole('ALMACENERO','SUPERVISOR','ADMINISTRADOR')")
    public ResponseEntity<List<VistaDetalleDespacho>> detalleDespachos(@RequestParam(required = false) Long despachoId) {
        positivo(despachoId, "despachoId");
        return ResponseEntity.ok(repo.detalleDespachos(despachoId));
    }

    /** vw_InventarioGeneral: RF-06 y RF-07 (soloStockBajo=true). */
    @GetMapping("/inventario")
    @PreAuthorize("hasAnyRole('ALMACENERO','SUPERVISOR','ADMINISTRADOR')")
    public ResponseEntity<List<VistaInventario>> inventario(
            @RequestParam(required = false) Long almacenId,
            @RequestParam(defaultValue = "false") boolean soloStockBajo) {
        positivo(almacenId, "almacenId");
        return ResponseEntity.ok(repo.inventario(almacenId, soloStockBajo));
    }

    private static void positivo(Long id, String nombre) {
        if (id != null && id <= 0) throw new BusinessRuleException("El parámetro " + nombre + " debe ser un número positivo");
    }
}
