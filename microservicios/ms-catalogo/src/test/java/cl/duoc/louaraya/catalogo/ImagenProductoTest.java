package cl.duoc.louaraya.catalogo;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:imagenes", "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
class ImagenProductoTest {
    @TempDir static Path archivos;
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;
    @Autowired cl.duoc.louaraya.catalogo.service.ProductoService productos;
    @MockBean JwtDecoder decoder;

    @DynamicPropertySource
    static void configurarDirectorio(DynamicPropertyRegistry registry) {
        registry.add("catalogo.imagenes.directorio", () -> archivos.toString());
    }

    @Test
    void fotoPublicaVersionadaTrasSubidaYReemplazoAdministrativo() throws Exception {
        configurarToken("ADMIN");
        long id = crearProducto();
        String base = "/api/productos/" + id;
        byte[] primera = jpeg(0x8899ab);
        byte[] segunda = jpeg(0x230a12);
        http.perform(get(base + "/imagen")).andExpect(status().isNotFound());
        http.perform(multipart(org.springframework.http.HttpMethod.PUT, base + "/imagen").file(archivo(primera)))
            .andExpect(status().isUnauthorized());
        configurarToken("CLIENTE");
        http.perform(multipart(org.springframework.http.HttpMethod.PUT, base + "/imagen").file(archivo(primera))
            .header("Authorization", "Bearer demo")).andExpect(status().isForbidden());
        configurarToken("ADMIN");
        String inicial = subir(base, primera);
        http.perform(get(inicial)).andExpect(content().contentType(MediaType.IMAGE_JPEG))
            .andExpect(content().bytes(primera));
        assertEquals(inicial, json.readTree(http.perform(get(base)).andReturn().getResponse()
            .getContentAsByteArray()).get("imagenUri").asText());
        String reemplazo = subir(base, segunda);
        assertNotEquals(inicial, reemplazo);
        http.perform(get(inicial)).andExpect(status().isNotFound());
        http.perform(get(reemplazo)).andExpect(content().bytes(segunda));
        http.perform(multipart(org.springframework.http.HttpMethod.PUT, base + "/imagen").file(archivo(new byte[]{1}))
            .header("Authorization", "Bearer demo")).andExpect(status().isBadRequest());
        http.perform(multipart(org.springframework.http.HttpMethod.PUT, base + "/imagen")
            .file(archivo(new byte[5 * 1024 * 1024 + 1]))
            .header("Authorization", "Bearer demo")).andExpect(status().isPayloadTooLarge());
        var archivoInterrumpido = new MockMultipartFile("archivo", primera) {
            @Override public byte[] getBytes() throws java.io.IOException {
                throw new java.io.IOException("Lectura interrumpida antes de terminar la escritura");
            }
        };
        assertThrows(java.io.IOException.class, () -> productos.guardarImagen(id, archivoInterrumpido));
        http.perform(get(reemplazo)).andExpect(content().bytes(segunda));
        try (var guardadas = Files.list(archivos)) { assertEquals(1, guardadas.count()); }
        http.perform(delete(base).header("Authorization", "Bearer demo")).andExpect(status().isNoContent());
        try (var guardadas = Files.list(archivos)) { assertEquals(0, guardadas.count()); }
    }

    private void configurarToken(String rol) {
        when(decoder.decode("demo")).thenReturn(Jwt.withTokenValue("demo").header("alg", "RS256")
            .subject("1").claim("rol", rol).build());
    }

    private long crearProducto() throws Exception {
        var respuesta = http.perform(post("/api/productos").header("Authorization", "Bearer demo")
            .contentType(MediaType.APPLICATION_JSON).content("""
                {"nombre":"Tapiz","descripcion":"Tejido","categoria":"Casa","material":"Lana",
                 "dimensiones":"1m","precio":1000,"imagenUri":"/archivo/local.jpg"}
                """)).andExpect(status().isCreated()).andExpect(jsonPath("$.imagenUri").doesNotExist()).andReturn();
        return json.readTree(respuesta.getResponse().getContentAsByteArray()).get("id").asLong();
    }

    private String subir(String base, byte[] bytes) throws Exception {
        var respuesta = http.perform(multipart(org.springframework.http.HttpMethod.PUT, base + "/imagen")
            .file(archivo(bytes)).header("Authorization", "Bearer demo")).andExpect(status().isOk()).andReturn();
        return json.readTree(respuesta.getResponse().getContentAsByteArray()).get("imagenUri").asText();
    }

    private MockMultipartFile archivo(byte[] bytes) {
        return new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", bytes);
    }

    private byte[] jpeg(int color) throws Exception {
        var foto = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        foto.setRGB(0, 0, color);
        var salida = new ByteArrayOutputStream();
        assertTrue(ImageIO.write(foto, "jpeg", salida));
        return salida.toByteArray();
    }
}
