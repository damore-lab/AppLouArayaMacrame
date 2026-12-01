package cl.duoc.louaraya.usuarios;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;

@Configuration
@Profile("demo")
class DatosDemo {
    @Bean
    CommandLineRunner crearCuentas(UsuarioRepository repo, UsuarioService servicio,
                                  @Value("${USUARIOS_DEMO_PASSWORD}") String password) {
        return args -> {
            if (password.length() < 8 || password.length() > 256) {
                throw new IllegalArgumentException("La contraseña demo requiere entre 8 y 256 caracteres");
            }
            crear(repo, servicio, "Administradora", "admin", Usuario.Rol.ADMIN, password);
            crear(repo, servicio, "Ana", "ana", Usuario.Rol.CLIENTE, password);
            crear(repo, servicio, "Pedro", "pedro", Usuario.Rol.CLIENTE, password);
        };
    }

    private void crear(UsuarioRepository repo, UsuarioService servicio, String nombre,
                       String alias, Usuario.Rol rol, String password) {
        String correo = alias + "@lou.demo";
        if (repo.findByCorreo(correo).isEmpty()) {
            servicio.registrar(new Contratos.Registro(nombre, alias, correo, password), rol);
        }
    }
}
