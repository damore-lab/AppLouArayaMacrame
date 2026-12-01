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

@org.springframework.context.annotation.Import(cl.duoc.louaraya.solicitudes.config.SeguridadApi.class)
@WebMvcTest(SolicitudController.class)
class SolicitudControllerTest {

    @MockBean
    org.springframework.security.oauth2.jwt.JwtDecoder decoder;

    private String bearer(String rol) {
        var jwt = org.springframework.security.oauth2.jwt.Jwt.withTokenValue("sesion")
                .header("alg", "RS256").subject("2").claim("rol", rol).build();
        when(decoder.decode("sesion")).thenReturn(jwt);
        return "Bearer sesion";
    }

    @Autowired
    MockMvc mockMvc;

    @MockBean
    SolicitudService servicio;

    @Test
    void listarPorUsuarioDevuelveJson() throws Exception {
        Solicitud s = new Solicitud();
        s.setId(1L);
        s.setEvento("Matrimonio");
        when(servicio.listarPropias(2)).thenReturn(List.of(s));
        mockMvc.perform(get("/api/solicitudes/mias").header("Authorization", bearer("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].evento").value("Matrimonio"));
    }

    @Test
    void estadoInvalidoDevuelve400() throws Exception {
        when(servicio.cambiarEstado(1L, "Raro")).thenThrow(new EstadoInvalidoException("no permitido"));
        mockMvc.perform(patch("/api/solicitudes/1/estado").header("Authorization", bearer("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"Raro\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listaGlobalYEdicionSonAdministrativas() throws Exception {
        mockMvc.perform(get("/api/solicitudes/mias")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/solicitudes").header("Authorization", bearer("CLIENTE")))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/solicitudes/1/estado").header("Authorization", bearer("CLIENTE")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/solicitudes").header("Authorization", bearer("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void altaTomaElPropietarioDeLaSesion() throws Exception {
        when(servicio.crear(org.mockito.ArgumentMatchers.any(Solicitud.class), org.mockito.ArgumentMatchers.eq(2L)))
                .thenReturn(new Solicitud());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/solicitudes")
                .header("Authorization", bearer("CLIENTE")).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"evento":"Feria","medidas":"1m","material":"Lana","colores":"Azul","fecha":"lunes"}
                        """)).andExpect(status().isCreated());
        org.mockito.Mockito.verify(servicio).crear(org.mockito.ArgumentMatchers.any(Solicitud.class),
                org.mockito.ArgumentMatchers.eq(2L));
    }
}
