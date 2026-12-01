package cl.duoc.louaraya.solicitudes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.louaraya.solicitudes.error.EstadoInvalidoException;
import cl.duoc.louaraya.solicitudes.error.RecursoNoEncontradoException;
import cl.duoc.louaraya.solicitudes.model.Solicitud;
import cl.duoc.louaraya.solicitudes.repository.SolicitudRepository;
import cl.duoc.louaraya.solicitudes.service.SolicitudService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SolicitudServiceTest {

    @Mock
    SolicitudRepository repositorio;

    @InjectMocks
    SolicitudService servicio;

    private Solicitud ejemplo() {
        Solicitud s = new Solicitud();
        s.setId(8L);
        s.setUsuarioId(2);
        s.setEvento("Matrimonio");
        s.setMedidas("200 x 100 cm");
        s.setMaterial("Algodón");
        s.setColores("Crema");
        s.setFecha("20/12/2026");
        s.setEstado("Entregado");
        return s;
    }

    @Test
    void crearSiempreDejaLaSolicitudPendienteYSinId() {
        when(repositorio.save(any(Solicitud.class))).thenAnswer(i -> i.getArgument(0));
        Solicitud guardada = servicio.crear(ejemplo(), 3000000000L);
        assertEquals(3000000000L, guardada.getUsuarioId());
        assertNull(guardada.getId());
        assertEquals("Pendiente", guardada.getEstado());
        assertTrue(guardada.getCreado() > 0);
    }

    @Test
    void cambiarEstadoRechazaValoresDesconocidos() {
        assertThrows(EstadoInvalidoException.class, () -> servicio.cambiarEstado(8L, "Inventado"));
    }

    @Test
    void cambiarEstadoActualizaLaSolicitud() {
        when(repositorio.findById(8L)).thenReturn(Optional.of(ejemplo()));
        when(repositorio.save(any(Solicitud.class))).thenAnswer(i -> i.getArgument(0));
        assertEquals("Confirmado", servicio.cambiarEstado(8L, "Confirmado").getEstado());
    }

    @Test
    void obtenerInexistenteLanzaError() {
        when(repositorio.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> servicio.obtener(1L));
    }

    @Test
    void listarPorUsuarioUsaElFiltro() {
        when(repositorio.findByUsuarioIdOrderByCreadoDesc(2)).thenReturn(List.of(ejemplo()));
        assertEquals(1, servicio.listarPropias(2).size());
        verify(repositorio).findByUsuarioIdOrderByCreadoDesc(2);
    }

    @Test
    void soloTitularYAdminLeenElDetalle() {
        when(repositorio.findById(8L)).thenReturn(Optional.of(ejemplo()));
        assertThrows(RecursoNoEncontradoException.class, () -> servicio.obtenerVisible(8L, 3L, false));
        assertEquals(8L, servicio.obtenerVisible(8L, 2L, false).getId());
        assertEquals(8L, servicio.obtenerVisible(8L, 3L, true).getId());
    }

    @Test
    void listarSinUsuarioDevuelveTodas() {
        when(repositorio.findAllByOrderByCreadoDesc()).thenReturn(List.of(ejemplo(), ejemplo()));
        assertEquals(2, servicio.listarTodas().size());
    }
}
