package cl.duoc.louaraya.usuarios;

import com.nimbusds.jose.jwk.*;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.interfaces.RSAPublicKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class Seguridad {
    @Bean
    RSAKey clave(@Value("${usuarios.jwt.almacen}") Path ruta,
                 @Value("${usuarios.jwt.password}") String password) throws Exception {
        KeyStore almacen = KeyStore.getInstance("PKCS12");
        try (InputStream entrada = Files.newInputStream(ruta)) {
            almacen.load(entrada, password.toCharArray());
        }
        RSAKey clave = RSAKey.load(almacen, "usuarios", password.toCharArray());
        if (clave == null || !clave.isPrivate()) {
            throw new IllegalStateException("El almacén debe contener el par RSA con alias usuarios");
        }
        return clave;
    }

    @Bean
    JwtEncoder firma(RSAKey clave) {
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(clave)));
    }

    @Bean
    JwtDecoder verificador(RSAKey clave, @Value("${usuarios.jwt.emisor}") String emisor,
                           @Value("${usuarios.jwt.audiencia}") String audiencia) throws Exception {
        RSAPublicKey publica = clave.toRSAPublicKey();
        var decoder = NimbusJwtDecoder.withPublicKey(publica).build();
        var destino = new JwtClaimValidator<java.util.List<String>>("aud",
                valores -> valores != null && valores.contains(audiencia));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(emisor), destino));
        return decoder;
    }

    @Bean
    PasswordEncoder encoder() { return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8(); }

    @Bean
    SecurityFilterChain cadenaDeFiltros(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/registro").permitAll()
                        .requestMatchers(HttpMethod.GET, "/.well-known/jwks.json").permitAll()
                        .requestMatchers("/api/usuarios/me").authenticated()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(s -> s.jwt(Customizer.withDefaults())).build();
    }
}
