package com.gestionalmacen.controller;

import com.gestionalmacen.service.interfaces.AlmacenProductoService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
public class AlmacenProductoController {
    private final AlmacenProductoService service;

    public AlmacenProductoController(AlmacenProductoService service) {
        this.service = service;
    }

    @GetMapping("/api/almacenes/{almacenId}/productos")
    public ResponseEntity<List<Long>> productos(@PathVariable Long almacenId) {
        return ResponseEntity.ok(service.productoIdsPorAlmacen(almacenId));
    }

    @PutMapping("/api/almacenes/{almacenId}/productos")
    public ResponseEntity<List<Long>> asignar(@PathVariable Long almacenId,
                                               @RequestBody List<Long> productoIds) {
        return ResponseEntity.ok(service.asignarProductos(almacenId, productoIds));
    }
}