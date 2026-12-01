package cl.duoc.louaraya.catalogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.louaraya.catalogo.error.RecursoNoEncontradoException;
import cl.duoc.louaraya.catalogo.model.Producto;
import cl.duoc.louaraya.catalogo.repository.ProductoRepository;
import cl.duoc.louaraya.catalogo.service.ProductoService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    ProductoRepository repositorio;

    @Mock
    cl.duoc.louaraya.catalogo.service.AlmacenImagenes imagenes;

    @InjectMocks
    ProductoService servicio;

    private Producto ejemplo() {
        Producto p = new Producto();
        p.setId(99L);
        p.setNombre("Tapiz");
        p.setDescripcion("Tapiz de prueba");
        p.setCategoria("Interiores");
        p.setMaterial("Algodón");
        p.setDimensiones("90 x 70 cm");
        p.setPrecio(65000);
        return p;
    }

    @Test
    void crearIgnoraElIdQueLlegaEnElCuerpo() {
        when(repositorio.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));
        Producto guardado = servicio.crear(ejemplo());
        assertNull(guardado.getId());
    }

    @Test
    void obtenerLanzaErrorSiNoExiste() {
        when(repositorio.findById(5L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> servicio.obtener(5L));
    }

    @Test
    void actualizarCambiaLosCampos() {
        Producto existente = ejemplo();
        when(repositorio.buscarParaModificar(99L)).thenReturn(Optional.of(existente));
        when(repositorio.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));
        Producto nuevo = ejemplo();
        nuevo.setPrecio(70000);
        Producto resultado = servicio.actualizar(99L, nuevo);
        assertEquals(70000, resultado.getPrecio());
    }

    @Test
    void eliminarBorraElProductoExistente() {
        Producto existente = ejemplo();
        when(repositorio.buscarParaModificar(99L)).thenReturn(Optional.of(existente));
        servicio.eliminar(99L);
        verify(repositorio).delete(existente);
    }
}
