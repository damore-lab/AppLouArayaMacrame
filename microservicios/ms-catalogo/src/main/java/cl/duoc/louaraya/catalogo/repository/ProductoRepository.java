package cl.duoc.louaraya.catalogo.repository;

import cl.duoc.louaraya.catalogo.model.Producto;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> buscarParaModificar(Long id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> buscarParaLeerImagen(Long id);
}
