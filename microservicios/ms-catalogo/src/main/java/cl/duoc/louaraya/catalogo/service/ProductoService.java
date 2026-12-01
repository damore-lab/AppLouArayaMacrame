package cl.duoc.louaraya.catalogo.service;

import cl.duoc.louaraya.catalogo.error.RecursoNoEncontradoException;
import cl.duoc.louaraya.catalogo.model.Producto;
import cl.duoc.louaraya.catalogo.repository.ProductoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ProductoService {

    private final ProductoRepository repositorio;

    public ProductoService(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Producto> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public Producto obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + id + " no existe"));
    }

    public Producto crear(Producto producto) {
        producto.setId(null); // el id lo genera la base de datos
        return repositorio.save(producto);
    }

    public Producto actualizar(Long id, Producto datos) {
        Producto existente = obtener(id);
        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setCategoria(datos.getCategoria());
        existente.setMaterial(datos.getMaterial());
        existente.setDimensiones(datos.getDimensiones());
        existente.setPrecio(datos.getPrecio());
        existente.setDisponible(datos.isDisponible());
        existente.setImagenUri(datos.getImagenUri());
        return repositorio.save(existente);
    }

    public void eliminar(Long id) {
        Producto existente = obtener(id);
        repositorio.delete(existente);
    }
}
