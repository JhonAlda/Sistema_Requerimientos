package com.gestionalmacen.service.interfaces;

import java.util.List;

public interface AlmacenProductoService {
    List<Long> productoIdsPorAlmacen(Long almacenId);
    List<Long> asignarProductos(Long almacenId, List<Long> productoIds);
}