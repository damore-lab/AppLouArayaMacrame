package cl.duoc.louaraya.usuarios;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
class UsuariosController {
    private final UsuarioService usuarios;

    UsuariosController(UsuarioService usuarios) { this.usuarios = usuarios; }

    @PostMapping("/auth/registro")
    @ResponseStatus(HttpStatus.CREATED)
    Contratos.Perfil registrar(@Valid @RequestBody Contratos.Registro datos) {
        return usuarios.registrar(datos, Usuario.Rol.CLIENTE);
    }

    @PostMapping("/auth/login")
    Contratos.Sesion login(@Valid @RequestBody Contratos.Login datos) {
        return usuarios.login(datos);
    }

    @GetMapping("/usuarios/me")
    Contratos.Perfil perfil(@AuthenticationPrincipal Jwt identidad) {
        return usuarios.perfil(Long.parseLong(identidad.getSubject()));
    }

    @PatchMapping("/usuarios/me")
    Contratos.Perfil editar(@AuthenticationPrincipal Jwt identidad, @Valid @RequestBody Contratos.Edicion datos) {
        return usuarios.editar(Long.parseLong(identidad.getSubject()), datos);
    }
}
