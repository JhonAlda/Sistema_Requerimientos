package com.gestionalmacen.repository.vista;

import com.gestionalmacen.dto.vista.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Consulta las cinco vistas de SistemaRequerimiento_BD con SQL nativo.
 * Se usa JDBC y no entidades JPA porque los nombres de columna de las vistas
 * (stockBajo, fechaSolicitud...) están en camelCase y la estrategia de nombres de Spring
 * los convertiría a snake_case.
 */
@Repository
public class VistaRepository {
    private final NamedParameterJdbcTemplate jdbc;

    public VistaRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static LocalDateTime ts(ResultSet rs, String col) throws SQLException {
        Timestamp t = rs.getTimestamp(col);
        return t == null ? null : t.toLocalDateTime();
    }

    private static final RowMapper<VistaInventario> INVENTARIO = (rs, n) -> new VistaInventario(
            rs.getLong("inventarioId"), rs.getLong("almacenId"), rs.getString("almacen"),
            rs.getLong("productoId"), rs.getString("producto"), rs.getString("unidad"),
            rs.getBigDecimal("existencia"), rs.getBigDecimal("stockMinimo"), rs.getInt("stockBajo") == 1);

    private static final RowMapper<VistaRequerimiento> REQUERIMIENTO = (rs, n) -> new VistaRequerimiento(
            rs.getLong("requerimientoId"), rs.getString("numero"), ts(rs, "fechaSolicitud"),
            rs.getLong("areaId"), rs.getString("area"), rs.getString("almacen"), rs.getString("solicitante"),
            rs.getString("usuario"), rs.getString("estado"), rs.getString("observaciones"));

    private static final RowMapper<VistaDetalleRequerimiento> DETALLE_REQ = (rs, n) -> new VistaDetalleRequerimiento(
            rs.getLong("detalleId"), rs.getLong("requerimientoId"), rs.getString("numero"),
            rs.getLong("productoId"), rs.getString("producto"), rs.getString("unidad"),
            rs.getBigDecimal("cantidadSolicitada"), rs.getBigDecimal("cantidadDespachada"),
            rs.getBigDecimal("cantidadPendiente"));

    private static final RowMapper<VistaDespacho> DESPACHO = (rs, n) -> new VistaDespacho(
            rs.getLong("despachoId"), rs.getString("numeroRequerimiento"), rs.getString("despachador"),
            rs.getString("usuarioDespachador"), ts(rs, "fechaInicio"), ts(rs, "fechaFin"), rs.getString("estado"));

    private static final RowMapper<VistaDetalleDespacho> DETALLE_DESP = (rs, n) -> new VistaDetalleDespacho(
            rs.getLong("detalleDespachoId"), rs.getLong("despachoId"), rs.getString("numeroRequerimiento"),
            rs.getString("producto"), rs.getString("unidad"), rs.getBigDecimal("cantidadSolicitada"),
            rs.getBigDecimal("cantidadEntregada"));

    /** SELECT * FROM vw_InventarioGeneral (RF-06) con filtros opcionales. */
    public List<VistaInventario> inventario(Long almacenId, boolean soloStockBajo) {
        List<String> w = new ArrayList<>();
        MapSqlParameterSource p = new MapSqlParameterSource();
        if (almacenId != null) { w.add("almacenId = :almacenId"); p.addValue("almacenId", almacenId); }
        if (soloStockBajo) w.add("stockBajo = 1"); // RF-07
        return jdbc.query("SELECT * FROM vw_InventarioGeneral" + where(w) + " ORDER BY almacen, producto", p, INVENTARIO);
    }

    /** SELECT * FROM vw_RequerimientosGeneral (RF-01, RF-08) con filtros por fecha, área y estado. */
    public List<VistaRequerimiento> requerimientos(Long areaId, String estado, LocalDateTime desde, LocalDateTime hasta) {
        List<String> w = new ArrayList<>();
        MapSqlParameterSource p = new MapSqlParameterSource();
        if (areaId != null) { w.add("areaId = :areaId"); p.addValue("areaId", areaId); }
        if (estado != null && !estado.isBlank()) { w.add("estado = :estado"); p.addValue("estado", estado.trim().toUpperCase()); }
        if (desde != null) { w.add("fechaSolicitud >= :desde"); p.addValue("desde", Timestamp.valueOf(desde)); }
        if (hasta != null) { w.add("fechaSolicitud <= :hasta"); p.addValue("hasta", Timestamp.valueOf(hasta)); }
        return jdbc.query("SELECT * FROM vw_RequerimientosGeneral" + where(w) + " ORDER BY fechaSolicitud DESC", p, REQUERIMIENTO);
    }

    /** SELECT * FROM vw_DetalleRequerimientos (RF-02, RF-05). */
    public List<VistaDetalleRequerimiento> detalleRequerimientos(Long requerimientoId, boolean soloPendientes) {
        List<String> w = new ArrayList<>();
        MapSqlParameterSource p = new MapSqlParameterSource();
        if (requerimientoId != null) { w.add("requerimientoId = :reqId"); p.addValue("reqId", requerimientoId); }
        if (soloPendientes) w.add("cantidadPendiente > 0");
        return jdbc.query("SELECT * FROM vw_DetalleRequerimientos" + where(w) + " ORDER BY numero, producto", p, DETALLE_REQ);
    }

    /** SELECT * FROM vw_DespachosGeneral (RF-03). */
    public List<VistaDespacho> despachos(String numeroRequerimiento) {
        List<String> w = new ArrayList<>();
        MapSqlParameterSource p = new MapSqlParameterSource();
        if (numeroRequerimiento != null && !numeroRequerimiento.isBlank()) {
            w.add("numeroRequerimiento = :num"); p.addValue("num", numeroRequerimiento.trim());
        }
        return jdbc.query("SELECT * FROM vw_DespachosGeneral" + where(w) + " ORDER BY fechaInicio DESC", p, DESPACHO);
    }

    /** SELECT * FROM vw_DetalleDespachos (RF-04). */
    public List<VistaDetalleDespacho> detalleDespachos(Long despachoId) {
        List<String> w = new ArrayList<>();
        MapSqlParameterSource p = new MapSqlParameterSource();
        if (despachoId != null) { w.add("despachoId = :despachoId"); p.addValue("despachoId", despachoId); }
        return jdbc.query("SELECT * FROM vw_DetalleDespachos" + where(w) + " ORDER BY despachoId, producto", p, DETALLE_DESP);
    }

    private static String where(List<String> conditions) {
        return conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
    }
}
