package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.Edicion;
import ar.edu.um.isa.openaleph.repository.EdicionRepository;
import ar.edu.um.isa.openaleph.service.dto.EdicionDTO;
import ar.edu.um.isa.openaleph.service.mapper.EdicionMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ar.edu.um.isa.openaleph.domain.Edicion}.
 */
@Service
@Transactional
public class EdicionService {

    private static final Logger LOG = LoggerFactory.getLogger(EdicionService.class);

    private final EdicionRepository edicionRepository;

    private final EdicionMapper edicionMapper;

    public EdicionService(EdicionRepository edicionRepository, EdicionMapper edicionMapper) {
        this.edicionRepository = edicionRepository;
        this.edicionMapper = edicionMapper;
    }

    /**
     * Save a edicion.
     *
     * @param edicionDTO the entity to save.
     * @return the persisted entity.
     */
    public EdicionDTO save(EdicionDTO edicionDTO) {
        LOG.debug("Request to save Edicion : {}", edicionDTO);
        Edicion edicion = edicionMapper.toEntity(edicionDTO);
        edicion = edicionRepository.save(edicion);
        return edicionMapper.toDto(edicion);
    }

    /**
     * Update a edicion.
     *
     * @param edicionDTO the entity to save.
     * @return the persisted entity.
     */
    public EdicionDTO update(EdicionDTO edicionDTO) {
        LOG.debug("Request to update Edicion : {}", edicionDTO);
        Edicion edicion = edicionMapper.toEntity(edicionDTO);
        edicion = edicionRepository.save(edicion);
        return edicionMapper.toDto(edicion);
    }

    /**
     * Partially update a edicion.
     *
     * @param edicionDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<EdicionDTO> partialUpdate(EdicionDTO edicionDTO) {
        LOG.debug("Request to partially update Edicion : {}", edicionDTO);

        return edicionRepository
            .findById(edicionDTO.getId())
            .map(existingEdicion -> {
                edicionMapper.partialUpdate(existingEdicion, edicionDTO);

                return existingEdicion;
            })
            .map(edicionRepository::save)
            .map(edicionMapper::toDto);
    }

    /**
     * Get all the edicions with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<EdicionDTO> findAllWithEagerRelationships(Pageable pageable) {
        return edicionRepository.findAllWithEagerRelationships(pageable).map(edicionMapper::toDto);
    }

    /**
     * Get one edicion by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<EdicionDTO> findOne(Long id) {
        LOG.debug("Request to get Edicion : {}", id);
        return edicionRepository.findOneWithEagerRelationships(id).map(edicionMapper::toDto);
    }

    /**
     * Delete the edicion by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Edicion : {}", id);
        edicionRepository.deleteById(id);
    }
}
