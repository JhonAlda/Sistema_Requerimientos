package com.gestionalmacen.service.impl;

import com.gestionalmacen.dto.request.AlmacenRequest;
import com.gestionalmacen.dto.response.AlmacenResponse;
import com.gestionalmacen.entity.Almacen;
import com.gestionalmacen.entity.Sede;
import com.gestionalmacen.enums.EstadoRequerimientoNombre;
import com.gestionalmacen.exception.BusinessRuleException;
import com.gestionalmacen.exception.ResourceNotFoundException;
import com.gestionalmacen.repository.AlmacenRepository;
import com.gestionalmacen.repository.InventarioRepository;
import com.gestionalmacen.repository.RequerimientoRepository;
import com.gestionalmacen.repository.SedeRepository;
import java.math.BigDecimal;
import com.gestionalmacen.service.interfaces.AlmacenService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AlmacenServiceImpl implements AlmacenService {
    private final AlmacenRepository repository;
    private final SedeRepository sedeRepository;
    private final InventarioRepository inventarioRepository;
    private final RequerimientoRepository requerimientoRepository;

    public AlmacenServiceImpl(AlmacenRepository repository, SedeRepository sedeRepository,
                              InventarioRepository inventarioRepository,
                              RequerimientoRepository requerimientoRepository) {
        this.repository = repository;
        this.sedeRepository = sedeRepository;
        this.inventarioRepository = inventarioRepository;
        this.requerimientoRepository = requerimientoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlmacenResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AlmacenResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Override
    public AlmacenResponse crear(AlmacenRequest r) {
        Sede sede = buscarSede(r.sedeId());
        String codigo = r.codigo().trim();
        if (repository.existsByCodigoIgnoreCase(codigo)) {
            throw new BusinessRuleException("Ya existe un almacén con el código " + codigo);
        }
        return toResponse(repository.save(
                Almacen.builder().sede(sede).codigo(r.codigo().trim()).nombre(r.nombre().trim()).activo(true).build()));
    }

    @Override
    public AlmacenResponse actualizar(Long id, AlmacenRequest r) {
        Almacen a = buscar(id);
        String codigo = r.codigo().trim();
        if (repository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new BusinessRuleException("Ya existe otro almacén con el código " + codigo);
        }
        if (Boolean.FALSE.equals(r.activo()) && Boolean.TRUE.equals(a.getActivo())) {
            validarSePuedeDesactivar(a);
        }
        a.setSede(buscarSede(r.sedeId()));
        a.setCodigo(codigo);
        a.setNombre(r.nombre().trim());
        if (r.activo() != null) a.setActivo(r.activo());
        return toResponse(repository.save(a));
    }

    @Override
    public void desactivar(Long id) {
        Almacen a = buscar(id);
        validarSePuedeDesactivar(a);
        a.setActivo(false);
        repository.save(a);
    }

    /** Un almacén con existencias o con requerimientos abiertos no se puede desactivar. */
    private void validarSePuedeDesactivar(Almacen a) {
        if (inventarioRepository.existsByAlmacenIdAndExistenciaGreaterThan(a.getId(), BigDecimal.ZERO)) {
            throw new BusinessRuleException("No se puede desactivar: el almacén todavía tiene existencias en inventario");
        }
        if (requerimientoRepository.existsByAlmacenIdAndEstadoNombreIn(a.getId(), List.of(
                EstadoRequerimientoNombre.PENDIENTE, EstadoRequerimientoNombre.EN_PROCESO,
                EstadoRequerimientoNombre.PARCIAL))) {
            throw new BusinessRuleException("No se puede desactivar: el almacén tiene requerimientos abiertos");
        }
    }

    private Almacen buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + id));
    }

    private Sede buscarSede(Long id) {
        return sedeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada: " + id));
    }

    private AlmacenResponse toResponse(Almacen a) {
        return new AlmacenResponse(a.getId(), a.getSede().getId(), a.getSede().getNombre(), a.getCodigo(),
                a.getNombre(), a.getActivo());
    }
}
