package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.Ejemplar;
import ar.edu.um.isa.openaleph.repository.EjemplarRepository;
import ar.edu.um.isa.openaleph.service.dto.EjemplarDTO;
import ar.edu.um.isa.openaleph.service.mapper.EjemplarMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ar.edu.um.isa.openaleph.domain.Ejemplar}.
 */
@Service
@Transactional
public class EjemplarService {

    private static final Logger LOG = LoggerFactory.getLogger(EjemplarService.class);

    private final EjemplarRepository ejemplarRepository;

    private final EjemplarMapper ejemplarMapper;

    public EjemplarService(EjemplarRepository ejemplarRepository, EjemplarMapper ejemplarMapper) {
        this.ejemplarRepository = ejemplarRepository;
        this.ejemplarMapper = ejemplarMapper;
    }

    /**
     * Save a ejemplar.
     *
     * @param ejemplarDTO the entity to save.
     * @return the persisted entity.
     */
    public EjemplarDTO save(EjemplarDTO ejemplarDTO) {
        LOG.debug("Request to save Ejemplar : {}", ejemplarDTO);
        Ejemplar ejemplar = ejemplarMapper.toEntity(ejemplarDTO);
        ejemplar = ejemplarRepository.save(ejemplar);
        return ejemplarMapper.toDto(ejemplar);
    }

    /**
     * Update a ejemplar.
     *
     * @param ejemplarDTO the entity to save.
     * @return the persisted entity.
     */
    public EjemplarDTO update(EjemplarDTO ejemplarDTO) {
        LOG.debug("Request to update Ejemplar : {}", ejemplarDTO);
        Ejemplar ejemplar = ejemplarMapper.toEntity(ejemplarDTO);
        ejemplar = ejemplarRepository.save(ejemplar);
        return ejemplarMapper.toDto(ejemplar);
    }

    /**
     * Partially update a ejemplar.
     *
     * @param ejemplarDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<EjemplarDTO> partialUpdate(EjemplarDTO ejemplarDTO) {
        LOG.debug("Request to partially update Ejemplar : {}", ejemplarDTO);

        return ejemplarRepository
            .findById(ejemplarDTO.getId())
            .map(existingEjemplar -> {
                ejemplarMapper.partialUpdate(existingEjemplar, ejemplarDTO);

                return existingEjemplar;
            })
            .map(ejemplarRepository::save)
            .map(ejemplarMapper::toDto);
    }

    /**
     * Get one ejemplar by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<EjemplarDTO> findOne(Long id) {
        LOG.debug("Request to get Ejemplar : {}", id);
        return ejemplarRepository.findById(id).map(ejemplarMapper::toDto);
    }

    /**
     * Delete the ejemplar by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Ejemplar : {}", id);
        ejemplarRepository.deleteById(id);
    }
}
