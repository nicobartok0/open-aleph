package ar.edu.um.isa.openaleph.service;

import ar.edu.um.isa.openaleph.domain.Autor;
import ar.edu.um.isa.openaleph.repository.AutorRepository;
import ar.edu.um.isa.openaleph.service.dto.AutorDTO;
import ar.edu.um.isa.openaleph.service.mapper.AutorMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ar.edu.um.isa.openaleph.domain.Autor}.
 */
@Service
@Transactional
public class AutorService {

    private static final Logger LOG = LoggerFactory.getLogger(AutorService.class);

    private final AutorRepository autorRepository;

    private final AutorMapper autorMapper;

    public AutorService(AutorRepository autorRepository, AutorMapper autorMapper) {
        this.autorRepository = autorRepository;
        this.autorMapper = autorMapper;
    }

    /**
     * Save a autor.
     *
     * @param autorDTO the entity to save.
     * @return the persisted entity.
     */
    public AutorDTO save(AutorDTO autorDTO) {
        LOG.debug("Request to save Autor : {}", autorDTO);
        Autor autor = autorMapper.toEntity(autorDTO);
        autor = autorRepository.save(autor);
        return autorMapper.toDto(autor);
    }

    /**
     * Update a autor.
     *
     * @param autorDTO the entity to save.
     * @return the persisted entity.
     */
    public AutorDTO update(AutorDTO autorDTO) {
        LOG.debug("Request to update Autor : {}", autorDTO);
        Autor autor = autorMapper.toEntity(autorDTO);
        autor = autorRepository.save(autor);
        return autorMapper.toDto(autor);
    }

    /**
     * Partially update a autor.
     *
     * @param autorDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AutorDTO> partialUpdate(AutorDTO autorDTO) {
        LOG.debug("Request to partially update Autor : {}", autorDTO);

        return autorRepository
            .findById(autorDTO.getId())
            .map(existingAutor -> {
                autorMapper.partialUpdate(existingAutor, autorDTO);

                return existingAutor;
            })
            .map(autorRepository::save)
            .map(autorMapper::toDto);
    }

    /**
     * Get all the autors.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<AutorDTO> findAll() {
        LOG.debug("Request to get all Autors");
        return autorRepository.findAll().stream().map(autorMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one autor by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AutorDTO> findOne(Long id) {
        LOG.debug("Request to get Autor : {}", id);
        return autorRepository.findById(id).map(autorMapper::toDto);
    }

    /**
     * Delete the autor by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Autor : {}", id);
        autorRepository.deleteById(id);
    }
}
