package cl.duoc.louaraya.catalogo.config;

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
                        .requestMatchers("/api/campanas/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/productos/**", "/api/campanas/**").permitAll()
                        .requestMatchers("/api/productos/**", "/api/campanas/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .oauth2ResourceServer(s -> s.jwt(j -> j.jwtAuthenticationConverter(autenticacion)))
                .build();
    }
}
