package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.ResultadoDeConsulta;
import ar.edu.um.isa.openaleph.repository.ResultadoDeConsultaRepository;
import ar.edu.um.isa.openaleph.service.dto.ResultadoDeConsultaDTO;
import ar.edu.um.isa.openaleph.service.mapper.ResultadoDeConsultaMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ar.edu.um.isa.openaleph.domain.ResultadoDeConsulta}.
 */
@Service
@Transactional
public class ResultadoDeConsultaService {

    private static final Logger LOG = LoggerFactory.getLogger(ResultadoDeConsultaService.class);

    private final ResultadoDeConsultaRepository resultadoDeConsultaRepository;

    private final ResultadoDeConsultaMapper resultadoDeConsultaMapper;

    public ResultadoDeConsultaService(
        ResultadoDeConsultaRepository resultadoDeConsultaRepository,
        ResultadoDeConsultaMapper resultadoDeConsultaMapper
    ) {
        this.resultadoDeConsultaRepository = resultadoDeConsultaRepository;
        this.resultadoDeConsultaMapper = resultadoDeConsultaMapper;
    }

    /**
     * Save a resultadoDeConsulta.
     *
     * @param resultadoDeConsultaDTO the entity to save.
     * @return the persisted entity.
     */
    public ResultadoDeConsultaDTO save(ResultadoDeConsultaDTO resultadoDeConsultaDTO) {
        LOG.debug("Request to save ResultadoDeConsulta : {}", resultadoDeConsultaDTO);
        ResultadoDeConsulta resultadoDeConsulta = resultadoDeConsultaMapper.toEntity(resultadoDeConsultaDTO);
        resultadoDeConsulta = resultadoDeConsultaRepository.save(resultadoDeConsulta);
        return resultadoDeConsultaMapper.toDto(resultadoDeConsulta);
    }

    /**
     * Update a resultadoDeConsulta.
     *
     * @param resultadoDeConsultaDTO the entity to save.
     * @return the persisted entity.
     */
    public ResultadoDeConsultaDTO update(ResultadoDeConsultaDTO resultadoDeConsultaDTO) {
        LOG.debug("Request to update ResultadoDeConsulta : {}", resultadoDeConsultaDTO);
        ResultadoDeConsulta resultadoDeConsulta = resultadoDeConsultaMapper.toEntity(resultadoDeConsultaDTO);
        resultadoDeConsulta = resultadoDeConsultaRepository.save(resultadoDeConsulta);
        return resultadoDeConsultaMapper.toDto(resultadoDeConsulta);
    }

    /**
     * Partially update a resultadoDeConsulta.
     *
     * @param resultadoDeConsultaDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ResultadoDeConsultaDTO> partialUpdate(ResultadoDeConsultaDTO resultadoDeConsultaDTO) {
        LOG.debug("Request to partially update ResultadoDeConsulta : {}", resultadoDeConsultaDTO);

        return resultadoDeConsultaRepository
            .findById(resultadoDeConsultaDTO.getId())
            .map(existingResultadoDeConsulta -> {
                resultadoDeConsultaMapper.partialUpdate(existingResultadoDeConsulta, resultadoDeConsultaDTO);

                return existingResultadoDeConsulta;
            })
            .map(resultadoDeConsultaRepository::save)
            .map(resultadoDeConsultaMapper::toDto);
    }

    /**
     * Get all the resultadoDeConsultas with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<ResultadoDeConsultaDTO> findAllWithEagerRelationships(Pageable pageable) {
        return resultadoDeConsultaRepository.findAllWithEagerRelationships(pageable).map(resultadoDeConsultaMapper::toDto);
    }

    /**
     * Get one resultadoDeConsulta by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ResultadoDeConsultaDTO> findOne(Long id) {
        LOG.debug("Request to get ResultadoDeConsulta : {}", id);
        return resultadoDeConsultaRepository.findOneWithEagerRelationships(id).map(resultadoDeConsultaMapper::toDto);
    }

    /**
     * Delete the resultadoDeConsulta by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ResultadoDeConsulta : {}", id);
        resultadoDeConsultaRepository.deleteById(id);
    }
}
