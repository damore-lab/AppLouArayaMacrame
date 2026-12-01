package cl.duoc.louaraya.solicitudes.repository;

import cl.duoc.louaraya.solicitudes.model.Solicitud;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

    List<Solicitud> findByUsuarioIdOrderByCreadoDesc(long usuarioId);

    List<Solicitud> findAllByOrderByCreadoDesc();
}
