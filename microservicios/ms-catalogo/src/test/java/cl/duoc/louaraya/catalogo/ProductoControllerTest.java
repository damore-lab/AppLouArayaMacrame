package cl.duoc.louaraya.catalogo;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.louaraya.catalogo.controller.ProductoController;
import cl.duoc.louaraya.catalogo.error.RecursoNoEncontradoException;
import cl.duoc.louaraya.catalogo.model.Producto;
import cl.duoc.louaraya.catalogo.service.ProductoService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@org.springframework.context.annotation.Import(cl.duoc.louaraya.catalogo.config.SeguridadApi.class)
@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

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
    ProductoService servicio;

    @Test
    void listarDevuelveLosProductos() throws Exception {
        Producto p = new Producto();
        p.setId(1L);
        p.setNombre("Tapiz");
        when(servicio.listar()).thenReturn(List.of(p));
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Tapiz"));
    }

    @Test
    void obtenerInexistenteDevuelve404() throws Exception {
        when(servicio.obtener(7L)).thenThrow(new RecursoNoEncontradoException("Producto 7 no existe"));
        mockMvc.perform(get("/api/productos/7"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearConPrecioCeroDevuelve400() throws Exception {
        String json = "{\"nombre\":\"A\",\"descripcion\":\"B\",\"categoria\":\"C\","
                + "\"material\":\"D\",\"dimensiones\":\"E\",\"precio\":0}";
        mockMvc.perform(post("/api/productos").header("Authorization", bearer("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crearValidoDevuelve201() throws Exception {
        Producto guardado = new Producto();
        guardado.setId(3L);
        guardado.setNombre("A");
        when(servicio.crear(any(Producto.class))).thenReturn(guardado);
        String json = "{\"nombre\":\"A\",\"descripcion\":\"B\",\"categoria\":\"C\","
                + "\"material\":\"D\",\"dimensiones\":\"E\",\"precio\":1000}";
        mockMvc.perform(post("/api/productos").header("Authorization", bearer("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3));
    }

    @Test
    void escrituraRequiereAdministracion() throws Exception {
        mockMvc.perform(post("/api/productos")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/productos").header("Authorization", bearer("CLIENTE")))
                .andExpect(status().isForbidden());
    }
}
