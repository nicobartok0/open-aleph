package ar.edu.um.isa.openaleph.web.rest;

import ar.edu.um.isa.openaleph.repository.EdicionRepository;
import ar.edu.um.isa.openaleph.service.EdicionQueryService;
import ar.edu.um.isa.openaleph.service.EdicionService;
import ar.edu.um.isa.openaleph.service.criteria.EdicionCriteria;
import ar.edu.um.isa.openaleph.service.dto.EdicionDTO;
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
 * REST controller for managing {@link ar.edu.um.isa.openaleph.domain.Edicion}.
 */
@RestController
@RequestMapping("/api/edicions")
public class EdicionResource {

    private static final Logger LOG = LoggerFactory.getLogger(EdicionResource.class);

    private static final String ENTITY_NAME = "edicion";

    @Value("${jhipster.clientApp.name:openAleph}")
    private String applicationName;

    private final EdicionService edicionService;

    private final EdicionRepository edicionRepository;

    private final EdicionQueryService edicionQueryService;

    public EdicionResource(EdicionService edicionService, EdicionRepository edicionRepository, EdicionQueryService edicionQueryService) {
        this.edicionService = edicionService;
        this.edicionRepository = edicionRepository;
        this.edicionQueryService = edicionQueryService;
    }

    /**
     * {@code POST  /edicions} : Create a new edicion.
     *
     * @param edicionDTO the edicionDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new edicionDTO, or with status {@code 400 (Bad Request)} if the edicion has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<EdicionDTO> createEdicion(@Valid @RequestBody EdicionDTO edicionDTO) throws URISyntaxException {
        LOG.debug("REST request to save Edicion : {}", edicionDTO);
        if (edicionDTO.getId() != null) {
            throw new BadRequestAlertException("A new edicion cannot already have an ID", ENTITY_NAME, "idexists");
        }
        edicionDTO = edicionService.save(edicionDTO);
        return ResponseEntity.created(new URI("/api/edicions/" + edicionDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, edicionDTO.getId().toString()))
            .body(edicionDTO);
    }

    /**
     * {@code PUT  /edicions/:id} : Updates an existing edicion.
     *
     * @param id the id of the edicionDTO to save.
     * @param edicionDTO the edicionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated edicionDTO,
     * or with status {@code 400 (Bad Request)} if the edicionDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the edicionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<EdicionDTO> updateEdicion(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody EdicionDTO edicionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Edicion : {}, {}", id, edicionDTO);
        if (edicionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, edicionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!edicionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        edicionDTO = edicionService.update(edicionDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, edicionDTO.getId().toString()))
            .body(edicionDTO);
    }

    /**
     * {@code PATCH  /edicions/:id} : Partial updates given fields of an existing edicion, field will ignore if it is null
     *
     * @param id the id of the edicionDTO to save.
     * @param edicionDTO the edicionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated edicionDTO,
     * or with status {@code 400 (Bad Request)} if the edicionDTO is not valid,
     * or with status {@code 404 (Not Found)} if the edicionDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the edicionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<EdicionDTO> partialUpdateEdicion(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody EdicionDTO edicionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Edicion partially : {}, {}", id, edicionDTO);
        if (edicionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, edicionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!edicionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<EdicionDTO> result = edicionService.partialUpdate(edicionDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, edicionDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /edicions} : get all the Edicions.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Edicions in body.
     */
    @GetMapping("")
    public ResponseEntity<List<EdicionDTO>> getAllEdicions(
        EdicionCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Edicions by criteria: {}", criteria);

        Page<EdicionDTO> page = edicionQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /edicions/count} : count all the edicions.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countEdicions(EdicionCriteria criteria) {
        LOG.debug("REST request to count Edicions by criteria: {}", criteria);
        return ResponseEntity.ok().body(edicionQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /edicions/:id} : get the "id" edicion.
     *
     * @param id the id of the edicionDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the edicionDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<EdicionDTO> getEdicion(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Edicion : {}", id);
        Optional<EdicionDTO> edicionDTO = edicionService.findOne(id);
        return ResponseUtil.wrapOrNotFound(edicionDTO);
    }

    /**
     * {@code DELETE  /edicions/:id} : delete the "id" edicion.
     *
     * @param id the id of the edicionDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEdicion(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Edicion : {}", id);
        edicionService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
