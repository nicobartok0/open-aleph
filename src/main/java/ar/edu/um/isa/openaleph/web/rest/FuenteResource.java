package ar.edu.um.isa.openaleph.web.rest;

import ar.edu.um.isa.openaleph.repository.FuenteRepository;
import ar.edu.um.isa.openaleph.service.FuenteService;
import ar.edu.um.isa.openaleph.service.dto.FuenteDTO;
import ar.edu.um.isa.openaleph.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link ar.edu.um.isa.openaleph.domain.Fuente}.
 */
@RestController
@RequestMapping("/api/fuentes")
public class FuenteResource {

    private static final Logger LOG = LoggerFactory.getLogger(FuenteResource.class);

    private static final String ENTITY_NAME = "fuente";

    @Value("${jhipster.clientApp.name:openAleph}")
    private String applicationName;

    private final FuenteService fuenteService;

    private final FuenteRepository fuenteRepository;

    public FuenteResource(FuenteService fuenteService, FuenteRepository fuenteRepository) {
        this.fuenteService = fuenteService;
        this.fuenteRepository = fuenteRepository;
    }

    /**
     * {@code POST  /fuentes} : Create a new fuente.
     *
     * @param fuenteDTO the fuenteDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new fuenteDTO, or with status {@code 400 (Bad Request)} if the fuente has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<FuenteDTO> createFuente(@Valid @RequestBody FuenteDTO fuenteDTO) throws URISyntaxException {
        LOG.debug("REST request to save Fuente : {}", fuenteDTO);
        if (fuenteDTO.getId() != null) {
            throw new BadRequestAlertException("A new fuente cannot already have an ID", ENTITY_NAME, "idexists");
        }
        fuenteDTO = fuenteService.save(fuenteDTO);
        return ResponseEntity.created(new URI("/api/fuentes/" + fuenteDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, fuenteDTO.getId().toString()))
            .body(fuenteDTO);
    }

    /**
     * {@code PUT  /fuentes/:id} : Updates an existing fuente.
     *
     * @param id the id of the fuenteDTO to save.
     * @param fuenteDTO the fuenteDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated fuenteDTO,
     * or with status {@code 400 (Bad Request)} if the fuenteDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the fuenteDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<FuenteDTO> updateFuente(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody FuenteDTO fuenteDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Fuente : {}, {}", id, fuenteDTO);
        if (fuenteDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, fuenteDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!fuenteRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        fuenteDTO = fuenteService.update(fuenteDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, fuenteDTO.getId().toString()))
            .body(fuenteDTO);
    }

    /**
     * {@code PATCH  /fuentes/:id} : Partial updates given fields of an existing fuente, field will ignore if it is null
     *
     * @param id the id of the fuenteDTO to save.
     * @param fuenteDTO the fuenteDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated fuenteDTO,
     * or with status {@code 400 (Bad Request)} if the fuenteDTO is not valid,
     * or with status {@code 404 (Not Found)} if the fuenteDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the fuenteDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<FuenteDTO> partialUpdateFuente(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody FuenteDTO fuenteDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Fuente partially : {}, {}", id, fuenteDTO);
        if (fuenteDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, fuenteDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!fuenteRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<FuenteDTO> result = fuenteService.partialUpdate(fuenteDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, fuenteDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /fuentes} : get all the Fuentes.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Fuentes in body.
     */
    @GetMapping("")
    public List<FuenteDTO> getAllFuentes() {
        LOG.debug("REST request to get all Fuentes");
        return fuenteService.findAll();
    }

    /**
     * {@code GET  /fuentes/:id} : get the "id" fuente.
     *
     * @param id the id of the fuenteDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the fuenteDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<FuenteDTO> getFuente(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Fuente : {}", id);
        Optional<FuenteDTO> fuenteDTO = fuenteService.findOne(id);
        return ResponseUtil.wrapOrNotFound(fuenteDTO);
    }

    /**
     * {@code DELETE  /fuentes/:id} : delete the "id" fuente.
     *
     * @param id the id of the fuenteDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFuente(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Fuente : {}", id);
        fuenteService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
