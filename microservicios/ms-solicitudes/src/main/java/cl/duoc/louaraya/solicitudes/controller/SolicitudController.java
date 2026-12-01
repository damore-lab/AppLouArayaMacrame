package cl.duoc.louaraya.solicitudes.controller;

import cl.duoc.louaraya.solicitudes.model.CambioEstado;
import cl.duoc.louaraya.solicitudes.model.Solicitud;
import cl.duoc.louaraya.solicitudes.service.SolicitudService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de solicitudes: /api/solicitudes */
@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {

    private final SolicitudService servicio;

    public SolicitudController(SolicitudService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Solicitud> listar(@RequestParam(required = false) Integer usuarioId) {
        return servicio.listar(usuarioId);
    }

    @GetMapping("/{id}")
    public Solicitud obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Solicitud crear(@Valid @RequestBody Solicitud solicitud) {
        return servicio.crear(solicitud);
    }

    @PatchMapping("/{id}/estado")
    public Solicitud cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstado cambio) {
        return servicio.cambiarEstado(id, cambio.getEstado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
