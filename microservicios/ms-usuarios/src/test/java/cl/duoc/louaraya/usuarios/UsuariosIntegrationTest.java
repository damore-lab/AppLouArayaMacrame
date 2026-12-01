package cl.duoc.louaraya.usuarios;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.*;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cuentas", "eureka.client.enabled=false",
        "spring.profiles.active=demo", "USUARIOS_DEMO_PASSWORD=solo-para-pruebas"
})
@AutoConfigureMockMvc
@TestExecutionListeners(DependencyInjectionTestExecutionListener.class)
class UsuariosIntegrationTest {
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;

    @DynamicPropertySource
    static void configurarFirma(DynamicPropertyRegistry properties) throws Exception {
        Path dir = Files.createTempDirectory("usuarios-test");
        Path archivo = dir.resolve("test.p12");
        dir.toFile().deleteOnExit();
        archivo.toFile().deleteOnExit();
        String comando = System.getProperty("os.name").startsWith("Windows") ? "keytool.exe" : "keytool";
        var proceso = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", comando).toString(),
                "-genkeypair", "-alias", "usuarios", "-keyalg", "RSA", "-keysize", "2048",
                "-storetype", "PKCS12", "-keystore", archivo.toString(), "-storepass", "test-local",
                "-dname", "CN=usuarios-test").start();
        assertThat(proceso.waitFor()).isZero();
        properties.add("usuarios.jwt.almacen", archivo::toString);
        properties.add("usuarios.jwt.password", () -> "test-local");
    }

    @Test
    void registraClienteYComparteIdentidadEntreSesiones() throws Exception {
        String alta = json.writeValueAsString(Map.of("nombre", "Cliente", "alias", "cliente",
                "correo", " Cliente@example.com ", "contrasena", "solo-para-pruebas"));
        http.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(alta))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.correo").value("cliente@example.com"))
                .andExpect(jsonPath("$.contrasenaHash").doesNotExist());
        http.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(alta))
                .andExpect(status().isConflict());
        JsonNode primera = login("cliente@example.com");
        JsonNode segunda = login("CLIENTE@example.com");
        assertThat(primera.at("/perfil/id")).isEqualTo(segunda.at("/perfil/id"));
        http.perform(patch("/api/usuarios/me").header("Authorization", "Bearer " + primera.get("token").asText())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Ana María\",\"alias\":\"nueva\"}"))
                .andExpect(status().isOk());
        http.perform(get("/api/usuarios/me").header("Authorization", "Bearer " + segunda.get("token").asText()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.alias").value("nueva"));
    }

    @Test
    void exigeSesionYPublicaSoloLaClavePublica() throws Exception {
        http.perform(get("/api/usuarios/me")).andExpect(status().isUnauthorized());
        http.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"ana@lou.demo\",\"contrasena\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());
        http.perform(get("/.well-known/jwks.json")).andExpect(status().isOk())
                .andExpect(jsonPath("$.keys[0].n").isString()).andExpect(jsonPath("$.keys[0].d").doesNotExist());
        assertThat(login("admin@lou.demo").at("/perfil/rol").asText()).isEqualTo("ADMIN");
    }

    private JsonNode login(String correo) throws Exception {
        var respuesta = http.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("correo", correo, "contrasena", "solo-para-pruebas"))))
                .andExpect(status().isOk()).andReturn().getResponse();
        return json.readTree(respuesta.getContentAsByteArray());
    }
}
