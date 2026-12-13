package ar.edu.um.isa.openaleph.repository.catalogo;

import ar.edu.um.isa.openaleph.domain.Obra;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Lectura del catalogo propio para la busqueda.
 *
 * El repositorio que genera JHipster (ObraRepository) trae las obras, pero los
 * autores de cada una son una coleccion perezosa: si se leen fuera de la sesion
 * de Hibernate, salta un LazyInitializationException y la fuente propia deja de
 * responder. Con el join fetch los autores vienen en la misma consulta.
 */
public interface CatalogoPropioRepository extends JpaRepository<Obra, Long> {
    /** Las obras del catalogo propio con sus autores ya cargados. */
    @Query("select distinct o from Obra o left join fetch o.autors")
    List<Obra> findAllConAutores();
}
