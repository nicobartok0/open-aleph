package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.Obra;
import ar.edu.um.isa.openaleph.repository.ObraRepository;
import ar.edu.um.isa.openaleph.service.dto.ObraDTO;
import ar.edu.um.isa.openaleph.service.mapper.ObraMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ar.edu.um.isa.openaleph.domain.Obra}.
 */
@Service
@Transactional
public class ObraService {

    private static final Logger LOG = LoggerFactory.getLogger(ObraService.class);

    private final ObraRepository obraRepository;

    private final ObraMapper obraMapper;

    public ObraService(ObraRepository obraRepository, ObraMapper obraMapper) {
        this.obraRepository = obraRepository;
        this.obraMapper = obraMapper;
    }

    /**
     * Save a obra.
     *
     * @param obraDTO the entity to save.
     * @return the persisted entity.
     */
    public ObraDTO save(ObraDTO obraDTO) {
        LOG.debug("Request to save Obra : {}", obraDTO);
        Obra obra = obraMapper.toEntity(obraDTO);
        obra = obraRepository.save(obra);
        return obraMapper.toDto(obra);
    }

    /**
     * Update a obra.
     *
     * @param obraDTO the entity to save.
     * @return the persisted entity.
     */
    public ObraDTO update(ObraDTO obraDTO) {
        LOG.debug("Request to update Obra : {}", obraDTO);
        Obra obra = obraMapper.toEntity(obraDTO);
        obra = obraRepository.save(obra);
        return obraMapper.toDto(obra);
    }

    /**
     * Partially update a obra.
     *
     * @param obraDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ObraDTO> partialUpdate(ObraDTO obraDTO) {
        LOG.debug("Request to partially update Obra : {}", obraDTO);

        return obraRepository
            .findById(obraDTO.getId())
            .map(existingObra -> {
                obraMapper.partialUpdate(existingObra, obraDTO);

                return existingObra;
            })
            .map(obraRepository::save)
            .map(obraMapper::toDto);
    }

    /**
     * Get all the obras with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<ObraDTO> findAllWithEagerRelationships(Pageable pageable) {
        return obraRepository.findAllWithEagerRelationships(pageable).map(obraMapper::toDto);
    }

    /**
     * Get one obra by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ObraDTO> findOne(Long id) {
        LOG.debug("Request to get Obra : {}", id);
        return obraRepository.findOneWithEagerRelationships(id).map(obraMapper::toDto);
    }

    /**
     * Delete the obra by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Obra : {}", id);
        obraRepository.deleteById(id);
    }
}
