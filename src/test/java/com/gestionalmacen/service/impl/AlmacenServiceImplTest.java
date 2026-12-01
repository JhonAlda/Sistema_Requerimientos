package com.gestionalmacen.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gestionalmacen.dto.request.AlmacenRequest;
import com.gestionalmacen.dto.response.AlmacenResponse;
import com.gestionalmacen.entity.Almacen;
import com.gestionalmacen.entity.Sede;
import com.gestionalmacen.exception.BusinessRuleException;
import com.gestionalmacen.repository.AlmacenRepository;
import com.gestionalmacen.repository.InventarioRepository;
import com.gestionalmacen.repository.RequerimientoRepository;
import com.gestionalmacen.repository.SedeRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AlmacenServiceImplTest {
    @Mock private AlmacenRepository repository;
    @Mock private SedeRepository sedeRepository;
    @Mock private InventarioRepository inventarioRepository;
    @Mock private RequerimientoRepository requerimientoRepository;

    @InjectMocks private AlmacenServiceImpl service;

    private Sede sede() {
        return Sede.builder().id(1L).nombre("Sede Central").build();
    }

    private Almacen almacen(boolean activo) {
        return Almacen.builder().id(5L).sede(sede()).codigo("ALM-01").nombre("Principal").activo(activo).build();
    }

    @Test
    void noCreaAlmacenConCodigoRepetido() {
        when(sedeRepository.findById(1L)).thenReturn(Optional.of(sede()));
        when(repository.existsByCodigoIgnoreCase("ALM-01")).thenReturn(true);

        assertThrows(BusinessRuleException.class,
            () -> service.crear(new AlmacenRequest(1L, " ALM-01 ", "Principal", null)));
        verify(repository, never()).save(any());
    }

    @Test
    void noDesactivaAlmacenConExistencias() {
        when(repository.findById(5L)).thenReturn(Optional.of(almacen(true)));
        when(inventarioRepository.existsByAlmacenIdAndExistenciaGreaterThan(5L, BigDecimal.ZERO)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> service.desactivar(5L));
        verify(repository, never()).save(any());
    }

    @Test
    void noDesactivaAlmacenConRequerimientosAbiertos() {
        when(repository.findById(5L)).thenReturn(Optional.of(almacen(true)));
        when(requerimientoRepository.existsByAlmacenIdAndEstadoNombreIn(org.mockito.ArgumentMatchers.eq(5L), anyList()))
            .thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> service.desactivar(5L));
    }

    @Test
    void desactivaAlmacenSinExistenciasNiRequerimientosAbiertos() {
        Almacen a = almacen(true);
        when(repository.findById(5L)).thenReturn(Optional.of(a));

        service.desactivar(5L);

        assertFalse(a.getActivo());
        verify(repository).save(a);
    }

    @Test
    void actualizarConActivoTrueReactivaElAlmacen() {
        Almacen a = almacen(false);
        when(repository.findById(5L)).thenReturn(Optional.of(a));
        when(sedeRepository.findById(1L)).thenReturn(Optional.of(sede()));
        when(repository.save(a)).thenReturn(a);

        AlmacenResponse response = service.actualizar(5L, new AlmacenRequest(1L, "ALM-01", "Principal", true));

        assertEquals(true, response.activo());
    }
}
