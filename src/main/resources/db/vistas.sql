-- Vistas de SistemaRequerimiento_BD (solo lectura). Ejecutar una vez en SQL Server antes de usar /api/vistas/**
USE SistemaRequerimiento_BD;
GO

CREATE OR ALTER VIEW vw_InventarioGeneral
AS
SELECT
    i.id AS inventarioId,
    a.id AS almacenId,
    a.nombre AS almacen,
    p.id AS productoId,
    p.nombre AS producto,
    um.nombre AS unidad,
    i.existencia,
    p.stock_minimo AS stockMinimo,
    CASE
        WHEN i.existencia < p.stock_minimo THEN 1
        ELSE 0
    END AS stockBajo
FROM inventarios i
INNER JOIN almacenes a ON i.almacen_id = a.id
INNER JOIN productos p ON i.producto_id = p.id
INNER JOIN unidades_medida um ON p.unidad_medida_id = um.id;
GO


-- 1.2 Requerimientos generales

CREATE OR ALTER VIEW vw_RequerimientosGeneral
AS
SELECT
    r.id AS requerimientoId,
    r.numero,
    r.fecha_solicitud AS fechaSolicitud,
    a.id AS areaId,
    a.nombre AS area,
    al.nombre AS almacen,
    u.nombres AS solicitante,
    u.username AS usuario,
    e.nombre AS estado,
    r.observaciones
FROM requerimientos r
INNER JOIN areas a ON r.area_id = a.id
INNER JOIN almacenes al ON r.almacen_id = al.id
INNER JOIN usuarios u ON r.solicitante_id = u.id
INNER JOIN estados_requerimiento e ON r.estado_id = e.id;
GO


-- 1.3 Detalle de requerimientos

CREATE OR ALTER VIEW vw_DetalleRequerimientos
AS
SELECT
    dr.id AS detalleId,
    r.id AS requerimientoId,
    r.numero,
    p.id AS productoId,
    p.nombre AS producto,
    um.nombre AS unidad,
    dr.cantidad_solicitada AS cantidadSolicitada,
    dr.cantidad_despachada AS cantidadDespachada,
    dr.cantidad_solicitada - dr.cantidad_despachada AS cantidadPendiente
FROM detalle_requerimientos dr
INNER JOIN requerimientos r ON dr.requerimiento_id = r.id
INNER JOIN productos p ON dr.producto_id = p.id
INNER JOIN unidades_medida um ON p.unidad_medida_id = um.id;
GO


-- 1.4 Despachos generales

CREATE OR ALTER VIEW vw_DespachosGeneral
AS
SELECT
    d.id AS despachoId,
    r.numero AS numeroRequerimiento,
    u.nombres AS despachador,
    u.username AS usuarioDespachador,
    d.fecha_inicio AS fechaInicio,
    d.fecha_fin AS fechaFin,
    d.estado
FROM despachos d
INNER JOIN requerimientos r ON d.requerimiento_id = r.id
INNER JOIN usuarios u ON d.despachador_id = u.id;
GO


-- 1.5 Detalle de despachos

CREATE OR ALTER VIEW vw_DetalleDespachos
AS
SELECT
    dd.id AS detalleDespachoId,
    d.id AS despachoId,
    r.numero AS numeroRequerimiento,
    p.nombre AS producto,
    um.nombre AS unidad,
    dr.cantidad_solicitada AS cantidadSolicitada,
    dd.cantidad_entregada AS cantidadEntregada
FROM detalle_despachos dd
INNER JOIN despachos d ON dd.despacho_id = d.id
INNER JOIN detalle_requerimientos dr
    ON dd.detalle_requerimiento_id = dr.id
INNER JOIN requerimientos r ON dr.requerimiento_id = r.id
INNER JOIN productos p ON dr.producto_id = p.id
INNER JOIN unidades_medida um ON p.unidad_medida_id = um.id;
GO
