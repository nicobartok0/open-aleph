package ar.edu.um.isa.openaleph.repository;

import ar.edu.um.isa.openaleph.domain.Consulta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Consulta entity.
 */
@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long>, JpaSpecificationExecutor<Consulta> {
    @Query("select consulta from Consulta consulta where consulta.usuario.login = ?#{authentication.name}")
    List<Consulta> findByUsuarioIsCurrentUser();

    default Optional<Consulta> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Consulta> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Consulta> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select consulta from Consulta consulta left join fetch consulta.usuario",
        countQuery = "select count(consulta) from Consulta consulta"
    )
    Page<Consulta> findAllWithToOneRelationships(Pageable pageable);

    @Query("select consulta from Consulta consulta left join fetch consulta.usuario")
    List<Consulta> findAllWithToOneRelationships();

    @Query("select consulta from Consulta consulta left join fetch consulta.usuario where consulta.id =:id")
    Optional<Consulta> findOneWithToOneRelationships(@Param("id") Long id);
}
