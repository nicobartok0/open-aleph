package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.*; // for static metamodels
import ar.edu.um.isa.openaleph.domain.Consulta;
import ar.edu.um.isa.openaleph.repository.ConsultaRepository;
import ar.edu.um.isa.openaleph.service.criteria.ConsultaCriteria;
import ar.edu.um.isa.openaleph.service.dto.ConsultaDTO;
import ar.edu.um.isa.openaleph.service.mapper.ConsultaMapper;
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
 * Service for executing complex queries for {@link Consulta} entities in the database.
 * The main input is a {@link ConsultaCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link ConsultaDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ConsultaQueryService extends QueryService<Consulta> {

    private static final Logger LOG = LoggerFactory.getLogger(ConsultaQueryService.class);

    private final ConsultaRepository consultaRepository;

    private final ConsultaMapper consultaMapper;

    public ConsultaQueryService(ConsultaRepository consultaRepository, ConsultaMapper consultaMapper) {
        this.consultaRepository = consultaRepository;
        this.consultaMapper = consultaMapper;
    }

    /**
     * Return a {@link Page} of {@link ConsultaDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ConsultaDTO> findByCriteria(ConsultaCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Consulta> specification = createSpecification(criteria);
        return consultaRepository.findAll(specification, page).map(consultaMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ConsultaCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Consulta> specification = createSpecification(criteria);
        return consultaRepository.count(specification);
    }

    /**
     * Function to convert {@link ConsultaCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Consulta> createSpecification(ConsultaCriteria criteria) {
        Specification<Consulta> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(Consulta_.usuario, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Consulta_.id),
                    buildStringSpecification(criteria.getTermino(), Consulta_.termino),
                    buildRangeSpecification(criteria.getEjecutadaEn(), Consulta_.ejecutadaEn),
                    buildRangeSpecification(criteria.getDuracionMs(), Consulta_.duracionMs),
                    buildRangeSpecification(criteria.getCantidadTotal(), Consulta_.cantidadTotal),
                    buildRangeSpecification(criteria.getCantidadFusionada(), Consulta_.cantidadFusionada),
                    buildSpecification(criteria.getExito(), Consulta_.exito),
                    buildSpecification(criteria.getUsuarioId(), root -> root.join(Consulta_.usuario, JoinType.LEFT).get(User_.id)),
                    buildSpecification(criteria.getResultadoId(), root ->
                        root.join(Consulta_.resultados, JoinType.LEFT).get(ResultadoDeConsulta_.id)
                    )
                )
            );
        }
        return specification;
    }
}
