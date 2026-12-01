package cl.duoc.louaraya.catalogo;

import cl.duoc.louaraya.catalogo.config.SeguridadApi;
import cl.duoc.louaraya.catalogo.controller.CampanaController;
import cl.duoc.louaraya.catalogo.service.CampanaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CampanaController.class)
@Import(SeguridadApi.class)
class CampanaControllerTest {
    @Autowired MockMvc http;
    @MockBean JwtDecoder decoder;
    @MockBean CampanaService servicio;

    @Test
    void lecturasPublicasConsultanSoloCampanasActivas() throws Exception {
        http.perform(get("/api/campanas")).andExpect(status().isOk());
        verify(servicio).activas();
        http.perform(get("/api/campanas/3")).andExpect(status().isOk());
        verify(servicio).activa(3L);
        http.perform(get("/api/campanas/admin")).andExpect(status().isUnauthorized());
    }
}
