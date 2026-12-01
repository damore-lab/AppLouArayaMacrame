package cl.duoc.louaraya.catalogo.service;

import cl.duoc.louaraya.catalogo.error.RecursoNoEncontradoException;
import cl.duoc.louaraya.catalogo.model.Campana;
import cl.duoc.louaraya.catalogo.repository.CampanaRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class CampanaService {

    private final CampanaRepository repositorio;

    public CampanaService(CampanaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Campana> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public Campana obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Campaña " + id + " no existe"));
    }

    public List<Campana> activas() {
        return repositorio.findByActivaTrueOrderByIdDesc();
    }

    public Campana activa(Long id) {
        return repositorio.findByIdAndActivaTrue(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Campaña " + id + " no existe"));
    }

    public Campana crear(Campana campana) {
        campana.setId(null);
        return repositorio.save(campana);
    }

    public Campana actualizar(Long id, Campana datos) {
        Campana existente = obtener(id);
        existente.setTitulo(datos.getTitulo());
        existente.setDescripcion(datos.getDescripcion());
        existente.setFecha(datos.getFecha());
        existente.setActiva(datos.isActiva());
        return repositorio.save(existente);
    }

    public void eliminar(Long id) {
        repositorio.delete(obtener(id));
    }
}
