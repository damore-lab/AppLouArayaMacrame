package cl.duoc.louaraya.solicitudes;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.louaraya.solicitudes.controller.SolicitudController;
import cl.duoc.louaraya.solicitudes.error.EstadoInvalidoException;
import cl.duoc.louaraya.solicitudes.model.Solicitud;
import cl.duoc.louaraya.solicitudes.service.SolicitudService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SolicitudController.class)
class SolicitudControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    SolicitudService servicio;

    @Test
    void listarPorUsuarioDevuelveJson() throws Exception {
        Solicitud s = new Solicitud();
        s.setId(1L);
        s.setEvento("Matrimonio");
        when(servicio.listar(2)).thenReturn(List.of(s));
        mockMvc.perform(get("/api/solicitudes").param("usuarioId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].evento").value("Matrimonio"));
    }

    @Test
    void estadoInvalidoDevuelve400() throws Exception {
        when(servicio.cambiarEstado(1L, "Raro")).thenThrow(new EstadoInvalidoException("no permitido"));
        mockMvc.perform(patch("/api/solicitudes/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"Raro\"}"))
                .andExpect(status().isBadRequest());
    }
}
