package com.gestionalmacen.repository;
import com.gestionalmacen.entity.Auditoria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findTop500ByOrderByFechaDesc();
}
