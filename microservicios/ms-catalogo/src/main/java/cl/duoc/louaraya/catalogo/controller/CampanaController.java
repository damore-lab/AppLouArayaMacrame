package cl.duoc.louaraya.catalogo.controller;

import cl.duoc.louaraya.catalogo.model.Campana;
import cl.duoc.louaraya.catalogo.service.CampanaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints CRUD de campañas: /api/campanas */
@RestController
@RequestMapping("/api/campanas")
public class CampanaController {

    private final CampanaService servicio;

    public CampanaController(CampanaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Campana> listar() {
        return servicio.activas();
    }

    @GetMapping("/admin")
    public List<Campana> administracion() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Campana obtener(@PathVariable Long id) {
        return servicio.activa(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Campana crear(@Valid @RequestBody Campana campana) {
        return servicio.crear(campana);
    }

    @PutMapping("/{id}")
    public Campana actualizar(@PathVariable Long id, @Valid @RequestBody Campana campana) {
        return servicio.actualizar(id, campana);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
