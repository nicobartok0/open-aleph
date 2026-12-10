package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.*; // for static metamodels
import ar.edu.um.isa.openaleph.domain.Edicion;
import ar.edu.um.isa.openaleph.repository.EdicionRepository;
import ar.edu.um.isa.openaleph.service.criteria.EdicionCriteria;
import ar.edu.um.isa.openaleph.service.dto.EdicionDTO;
import ar.edu.um.isa.openaleph.service.mapper.EdicionMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Edicion} entities in the database.
 * The main input is a {@link EdicionCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link EdicionDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class EdicionQueryService extends QueryService<Edicion> {

    private static final Logger LOG = LoggerFactory.getLogger(EdicionQueryService.class);

    private final EdicionRepository edicionRepository;

    private final EdicionMapper edicionMapper;

    public EdicionQueryService(EdicionRepository edicionRepository, EdicionMapper edicionMapper) {
        this.edicionRepository = edicionRepository;
        this.edicionMapper = edicionMapper;
    }

    /**
     * Return a {@link Page} of {@link EdicionDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<EdicionDTO> findByCriteria(EdicionCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Edicion> specification = createSpecification(criteria);
        return edicionRepository.findAll(specification, page).map(edicionMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(EdicionCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Edicion> specification = createSpecification(criteria);
        return edicionRepository.count(specification);
    }

    /**
     * Function to convert {@link EdicionCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Edicion> createSpecification(EdicionCriteria criteria) {
        Specification<Edicion> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(Edicion_.obra, JoinType.LEFT);
                root.fetch(Edicion_.fuente, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Edicion_.id),
                    buildStringSpecification(criteria.getIsbn(), Edicion_.isbn),
                    buildStringSpecification(criteria.getEditorial(), Edicion_.editorial),
                    buildRangeSpecification(criteria.getAnioEdicion(), Edicion_.anioEdicion),
                    buildRangeSpecification(criteria.getPaginas(), Edicion_.paginas),
                    buildSpecification(criteria.getIdioma(), Edicion_.idioma),
                    buildStringSpecification(criteria.getIdRemoto(), Edicion_.idRemoto),
                    buildStringSpecification(criteria.getEnlaceLectura(), Edicion_.enlaceLectura),
                    buildSpecification(criteria.getFormatoLectura(), Edicion_.formatoLectura),
                    buildSpecification(criteria.getObraId(), root -> root.join(Edicion_.obra, JoinType.LEFT).get(Obra_.id)),
                    buildSpecification(criteria.getFuenteId(), root -> root.join(Edicion_.fuente, JoinType.LEFT).get(Fuente_.id)),
                    buildSpecification(criteria.getEjemplarId(), root -> root.join(Edicion_.ejemplars, JoinType.LEFT).get(Ejemplar_.id))
                )
            );
        }
        return specification;
    }
}
