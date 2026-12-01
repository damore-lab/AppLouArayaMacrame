package cl.duoc.louaraya.usuarios;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.Locale;

final class Contratos {
    private Contratos() {}

    private static String limpiar(String valor) {
        return valor == null ? null : valor.strip();
    }

    private static String normalizarCorreo(String valor) {
        return valor == null ? null : valor.strip().toLowerCase(Locale.ROOT);
    }

    record Registro(@NotBlank @Size(max=255) String nombre,
                    @NotBlank @Size(min=3, max=255) String alias,
                    @NotBlank @Email @Size(max=254) String correo,
                    @NotNull @Size(min=8, max=256) String contrasena) {
        Registro {
            nombre = limpiar(nombre);
            alias = limpiar(alias);
            correo = normalizarCorreo(correo);
        }
    }

    record Login(@NotBlank @Email @Size(max=254) String correo,
                 @NotEmpty @Size(max=256) String contrasena) {
        Login { correo = normalizarCorreo(correo); }
    }

    record Edicion(@NotBlank @Size(max=255) String nombre,
                   @NotBlank @Size(min=3, max=255) String alias) {
        Edicion {
            nombre = limpiar(nombre);
            alias = limpiar(alias);
        }
    }

    record Perfil(long id, String nombre, String alias, String correo, Usuario.Rol rol) {
        static Perfil de(Usuario usuario) {
            return new Perfil(usuario.id, usuario.nombre, usuario.alias, usuario.correo, usuario.rol);
        }
    }

    record Sesion(String token, Instant vence, Perfil perfil) {}
}
