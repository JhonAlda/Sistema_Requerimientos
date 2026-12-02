# Vistas, procedimientos e índices

## Estado actual


Las vistas existentes se usan desde el repositorio [VistaRepository.java](../src/main/java/com/gestionalmacen/repository/vista/VistaRepository.java) y sus endpoints están expuestos por [VistaController.java](../src/main/java/com/gestionalmacen/controller/VistaController.java).

## Vistas utilizadas

| Vista | Uso actual |
|---|---|
| `vw_InventarioGeneral` | Consulta de inventario y filtro por almacén y stock bajo |
| `vw_RequerimientosGeneral` | Consulta general de requerimientos con filtros |
| `vw_DetalleRequerimientos` | Detalle de productos solicitados y pendientes |
| `vw_DespachosGeneral` | Consulta general de despachos |
| `vw_DetalleDespachos` | Consulta del detalle entregado por despacho |

Endpoints:

- `GET /api/vistas/inventario`
- `GET /api/vistas/requerimientos`
- `GET /api/vistas/requerimientos/detalle`
- `GET /api/vistas/despachos`
- `GET /api/vistas/despachos/detalle`

## Procedimientos utilizados

| Procedimiento | Endpoint que lo usa |
|---|---|
| `usp_ListarInventarioPorAlmacen` | `GET /api/vistas/inventario` |
| `usp_ListarRequerimientos` | `GET /api/vistas/requerimientos` |
| `usp_ConsultarDetalleRequerimiento` | `GET /api/vistas/requerimientos/detalle` |

Los procedimientos están definidos en [insturucciones.txt](../insturucciones.txt).

El repositorio ejecuta estos procedimientos mediante `NamedParameterJdbcTemplate`.

Si no se indica un requerimiento en el detalle, se conserva la consulta directa sobre la vista existente. Esto permite consultar todos los detalles o solamente los pendientes.

## Índices existentes

Los índices creados en [insturucciones.txt](../insturucciones.txt) no se llaman desde Java.

SQL Server los selecciona automáticamente cuando ejecuta las vistas, procedimientos y consultas que coinciden con sus columnas.

Índices principales:

- `IX_almacenes_sede`
- `IX_despachos_requerimiento`
- `IX_despachos_despachador`
- `IX_detalle_despachos_despacho`
- `IX_inventarios_producto`
- `IX_movimientos_inventario_fecha`
- `IX_productos_categoria`
- `IX_requerimientos_area_estado_fecha`
- `IX_requerimientos_almacen`
- `IX_usuario_areas_area`

## Mejoras de la interfaz de Consultas

La pantalla de Consultas conserva las cinco vistas existentes y agrega:

- Filtro por nombre de área.
- Filtro por nombre de almacén.
- Filtro por estado.
- Filtros por fechas.
- Filtro de stock bajo.
- Filtro de productos pendientes.
- Botón para limpiar filtros.
- Exportación de resultados a CSV.

## Acceso por usuario

| Rol | Vistas disponibles |
|---|---|
| `SOLICITANTE` | Ninguna; solo accede a Requerimientos |
| `ALMACENERO` | Ninguna; solo accede a Despachos e Inventario |
| `SUPERVISOR` | Todas las vistas de consultas |
| `ADMINISTRADOR` | Todas las vistas de consultas |

El frontend usa esta matriz para generar la navegación y las pestañas visibles.

## Auditoría automática

Las operaciones exitosas de escritura sobre `/api/**` se registran automáticamente en la tabla existente `auditoria` mediante `AuditoriaInterceptor`. Se guardan el usuario autenticado, verbo/acción, módulo, ID de entidad cuando está disponible, ruta y código HTTP. No se guardan cuerpos de petición ni contraseñas.

La pantalla **Auditoría** y `GET /api/auditoria` están disponibles para `SUPERVISOR` y `ADMINISTRADOR`; consultan los últimos 500 eventos. Login, logout y llamadas a la propia consulta de auditoría no generan registros para evitar ruido o recursión.


