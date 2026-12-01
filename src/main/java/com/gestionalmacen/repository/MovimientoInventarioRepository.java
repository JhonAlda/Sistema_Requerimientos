package com.gestionalmacen.repository;
import com.gestionalmacen.entity.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
    boolean existsByInventarioId(Long inventarioId);

    @Query("SELECT m FROM MovimientoInventario m JOIN FETCH m.inventario i JOIN FETCH i.almacen JOIN FETCH i.producto ORDER BY m.fecha DESC")
    List<MovimientoInventario> listarTodos();
}
