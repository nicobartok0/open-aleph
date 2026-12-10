package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.*; // for static metamodels
import ar.edu.um.isa.openaleph.domain.Obra;
import ar.edu.um.isa.openaleph.repository.ObraRepository;
import ar.edu.um.isa.openaleph.service.criteria.ObraCriteria;
import ar.edu.um.isa.openaleph.service.dto.ObraDTO;
import ar.edu.um.isa.openaleph.service.mapper.ObraMapper;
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
 * Service for executing complex queries for {@link Obra} entities in the database.
 * The main input is a {@link ObraCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link ObraDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ObraQueryService extends QueryService<Obra> {

    private static final Logger LOG = LoggerFactory.getLogger(ObraQueryService.class);

    private final ObraRepository obraRepository;

    private final ObraMapper obraMapper;

    public ObraQueryService(ObraRepository obraRepository, ObraMapper obraMapper) {
        this.obraRepository = obraRepository;
        this.obraMapper = obraMapper;
    }

    /**
     * Return a {@link Page} of {@link ObraDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ObraDTO> findByCriteria(ObraCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Obra> specification = createSpecification(criteria);
        return obraRepository.fetchBagRelationships(obraRepository.findAll(specification, page)).map(obraMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ObraCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Obra> specification = createSpecification(criteria);
        return obraRepository.count(specification);
    }

    /**
     * Function to convert {@link ObraCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Obra> createSpecification(ObraCriteria criteria) {
        Specification<Obra> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Obra_.id),
                    buildStringSpecification(criteria.getTitulo(), Obra_.titulo),
                    buildStringSpecification(criteria.getTituloNormalizado(), Obra_.tituloNormalizado),
                    buildRangeSpecification(criteria.getAnioOriginal(), Obra_.anioOriginal),
                    buildStringSpecification(criteria.getSinopsis(), Obra_.sinopsis),
                    buildStringSpecification(criteria.getPortadaUrl(), Obra_.portadaUrl),
                    buildSpecification(criteria.getAutorId(), root -> root.join(Obra_.autors, JoinType.LEFT).get(Autor_.id)),
                    buildSpecification(criteria.getEdicionId(), root -> root.join(Obra_.edicions, JoinType.LEFT).get(Edicion_.id)),
                    buildSpecification(criteria.getResultadoId(), root ->
                        root.join(Obra_.resultados, JoinType.LEFT).get(ResultadoDeConsulta_.id)
                    )
                )
            );
        }
        return specification;
    }
}
