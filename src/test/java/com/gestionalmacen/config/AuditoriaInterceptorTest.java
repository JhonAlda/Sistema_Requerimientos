package com.gestionalmacen.config;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.gestionalmacen.service.interfaces.AuditoriaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class AuditoriaInterceptorTest {
    @Mock private AuditoriaService auditoriaService;

    @AfterEach
    void limpiarSeguridad() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void registraAutomaticamenteUnaOperacionExitosaDeEscritura() {
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated("operador", "n/a", List.of()));
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/requerimientos");
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(201);

        new AuditoriaInterceptor(auditoriaService).afterCompletion(request, response, new Object(), null);

        verify(auditoriaService).registrar(
            "operador", "CREAR", "REQUERIMIENTOS", null,
            "POST /api/requerimientos (HTTP 201)");
    }

    @Test
    void noRegistraLecturasNiOperacionesFallidas() {
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated("operador", "n/a", List.of()));
        AuditoriaInterceptor interceptor = new AuditoriaInterceptor(auditoriaService);
        MockHttpServletResponse response = new MockHttpServletResponse();

        interceptor.afterCompletion(
            new MockHttpServletRequest("GET", "/api/usuarios"), response, new Object(), null);
        response.setStatus(400);
        interceptor.afterCompletion(
            new MockHttpServletRequest("POST", "/api/usuarios"), response, new Object(), null);

        verify(auditoriaService, never()).registrar(
            org.mockito.ArgumentMatchers.anyString(),
            org.mockito.ArgumentMatchers.anyString(),
            org.mockito.ArgumentMatchers.anyString(),
            org.mockito.ArgumentMatchers.nullable(String.class),
            org.mockito.ArgumentMatchers.anyString());
    }
}
