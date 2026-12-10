package ar.edu.um.isa.openaleph.web.rest;

import ar.edu.um.isa.openaleph.repository.PrestamoRepository;
import ar.edu.um.isa.openaleph.service.PrestamoService;
import ar.edu.um.isa.openaleph.service.dto.PrestamoDTO;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link ar.edu.um.isa.openaleph.domain.Prestamo}.
 */
@RestController
@RequestMapping("/api/prestamos")
public class PrestamoResource {

    private static final Logger LOG = LoggerFactory.getLogger(PrestamoResource.class);

    private static final String ENTITY_NAME = "prestamo";

    @Value("${jhipster.clientApp.name:openAleph}")
    private String applicationName;

    private final PrestamoService prestamoService;

    private final PrestamoRepository prestamoRepository;

    public PrestamoResource(PrestamoService prestamoService, PrestamoRepository prestamoRepository) {
        this.prestamoService = prestamoService;
        this.prestamoRepository = prestamoRepository;
    }

    /**
     * {@code POST  /prestamos} : Create a new prestamo.
     *
     * @param prestamoDTO the prestamoDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new prestamoDTO, or with status {@code 400 (Bad Request)} if the prestamo has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<PrestamoDTO> createPrestamo(@Valid @RequestBody PrestamoDTO prestamoDTO) throws URISyntaxException {
        LOG.debug("REST request to save Prestamo : {}", prestamoDTO);
        if (prestamoDTO.getId() != null) {
            throw new BadRequestAlertException("A new prestamo cannot already have an ID", ENTITY_NAME, "idexists");
        }
        prestamoDTO = prestamoService.save(prestamoDTO);
        return ResponseEntity.created(new URI("/api/prestamos/" + prestamoDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, prestamoDTO.getId().toString()))
            .body(prestamoDTO);
    }

    /**
     * {@code PUT  /prestamos/:id} : Updates an existing prestamo.
     *
     * @param id the id of the prestamoDTO to save.
     * @param prestamoDTO the prestamoDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated prestamoDTO,
     * or with status {@code 400 (Bad Request)} if the prestamoDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the prestamoDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PrestamoDTO> updatePrestamo(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PrestamoDTO prestamoDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Prestamo : {}, {}", id, prestamoDTO);
        if (prestamoDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, prestamoDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!prestamoRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        prestamoDTO = prestamoService.update(prestamoDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, prestamoDTO.getId().toString()))
            .body(prestamoDTO);
    }

    /**
     * {@code PATCH  /prestamos/:id} : Partial updates given fields of an existing prestamo, field will ignore if it is null
     *
     * @param id the id of the prestamoDTO to save.
     * @param prestamoDTO the prestamoDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated prestamoDTO,
     * or with status {@code 400 (Bad Request)} if the prestamoDTO is not valid,
     * or with status {@code 404 (Not Found)} if the prestamoDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the prestamoDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PrestamoDTO> partialUpdatePrestamo(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody PrestamoDTO prestamoDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Prestamo partially : {}, {}", id, prestamoDTO);
        if (prestamoDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, prestamoDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!prestamoRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PrestamoDTO> result = prestamoService.partialUpdate(prestamoDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, prestamoDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /prestamos} : get all the Prestamos.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Prestamos in body.
     */
    @GetMapping("")
    public ResponseEntity<List<PrestamoDTO>> getAllPrestamos(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of Prestamos");
        Page<PrestamoDTO> page;
        if (eagerload) {
            page = prestamoService.findAllWithEagerRelationships(pageable);
        } else {
            page = prestamoService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /prestamos/:id} : get the "id" prestamo.
     *
     * @param id the id of the prestamoDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the prestamoDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PrestamoDTO> getPrestamo(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Prestamo : {}", id);
        Optional<PrestamoDTO> prestamoDTO = prestamoService.findOne(id);
        return ResponseUtil.wrapOrNotFound(prestamoDTO);
    }

    /**
     * {@code DELETE  /prestamos/:id} : delete the "id" prestamo.
     *
     * @param id the id of the prestamoDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePrestamo(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Prestamo : {}", id);
        prestamoService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
