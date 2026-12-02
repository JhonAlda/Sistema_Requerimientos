package com.gestionalmacen.config;

import com.gestionalmacen.service.interfaces.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuditoriaInterceptor implements HandlerInterceptor {
    private final AuditoriaService auditoriaService;

    public AuditoriaInterceptor(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                @NonNull Object handler, @Nullable Exception exception) {
        String path = request.getRequestURI();
        if (exception != null || response.getStatus() < 200 || response.getStatus() >= 300 ||
            !path.startsWith("/api/") || path.startsWith("/api/auth/") ||
            path.equals("/api/auditoria") || path.startsWith("/api/auditoria/") ||
            !isWrite(request.getMethod())) {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() ||
            "anonymousUser".equals(authentication.getName())) {
            return;
        }

        String[] segments = path.substring("/api/".length()).split("/");
        String entity = segments.length == 0 ? "API" : segments[0].toUpperCase();
        String entityId = null;
        for (int index = segments.length - 1; index > 0; index--) {
            if (segments[index].matches("\\d+")) {
                entityId = segments[index];
                break;
            }
        }
        String action = switch (request.getMethod()) {
            case "POST" -> "CREAR";
            case "PUT", "PATCH" -> "ACTUALIZAR";
            case "DELETE" -> "ELIMINAR";
            default -> request.getMethod();
        };
        auditoriaService.registrar(
            authentication.getName(),
            action,
            entity,
            entityId,
            request.getMethod() + " " + path + " (HTTP " + response.getStatus() + ")");
    }

    private static boolean isWrite(String method) {
        return "POST".equals(method) || "PUT".equals(method) ||
            "PATCH".equals(method) || "DELETE".equals(method);
    }
}
