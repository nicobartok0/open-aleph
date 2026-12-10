package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.Fuente;
import ar.edu.um.isa.openaleph.repository.FuenteRepository;
import ar.edu.um.isa.openaleph.service.dto.FuenteDTO;
import ar.edu.um.isa.openaleph.service.mapper.FuenteMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ar.edu.um.isa.openaleph.domain.Fuente}.
 */
@Service
@Transactional
public class FuenteService {

    private static final Logger LOG = LoggerFactory.getLogger(FuenteService.class);

    private final FuenteRepository fuenteRepository;

    private final FuenteMapper fuenteMapper;

    public FuenteService(FuenteRepository fuenteRepository, FuenteMapper fuenteMapper) {
        this.fuenteRepository = fuenteRepository;
        this.fuenteMapper = fuenteMapper;
    }

    /**
     * Save a fuente.
     *
     * @param fuenteDTO the entity to save.
     * @return the persisted entity.
     */
    public FuenteDTO save(FuenteDTO fuenteDTO) {
        LOG.debug("Request to save Fuente : {}", fuenteDTO);
        Fuente fuente = fuenteMapper.toEntity(fuenteDTO);
        fuente = fuenteRepository.save(fuente);
        return fuenteMapper.toDto(fuente);
    }

    /**
     * Update a fuente.
     *
     * @param fuenteDTO the entity to save.
     * @return the persisted entity.
     */
    public FuenteDTO update(FuenteDTO fuenteDTO) {
        LOG.debug("Request to update Fuente : {}", fuenteDTO);
        Fuente fuente = fuenteMapper.toEntity(fuenteDTO);
        fuente = fuenteRepository.save(fuente);
        return fuenteMapper.toDto(fuente);
    }

    /**
     * Partially update a fuente.
     *
     * @param fuenteDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<FuenteDTO> partialUpdate(FuenteDTO fuenteDTO) {
        LOG.debug("Request to partially update Fuente : {}", fuenteDTO);

        return fuenteRepository
            .findById(fuenteDTO.getId())
            .map(existingFuente -> {
                fuenteMapper.partialUpdate(existingFuente, fuenteDTO);

                return existingFuente;
            })
            .map(fuenteRepository::save)
            .map(fuenteMapper::toDto);
    }

    /**
     * Get all the fuentes.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<FuenteDTO> findAll() {
        LOG.debug("Request to get all Fuentes");
        return fuenteRepository.findAll().stream().map(fuenteMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one fuente by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<FuenteDTO> findOne(Long id) {
        LOG.debug("Request to get Fuente : {}", id);
        return fuenteRepository.findById(id).map(fuenteMapper::toDto);
    }

    /**
     * Delete the fuente by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Fuente : {}", id);
        fuenteRepository.deleteById(id);
    }
}
