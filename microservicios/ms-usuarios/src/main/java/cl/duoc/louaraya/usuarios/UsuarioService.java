package cl.duoc.louaraya.usuarios;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtEncoder firma;
    private final String emisor;
    private final String audiencia;

    UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtEncoder firma,
                   @Value("${usuarios.jwt.emisor}") String emisor,
                   @Value("${usuarios.jwt.audiencia}") String audiencia) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.firma = firma;
        this.emisor = emisor;
        this.audiencia = audiencia;
    }

    @Transactional
    public Contratos.Perfil registrar(Contratos.Registro datos, Usuario.Rol rol) {
        return guardar(new Usuario(datos, encoder.encode(datos.contrasena()), rol));
    }

    public Contratos.Sesion login(Contratos.Login login) {
        Usuario usuario = usuarios.findByCorreo(login.correo())
                .filter(u -> encoder.matches(login.contrasena(), u.contrasenaHash))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Instant ahora = Instant.now();
        Instant vence = ahora.plus(1, ChronoUnit.HOURS);
        var claims = JwtClaimsSet.builder().issuer(emisor).audience(List.of(audiencia))
                .subject(usuario.id.toString()).issuedAt(ahora).expiresAt(vence)
                .claim("rol", usuario.rol.name()).build();
        String token = firma.encode(JwtEncoderParameters.from(claims)).getTokenValue();
        return new Contratos.Sesion(token, vence, Contratos.Perfil.de(usuario));
    }

    public Contratos.Perfil perfil(long id) {
        return Contratos.Perfil.de(buscar(id));
    }

    @Transactional
    public Contratos.Perfil editar(long id, Contratos.Edicion datos) {
        Usuario usuario = buscar(id);
        usuario.nombre = datos.nombre();
        usuario.alias = datos.alias();
        return guardar(usuario);
    }

    private Usuario buscar(long id) {
        return usuarios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Contratos.Perfil guardar(Usuario usuario) {
        try {
            return Contratos.Perfil.de(usuarios.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException duplicado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Correo o alias ya registrado", duplicado);
        }
    }
}
