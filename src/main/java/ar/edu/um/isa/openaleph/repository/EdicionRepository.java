package ar.edu.um.isa.openaleph.repository;

import ar.edu.um.isa.openaleph.domain.Edicion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Edicion entity.
 */
@Repository
public interface EdicionRepository extends JpaRepository<Edicion, Long>, JpaSpecificationExecutor<Edicion> {
    default Optional<Edicion> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Edicion> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Edicion> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select edicion from Edicion edicion left join fetch edicion.obra left join fetch edicion.fuente",
        countQuery = "select count(edicion) from Edicion edicion"
    )
    Page<Edicion> findAllWithToOneRelationships(Pageable pageable);

    @Query("select edicion from Edicion edicion left join fetch edicion.obra left join fetch edicion.fuente")
    List<Edicion> findAllWithToOneRelationships();

    @Query("select edicion from Edicion edicion left join fetch edicion.obra left join fetch edicion.fuente where edicion.id =:id")
    Optional<Edicion> findOneWithToOneRelationships(@Param("id") Long id);
}
