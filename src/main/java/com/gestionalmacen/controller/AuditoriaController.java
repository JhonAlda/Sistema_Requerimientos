package com.gestionalmacen.controller;

import com.gestionalmacen.dto.response.AuditoriaResponse;
import com.gestionalmacen.service.interfaces.AuditoriaService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auditoria")
@PreAuthorize("hasAnyRole('SUPERVISOR','ADMINISTRADOR')")
public class AuditoriaController {
    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public ResponseEntity<List<AuditoriaResponse>> listar() {
        return ResponseEntity.ok(auditoriaService.listarRecientes());
    }
}
