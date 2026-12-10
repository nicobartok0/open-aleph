package ar.edu.um.isa.openaleph.repository;

import ar.edu.um.isa.openaleph.domain.Ejemplar;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Ejemplar entity.
 */
@SuppressWarnings("unused")
@Repository
public interface EjemplarRepository extends JpaRepository<Ejemplar, Long>, JpaSpecificationExecutor<Ejemplar> {}
