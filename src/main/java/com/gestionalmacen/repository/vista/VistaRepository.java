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
        MapSqlParameterSource p = new MapSqlParameterSource();
        p.addValue("AlmacenId", almacenId);
        List<VistaInventario> rows = jdbc.query(
            "EXEC usp_ListarInventarioPorAlmacen @AlmacenId = :AlmacenId",
            p,
            INVENTARIO);
        if (soloStockBajo) return rows.stream().filter(VistaInventario::stockBajo).toList();
        return rows;
    }

    /** SELECT * FROM vw_RequerimientosGeneral (RF-01, RF-08) con filtros por fecha, área y estado. */
    public List<VistaRequerimiento> requerimientos(Long areaId, String estado, LocalDateTime desde, LocalDateTime hasta) {
        MapSqlParameterSource p = new MapSqlParameterSource();
        p.addValue("AreaId", areaId);
        p.addValue("Estado", estado == null || estado.isBlank() ? null : estado.trim().toUpperCase());
        p.addValue("FechaDesde", desde == null ? null : java.sql.Date.valueOf(desde.toLocalDate()));
        p.addValue("FechaHasta", hasta == null ? null : java.sql.Date.valueOf(hasta.toLocalDate()));
        return jdbc.query(
            "EXEC usp_ListarRequerimientos @FechaDesde = :FechaDesde, @FechaHasta = :FechaHasta, " +
            "@AreaId = :AreaId, @Estado = :Estado",
            p,
            REQUERIMIENTO);
    }

    /** SELECT * FROM vw_DetalleRequerimientos (RF-02, RF-05). */
    public List<VistaDetalleRequerimiento> detalleRequerimientos(Long requerimientoId, boolean soloPendientes) {
        MapSqlParameterSource p = new MapSqlParameterSource();
        if (requerimientoId == null) {
            List<VistaDetalleRequerimiento> rows = jdbc.query(
                "SELECT * FROM vw_DetalleRequerimientos ORDER BY numero, producto",
                p,
                DETALLE_REQ);
            if (soloPendientes) return rows.stream().filter(row -> row.cantidadPendiente().compareTo(java.math.BigDecimal.ZERO) > 0).toList();
            return rows;
        }
        p.addValue("RequerimientoId", requerimientoId);
        List<VistaDetalleRequerimiento> rows = jdbc.query(
            "EXEC usp_ConsultarDetalleRequerimiento @RequerimientoId = :RequerimientoId",
            p,
            DETALLE_REQ);
        if (soloPendientes) return rows.stream().filter(row -> row.cantidadPendiente().compareTo(java.math.BigDecimal.ZERO) > 0).toList();
        return rows;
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
