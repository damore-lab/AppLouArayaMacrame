package cl.duoc.louaraya.solicitudes.controller;

import cl.duoc.louaraya.solicitudes.model.CambioEstado;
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
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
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
    public List<SolicitudRespuesta> listar() {
        return servicio.listarTodas().stream().map(SolicitudRespuesta::de).toList();
    }

    @GetMapping("/mias")
    public List<SolicitudRespuesta> mias(JwtAuthenticationToken cuenta) {
        return servicio.listarPropias(Long.parseLong(cuenta.getName())).stream().map(SolicitudRespuesta::de).toList();
    }

    @GetMapping("/{id}")
    public SolicitudRespuesta obtener(@PathVariable Long id, JwtAuthenticationToken cuenta) {
        boolean admin = cuenta.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return SolicitudRespuesta.de(servicio.obtenerVisible(id, Long.parseLong(cuenta.getName()), admin));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudRespuesta crear(@Valid @RequestBody AltaSolicitud datos, JwtAuthenticationToken cuenta) {
        return SolicitudRespuesta.de(servicio.crear(datos.aSolicitud(), Long.parseLong(cuenta.getName())));
    }

    @PatchMapping("/{id}/estado")
    public SolicitudRespuesta cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstado cambio) {
        return SolicitudRespuesta.de(servicio.cambiarEstado(id, cambio.getEstado()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
