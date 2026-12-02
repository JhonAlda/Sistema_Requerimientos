
package com.gestionalmacen.service.interfaces;

import com.gestionalmacen.dto.response.AuditoriaResponse;
import com.gestionalmacen.entity.Auditoria;
import com.gestionalmacen.entity.Usuario;
import com.gestionalmacen.repository.AuditoriaRepository;
import com.gestionalmacen.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaService(
            AuditoriaRepository auditoriaRepository,
            UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public void registrar(
            String username,
            String accion,
            String entidadNombre,
            String entidadId,
            String detalle) {

        Usuario usuario = usuarioRepository.findByUsername(username)
            .orElseThrow(() ->
                new IllegalArgumentException("Usuario no encontrado: " + username));

        Auditoria auditoria = Auditoria.builder()
            .usuario(usuario)
            .accion(accion)
            .entidadNombre(entidadNombre)
            .entidadId(entidadId)
            .detalle(detalle)
            .build();

        auditoriaRepository.save(Objects.requireNonNull(auditoria));
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> listarRecientes() {
        return auditoriaRepository.findTop500ByOrderByFechaDesc().stream()
            .map(entry -> new AuditoriaResponse(
                entry.getId(),
                entry.getUsuario() == null ? "Sistema" : entry.getUsuario().getNombres(),
                entry.getUsuario() == null ? "sistema" : entry.getUsuario().getUsername(),
                entry.getAccion(),
                entry.getEntidadNombre(),
                entry.getEntidadId(),
                entry.getDetalle(),
                entry.getFecha()))
            .toList();
    }
}
