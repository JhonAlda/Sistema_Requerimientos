package com.gestionalmacen.controller;

import com.gestionalmacen.dto.vista.*;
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
        return ResponseEntity.ok(repo.requerimientos(areaId, estado, desde, hasta));
    }

    /** vw_DetalleRequerimientos: RF-02 y RF-05. */
    @GetMapping("/requerimientos/detalle")
    public ResponseEntity<List<VistaDetalleRequerimiento>> detalleRequerimientos(
            @RequestParam(required = false) Long requerimientoId,
            @RequestParam(defaultValue = "false") boolean soloPendientes) {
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
        return ResponseEntity.ok(repo.detalleDespachos(despachoId));
    }

    /** vw_InventarioGeneral: RF-06 y RF-07 (soloStockBajo=true). */
    @GetMapping("/inventario")
    @PreAuthorize("hasAnyRole('ALMACENERO','SUPERVISOR','ADMINISTRADOR')")
    public ResponseEntity<List<VistaInventario>> inventario(
            @RequestParam(required = false) Long almacenId,
            @RequestParam(defaultValue = "false") boolean soloStockBajo) {
        return ResponseEntity.ok(repo.inventario(almacenId, soloStockBajo));
    }
}
