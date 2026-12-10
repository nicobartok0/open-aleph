package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.Prestamo;
import ar.edu.um.isa.openaleph.repository.PrestamoRepository;
import ar.edu.um.isa.openaleph.service.dto.PrestamoDTO;
import ar.edu.um.isa.openaleph.service.mapper.PrestamoMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ar.edu.um.isa.openaleph.domain.Prestamo}.
 */
@Service
@Transactional
public class PrestamoService {

    private static final Logger LOG = LoggerFactory.getLogger(PrestamoService.class);

    private final PrestamoRepository prestamoRepository;

    private final PrestamoMapper prestamoMapper;

    public PrestamoService(PrestamoRepository prestamoRepository, PrestamoMapper prestamoMapper) {
        this.prestamoRepository = prestamoRepository;
        this.prestamoMapper = prestamoMapper;
    }

    /**
     * Save a prestamo.
     *
     * @param prestamoDTO the entity to save.
     * @return the persisted entity.
     */
    public PrestamoDTO save(PrestamoDTO prestamoDTO) {
        LOG.debug("Request to save Prestamo : {}", prestamoDTO);
        Prestamo prestamo = prestamoMapper.toEntity(prestamoDTO);
        prestamo = prestamoRepository.save(prestamo);
        return prestamoMapper.toDto(prestamo);
    }

    /**
     * Update a prestamo.
     *
     * @param prestamoDTO the entity to save.
     * @return the persisted entity.
     */
    public PrestamoDTO update(PrestamoDTO prestamoDTO) {
        LOG.debug("Request to update Prestamo : {}", prestamoDTO);
        Prestamo prestamo = prestamoMapper.toEntity(prestamoDTO);
        prestamo = prestamoRepository.save(prestamo);
        return prestamoMapper.toDto(prestamo);
    }

    /**
     * Partially update a prestamo.
     *
     * @param prestamoDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PrestamoDTO> partialUpdate(PrestamoDTO prestamoDTO) {
        LOG.debug("Request to partially update Prestamo : {}", prestamoDTO);

        return prestamoRepository
            .findById(prestamoDTO.getId())
            .map(existingPrestamo -> {
                prestamoMapper.partialUpdate(existingPrestamo, prestamoDTO);

                return existingPrestamo;
            })
            .map(prestamoRepository::save)
            .map(prestamoMapper::toDto);
    }

    /**
     * Get all the prestamos.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<PrestamoDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Prestamos");
        return prestamoRepository.findAll(pageable).map(prestamoMapper::toDto);
    }

    /**
     * Get all the prestamos with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<PrestamoDTO> findAllWithEagerRelationships(Pageable pageable) {
        return prestamoRepository.findAllWithEagerRelationships(pageable).map(prestamoMapper::toDto);
    }

    /**
     * Get one prestamo by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PrestamoDTO> findOne(Long id) {
        LOG.debug("Request to get Prestamo : {}", id);
        return prestamoRepository.findOneWithEagerRelationships(id).map(prestamoMapper::toDto);
    }

    /**
     * Delete the prestamo by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Prestamo : {}", id);
        prestamoRepository.deleteById(id);
    }
}
