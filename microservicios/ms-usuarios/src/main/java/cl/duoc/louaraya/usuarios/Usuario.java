package cl.duoc.louaraya.usuarios;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
class Usuario {
    enum Rol { CLIENTE, ADMIN }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false)
    String nombre;
    @Column(nullable = false, unique = true)
    String alias;
    @Column(nullable = false, unique = true)
    String correo;
    @Column(nullable = false)
    String contrasenaHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    Rol rol;

    protected Usuario() {}

    Usuario(Contratos.Registro datos, String hash, Rol rol) {
        nombre = datos.nombre();
        alias = datos.alias();
        correo = datos.correo();
        contrasenaHash = hash;
        this.rol = rol;
    }
}
