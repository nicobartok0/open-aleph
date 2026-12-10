package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.*; // for static metamodels
import ar.edu.um.isa.openaleph.domain.ResultadoDeConsulta;
import ar.edu.um.isa.openaleph.repository.ResultadoDeConsultaRepository;
import ar.edu.um.isa.openaleph.service.criteria.ResultadoDeConsultaCriteria;
import ar.edu.um.isa.openaleph.service.dto.ResultadoDeConsultaDTO;
import ar.edu.um.isa.openaleph.service.mapper.ResultadoDeConsultaMapper;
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
 * Service for executing complex queries for {@link ResultadoDeConsulta} entities in the database.
 * The main input is a {@link ResultadoDeConsultaCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link ResultadoDeConsultaDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ResultadoDeConsultaQueryService extends QueryService<ResultadoDeConsulta> {

    private static final Logger LOG = LoggerFactory.getLogger(ResultadoDeConsultaQueryService.class);

    private final ResultadoDeConsultaRepository resultadoDeConsultaRepository;

    private final ResultadoDeConsultaMapper resultadoDeConsultaMapper;

    public ResultadoDeConsultaQueryService(
        ResultadoDeConsultaRepository resultadoDeConsultaRepository,
        ResultadoDeConsultaMapper resultadoDeConsultaMapper
    ) {
        this.resultadoDeConsultaRepository = resultadoDeConsultaRepository;
        this.resultadoDeConsultaMapper = resultadoDeConsultaMapper;
    }

    /**
     * Return a {@link Page} of {@link ResultadoDeConsultaDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ResultadoDeConsultaDTO> findByCriteria(ResultadoDeConsultaCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<ResultadoDeConsulta> specification = createSpecification(criteria);
        return resultadoDeConsultaRepository.findAll(specification, page).map(resultadoDeConsultaMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ResultadoDeConsultaCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<ResultadoDeConsulta> specification = createSpecification(criteria);
        return resultadoDeConsultaRepository.count(specification);
    }

    /**
     * Function to convert {@link ResultadoDeConsultaCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<ResultadoDeConsulta> createSpecification(ResultadoDeConsultaCriteria criteria) {
        Specification<ResultadoDeConsulta> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(ResultadoDeConsulta_.consulta, JoinType.LEFT);
                root.fetch(ResultadoDeConsulta_.fuente, JoinType.LEFT);
                root.fetch(ResultadoDeConsulta_.obra, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), ResultadoDeConsulta_.id),
                    buildStringSpecification(criteria.getIdRemoto(), ResultadoDeConsulta_.idRemoto),
                    buildStringSpecification(criteria.getTituloCrudo(), ResultadoDeConsulta_.tituloCrudo),
                    buildStringSpecification(criteria.getAutorCrudo(), ResultadoDeConsulta_.autorCrudo),
                    buildRangeSpecification(criteria.getAnioCrudo(), ResultadoDeConsulta_.anioCrudo),
                    buildRangeSpecification(criteria.getPuntaje(), ResultadoDeConsulta_.puntaje),
                    buildSpecification(criteria.getConsultaId(), root ->
                        root.join(ResultadoDeConsulta_.consulta, JoinType.LEFT).get(Consulta_.id)
                    ),
                    buildSpecification(criteria.getFuenteId(), root ->
                        root.join(ResultadoDeConsulta_.fuente, JoinType.LEFT).get(Fuente_.id)
                    ),
                    buildSpecification(criteria.getObraId(), root -> root.join(ResultadoDeConsulta_.obra, JoinType.LEFT).get(Obra_.id))
                )
            );
        }
        return specification;
    }
}
