package ar.edu.um.isa.openaleph.web.rest;

import ar.edu.um.isa.openaleph.repository.ResultadoDeConsultaRepository;
import ar.edu.um.isa.openaleph.service.ResultadoDeConsultaQueryService;
import ar.edu.um.isa.openaleph.service.ResultadoDeConsultaService;
import ar.edu.um.isa.openaleph.service.criteria.ResultadoDeConsultaCriteria;
import ar.edu.um.isa.openaleph.service.dto.ResultadoDeConsultaDTO;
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
 * REST controller for managing {@link ar.edu.um.isa.openaleph.domain.ResultadoDeConsulta}.
 */
@RestController
@RequestMapping("/api/resultado-de-consultas")
public class ResultadoDeConsultaResource {

    private static final Logger LOG = LoggerFactory.getLogger(ResultadoDeConsultaResource.class);

    private static final String ENTITY_NAME = "resultadoDeConsulta";

    @Value("${jhipster.clientApp.name:openAleph}")
    private String applicationName;

    private final ResultadoDeConsultaService resultadoDeConsultaService;

    private final ResultadoDeConsultaRepository resultadoDeConsultaRepository;

    private final ResultadoDeConsultaQueryService resultadoDeConsultaQueryService;

    public ResultadoDeConsultaResource(
        ResultadoDeConsultaService resultadoDeConsultaService,
        ResultadoDeConsultaRepository resultadoDeConsultaRepository,
        ResultadoDeConsultaQueryService resultadoDeConsultaQueryService
    ) {
        this.resultadoDeConsultaService = resultadoDeConsultaService;
        this.resultadoDeConsultaRepository = resultadoDeConsultaRepository;
        this.resultadoDeConsultaQueryService = resultadoDeConsultaQueryService;
    }

    /**
     * {@code POST  /resultado-de-consultas} : Create a new resultadoDeConsulta.
     *
     * @param resultadoDeConsultaDTO the resultadoDeConsultaDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new resultadoDeConsultaDTO, or with status {@code 400 (Bad Request)} if the resultadoDeConsulta has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ResultadoDeConsultaDTO> createResultadoDeConsulta(
        @Valid @RequestBody ResultadoDeConsultaDTO resultadoDeConsultaDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to save ResultadoDeConsulta : {}", resultadoDeConsultaDTO);
        if (resultadoDeConsultaDTO.getId() != null) {
            throw new BadRequestAlertException("A new resultadoDeConsulta cannot already have an ID", ENTITY_NAME, "idexists");
        }
        resultadoDeConsultaDTO = resultadoDeConsultaService.save(resultadoDeConsultaDTO);
        return ResponseEntity.created(new URI("/api/resultado-de-consultas/" + resultadoDeConsultaDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, resultadoDeConsultaDTO.getId().toString()))
            .body(resultadoDeConsultaDTO);
    }

    /**
     * {@code PUT  /resultado-de-consultas/:id} : Updates an existing resultadoDeConsulta.
     *
     * @param id the id of the resultadoDeConsultaDTO to save.
     * @param resultadoDeConsultaDTO the resultadoDeConsultaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated resultadoDeConsultaDTO,
     * or with status {@code 400 (Bad Request)} if the resultadoDeConsultaDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the resultadoDeConsultaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ResultadoDeConsultaDTO> updateResultadoDeConsulta(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ResultadoDeConsultaDTO resultadoDeConsultaDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ResultadoDeConsulta : {}, {}", id, resultadoDeConsultaDTO);
        if (resultadoDeConsultaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, resultadoDeConsultaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!resultadoDeConsultaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        resultadoDeConsultaDTO = resultadoDeConsultaService.update(resultadoDeConsultaDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, resultadoDeConsultaDTO.getId().toString()))
            .body(resultadoDeConsultaDTO);
    }

    /**
     * {@code PATCH  /resultado-de-consultas/:id} : Partial updates given fields of an existing resultadoDeConsulta, field will ignore if it is null
     *
     * @param id the id of the resultadoDeConsultaDTO to save.
     * @param resultadoDeConsultaDTO the resultadoDeConsultaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated resultadoDeConsultaDTO,
     * or with status {@code 400 (Bad Request)} if the resultadoDeConsultaDTO is not valid,
     * or with status {@code 404 (Not Found)} if the resultadoDeConsultaDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the resultadoDeConsultaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ResultadoDeConsultaDTO> partialUpdateResultadoDeConsulta(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ResultadoDeConsultaDTO resultadoDeConsultaDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ResultadoDeConsulta partially : {}, {}", id, resultadoDeConsultaDTO);
        if (resultadoDeConsultaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, resultadoDeConsultaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!resultadoDeConsultaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ResultadoDeConsultaDTO> result = resultadoDeConsultaService.partialUpdate(resultadoDeConsultaDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, resultadoDeConsultaDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /resultado-de-consultas} : get all the Resultado De Consultas.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Resultado De Consultas in body.
     */
    @GetMapping("")
    public ResponseEntity<List<ResultadoDeConsultaDTO>> getAllResultadoDeConsultas(
        ResultadoDeConsultaCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get ResultadoDeConsultas by criteria: {}", criteria);

        Page<ResultadoDeConsultaDTO> page = resultadoDeConsultaQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /resultado-de-consultas/count} : count all the resultadoDeConsultas.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countResultadoDeConsultas(ResultadoDeConsultaCriteria criteria) {
        LOG.debug("REST request to count ResultadoDeConsultas by criteria: {}", criteria);
        return ResponseEntity.ok().body(resultadoDeConsultaQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /resultado-de-consultas/:id} : get the "id" resultadoDeConsulta.
     *
     * @param id the id of the resultadoDeConsultaDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the resultadoDeConsultaDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ResultadoDeConsultaDTO> getResultadoDeConsulta(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ResultadoDeConsulta : {}", id);
        Optional<ResultadoDeConsultaDTO> resultadoDeConsultaDTO = resultadoDeConsultaService.findOne(id);
        return ResponseUtil.wrapOrNotFound(resultadoDeConsultaDTO);
    }

    /**
     * {@code DELETE  /resultado-de-consultas/:id} : delete the "id" resultadoDeConsulta.
     *
     * @param id the id of the resultadoDeConsultaDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResultadoDeConsulta(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ResultadoDeConsulta : {}", id);
        resultadoDeConsultaService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
