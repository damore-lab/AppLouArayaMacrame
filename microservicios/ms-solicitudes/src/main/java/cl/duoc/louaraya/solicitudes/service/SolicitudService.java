package cl.duoc.louaraya.solicitudes.service;

import cl.duoc.louaraya.solicitudes.error.EstadoInvalidoException;
import cl.duoc.louaraya.solicitudes.error.RecursoNoEncontradoException;
import cl.duoc.louaraya.solicitudes.model.Solicitud;
import cl.duoc.louaraya.solicitudes.repository.SolicitudRepository;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class SolicitudService {

    /** Estados que usa la app Android. */
    public static final Set<String> ESTADOS = Set.of("Pendiente", "Confirmado", "Entregado");

    private final SolicitudRepository repositorio;

    public SolicitudService(SolicitudRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** Si se entrega usuarioId devuelve solo las de ese cliente; si no, todas (vista administradora). */
    public List<Solicitud> listar(Integer usuarioId) {
        if (usuarioId == null) {
            return repositorio.findAllByOrderByCreadoDesc();
        }
        return repositorio.findByUsuarioIdOrderByCreadoDesc(usuarioId);
    }

    public Solicitud obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud " + id + " no existe"));
    }

    public Solicitud crear(Solicitud solicitud) {
        solicitud.setId(null);
        solicitud.setEstado(Solicitud.PENDIENTE);
        solicitud.setCreado(System.currentTimeMillis());
        if (solicitud.getObservaciones() == null) {
            solicitud.setObservaciones("");
        }
        return repositorio.save(solicitud);
    }

    public Solicitud cambiarEstado(Long id, String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new EstadoInvalidoException("Estado no permitido: " + estado);
        }
        Solicitud existente = obtener(id);
        existente.setEstado(estado);
        return repositorio.save(existente);
    }

    public void eliminar(Long id) {
        repositorio.delete(obtener(id));
    }
}
