package cl.duoc.louaraya.usuarios;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
class ClavePublicaController {
    private final JWKSet publica;

    ClavePublicaController(RSAKey clave) {
        publica = new JWKSet(clave.toPublicJWK());
    }

    @GetMapping("/.well-known/jwks.json")
    Map<String, Object> claves() { return publica.toJSONObject(); }
}
