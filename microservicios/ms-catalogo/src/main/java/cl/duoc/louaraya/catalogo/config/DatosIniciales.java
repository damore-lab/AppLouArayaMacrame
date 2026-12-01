package cl.duoc.louaraya.catalogo.config;

import cl.duoc.louaraya.catalogo.model.Campana;
import cl.duoc.louaraya.catalogo.model.Producto;
import cl.duoc.louaraya.catalogo.repository.CampanaRepository;
import cl.duoc.louaraya.catalogo.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Carga el catálogo de demostración solo cuando las tablas están vacías. */
@Configuration
public class DatosIniciales {

    @Bean
    CommandLineRunner cargarCatalogo(ProductoRepository productos, CampanaRepository campanas) {
        return args -> {
            if (productos.count() == 0) {
                productos.save(producto("Tapiz Mural Sol Andino",
                        "Tapiz artesanal tejido a mano, ideal para interiores cálidos.",
                        "Interiores", "Algodón natural", "90 x 70 cm", 65000));
                productos.save(producto("Arco de ceremonia",
                        "Arco decorativo para bodas y eventos especiales.",
                        "Matrimonios", "Algodón y madera", "200 x 220 cm", 120000));
                productos.save(producto("Macetero colgante",
                        "Soporte decorativo para plantas.",
                        "Interiores", "Algodón", "80 x 30 cm", 28000));
                productos.save(producto("Atrapasueños artesanal",
                        "Diseño bohemio para ferias y festivales.",
                        "Festivales", "Algodón y madera", "40 x 60 cm", 22000));
                productos.save(producto("Cortina decorativa",
                        "Cortina tejida por encargo.",
                        "Interiores", "Algodón", "150 x 200 cm", 85000));
            }
            if (campanas.count() == 0) {
                Campana c = new Campana();
                c.setTitulo("Colección de temporada");
                c.setDescripcion("Nuevos diseños en algodón natural para ferias y matrimonios.");
                c.setFecha("Disponible todo el año");
                c.setActiva(true);
                campanas.save(c);
            }
        };
    }

    private Producto producto(String nombre, String descripcion, String categoria,
                              String material, String dimensiones, int precio) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setCategoria(categoria);
        p.setMaterial(material);
        p.setDimensiones(dimensiones);
        p.setPrecio(precio);
        p.setDisponible(true);
        return p;
    }
}
