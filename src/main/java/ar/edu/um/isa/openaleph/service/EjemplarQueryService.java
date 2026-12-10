package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.*; // for static metamodels
import ar.edu.um.isa.openaleph.domain.Ejemplar;
import ar.edu.um.isa.openaleph.repository.EjemplarRepository;
import ar.edu.um.isa.openaleph.service.criteria.EjemplarCriteria;
import ar.edu.um.isa.openaleph.service.dto.EjemplarDTO;
import ar.edu.um.isa.openaleph.service.mapper.EjemplarMapper;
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
 * Service for executing complex queries for {@link Ejemplar} entities in the database.
 * The main input is a {@link EjemplarCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link EjemplarDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class EjemplarQueryService extends QueryService<Ejemplar> {

    private static final Logger LOG = LoggerFactory.getLogger(EjemplarQueryService.class);

    private final EjemplarRepository ejemplarRepository;

    private final EjemplarMapper ejemplarMapper;

    public EjemplarQueryService(EjemplarRepository ejemplarRepository, EjemplarMapper ejemplarMapper) {
        this.ejemplarRepository = ejemplarRepository;
        this.ejemplarMapper = ejemplarMapper;
    }

    /**
     * Return a {@link Page} of {@link EjemplarDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<EjemplarDTO> findByCriteria(EjemplarCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Ejemplar> specification = createSpecification(criteria);
        return ejemplarRepository.findAll(specification, page).map(ejemplarMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(EjemplarCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Ejemplar> specification = createSpecification(criteria);
        return ejemplarRepository.count(specification);
    }

    /**
     * Function to convert {@link EjemplarCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Ejemplar> createSpecification(EjemplarCriteria criteria) {
        Specification<Ejemplar> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(Ejemplar_.edicion, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Ejemplar_.id),
                    buildStringSpecification(criteria.getCodigoBarras(), Ejemplar_.codigoBarras),
                    buildSpecification(criteria.getEstado(), Ejemplar_.estado),
                    buildStringSpecification(criteria.getUbicacion(), Ejemplar_.ubicacion),
                    buildSpecification(criteria.getEdicionId(), root -> root.join(Ejemplar_.edicion, JoinType.LEFT).get(Edicion_.id)),
                    buildSpecification(criteria.getPrestamoId(), root -> root.join(Ejemplar_.prestamos, JoinType.LEFT).get(Prestamo_.id))
                )
            );
        }
        return specification;
    }
}
