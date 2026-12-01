package cl.duoc.louaraya.catalogo.repository;

import cl.duoc.louaraya.catalogo.model.Campana;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampanaRepository extends JpaRepository<Campana, Long> {
    java.util.List<Campana> findByActivaTrueOrderByIdDesc();
    java.util.Optional<Campana> findByIdAndActivaTrue(Long id);
}
