package ar.edu.um.isa.openaleph.repository;

import ar.edu.um.isa.openaleph.domain.Fuente;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Fuente entity.
 */
@SuppressWarnings("unused")
@Repository
public interface FuenteRepository extends JpaRepository<Fuente, Long> {}
