package cl.duoc.louaraya.catalogo.service;

import cl.duoc.louaraya.catalogo.error.RecursoNoEncontradoException;
import cl.duoc.louaraya.catalogo.model.Producto;
import cl.duoc.louaraya.catalogo.repository.ProductoRepository;
import java.io.IOException;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductoService {

    private final ProductoRepository repositorio;

    private final AlmacenImagenes imagenes;

    public ProductoService(ProductoRepository repositorio, AlmacenImagenes imagenes) {
        this.repositorio = repositorio;
        this.imagenes = imagenes;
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
        producto.asignarImagen(null);
        return repositorio.save(producto);
    }

    @Transactional
    public Producto actualizar(Long id, Producto datos) {
        Producto existente = obtenerParaModificar(id);
        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setCategoria(datos.getCategoria());
        existente.setMaterial(datos.getMaterial());
        existente.setDimensiones(datos.getDimensiones());
        existente.setPrecio(datos.getPrecio());
        existente.setDisponible(datos.isDisponible());
        return repositorio.save(existente);
    }

    @Transactional(rollbackFor = IOException.class)
    public Producto guardarImagen(Long id, MultipartFile archivo) throws IOException {
        Producto producto = obtenerParaModificar(id);
        producto.asignarImagen(imagenes.reemplazar(archivo, producto.claveImagen()));
        return producto;
    }

    @Transactional
    public byte[] leerImagen(Long id, String version) throws IOException {
        Producto producto = repositorio.buscarParaLeerImagen(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + id + " no existe"));
        return imagenes.leer(producto.claveImagen(), version);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = obtenerParaModificar(id);
        repositorio.delete(producto);
        imagenes.borrarAlConfirmar(producto.claveImagen());
    }

    private Producto obtenerParaModificar(Long id) {
        return repositorio.buscarParaModificar(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + id + " no existe"));
    }
}
