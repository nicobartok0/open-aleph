package ar.edu.um.isa.openaleph.repository;

import ar.edu.um.isa.openaleph.domain.ResultadoDeConsulta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ResultadoDeConsulta entity.
 */
@Repository
public interface ResultadoDeConsultaRepository
    extends JpaRepository<ResultadoDeConsulta, Long>, JpaSpecificationExecutor<ResultadoDeConsulta>
{
    default Optional<ResultadoDeConsulta> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ResultadoDeConsulta> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ResultadoDeConsulta> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select resultadoDeConsulta from ResultadoDeConsulta resultadoDeConsulta left join fetch resultadoDeConsulta.consulta left join fetch resultadoDeConsulta.fuente left join fetch resultadoDeConsulta.obra",
        countQuery = "select count(resultadoDeConsulta) from ResultadoDeConsulta resultadoDeConsulta"
    )
    Page<ResultadoDeConsulta> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select resultadoDeConsulta from ResultadoDeConsulta resultadoDeConsulta left join fetch resultadoDeConsulta.consulta left join fetch resultadoDeConsulta.fuente left join fetch resultadoDeConsulta.obra"
    )
    List<ResultadoDeConsulta> findAllWithToOneRelationships();

    @Query(
        "select resultadoDeConsulta from ResultadoDeConsulta resultadoDeConsulta left join fetch resultadoDeConsulta.consulta left join fetch resultadoDeConsulta.fuente left join fetch resultadoDeConsulta.obra where resultadoDeConsulta.id =:id"
    )
    Optional<ResultadoDeConsulta> findOneWithToOneRelationships(@Param("id") Long id);
}
