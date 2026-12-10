package ar.edu.um.isa.openaleph.repository;

import ar.edu.um.isa.openaleph.domain.Prestamo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Prestamo entity.
 */
@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {
    @Query("select prestamo from Prestamo prestamo where prestamo.usuario.login = ?#{authentication.name}")
    List<Prestamo> findByUsuarioIsCurrentUser();

    default Optional<Prestamo> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Prestamo> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Prestamo> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select prestamo from Prestamo prestamo left join fetch prestamo.ejemplar left join fetch prestamo.usuario",
        countQuery = "select count(prestamo) from Prestamo prestamo"
    )
    Page<Prestamo> findAllWithToOneRelationships(Pageable pageable);

    @Query("select prestamo from Prestamo prestamo left join fetch prestamo.ejemplar left join fetch prestamo.usuario")
    List<Prestamo> findAllWithToOneRelationships();

    @Query(
        "select prestamo from Prestamo prestamo left join fetch prestamo.ejemplar left join fetch prestamo.usuario where prestamo.id =:id"
    )
    Optional<Prestamo> findOneWithToOneRelationships(@Param("id") Long id);
}
