package cl.duoc.louaraya.catalogo.repository;

import cl.duoc.louaraya.catalogo.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
