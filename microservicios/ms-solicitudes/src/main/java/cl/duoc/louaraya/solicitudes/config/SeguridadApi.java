package cl.duoc.louaraya.solicitudes.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SeguridadApi {
    @Bean
    SecurityFilterChain cadenaApi(HttpSecurity http) throws Exception {
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        var autenticacion = new JwtAuthenticationConverter();
        autenticacion.setJwtGrantedAuthoritiesConverter(roles);
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/solicitudes").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/solicitudes/mias", "/api/solicitudes/{id}").hasAnyRole("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/solicitudes").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.PATCH, "/api/solicitudes/{id}/estado").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/solicitudes/{id}").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .oauth2ResourceServer(s -> s.jwt(j -> j.jwtAuthenticationConverter(autenticacion)))
                .build();
    }
}
