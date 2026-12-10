package ar.edu.um.isa.openaleph.web.rest;

import static ar.edu.um.isa.openaleph.domain.EjemplarAsserts.*;
import static ar.edu.um.isa.openaleph.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ar.edu.um.isa.openaleph.IntegrationTest;
import ar.edu.um.isa.openaleph.domain.Edicion;
import ar.edu.um.isa.openaleph.domain.Ejemplar;
import ar.edu.um.isa.openaleph.domain.enumeration.EstadoEjemplar;
import ar.edu.um.isa.openaleph.repository.EjemplarRepository;
import ar.edu.um.isa.openaleph.service.dto.EjemplarDTO;
import ar.edu.um.isa.openaleph.service.mapper.EjemplarMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link EjemplarResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class EjemplarResourceIT {

    private static final String DEFAULT_CODIGO_BARRAS = "AAAAAAAAAA";
    private static final String UPDATED_CODIGO_BARRAS = "BBBBBBBBBB";

    private static final EstadoEjemplar DEFAULT_ESTADO = EstadoEjemplar.DISPONIBLE;
    private static final EstadoEjemplar UPDATED_ESTADO = EstadoEjemplar.PRESTADO;

    private static final String DEFAULT_UBICACION = "AAAAAAAAAA";
    private static final String UPDATED_UBICACION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/ejemplars";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EjemplarRepository ejemplarRepository;

    @Autowired
    private EjemplarMapper ejemplarMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restEjemplarMockMvc;

    private Ejemplar ejemplar;

    private Ejemplar insertedEjemplar;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Ejemplar createEntity(EntityManager em) {
        Ejemplar ejemplar = new Ejemplar().codigoBarras(DEFAULT_CODIGO_BARRAS).estado(DEFAULT_ESTADO).ubicacion(DEFAULT_UBICACION);
        // Add required entity
        Edicion edicion;
        if (TestUtil.findAll(em, Edicion.class).isEmpty()) {
            edicion = EdicionResourceIT.createEntity(em);
            em.persist(edicion);
            em.flush();
        } else {
            edicion = TestUtil.findAll(em, Edicion.class).get(0);
        }
        ejemplar.setEdicion(edicion);
        return ejemplar;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Ejemplar createUpdatedEntity(EntityManager em) {
        Ejemplar updatedEjemplar = new Ejemplar().codigoBarras(UPDATED_CODIGO_BARRAS).estado(UPDATED_ESTADO).ubicacion(UPDATED_UBICACION);
        // Add required entity
        Edicion edicion;
        if (TestUtil.findAll(em, Edicion.class).isEmpty()) {
            edicion = EdicionResourceIT.createUpdatedEntity(em);
            em.persist(edicion);
            em.flush();
        } else {
            edicion = TestUtil.findAll(em, Edicion.class).get(0);
        }
        updatedEjemplar.setEdicion(edicion);
        return updatedEjemplar;
    }

    @BeforeEach
    void initTest() {
        ejemplar = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedEjemplar != null) {
            ejemplarRepository.delete(insertedEjemplar);
            insertedEjemplar = null;
        }
    }

    @Test
    @Transactional
    void createEjemplar() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Ejemplar
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(ejemplar);
        var returnedEjemplarDTO = om.readValue(
            restEjemplarMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ejemplarDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            EjemplarDTO.class
        );

        // Validate the Ejemplar in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedEjemplar = ejemplarMapper.toEntity(returnedEjemplarDTO);
        assertEjemplarUpdatableFieldsEquals(returnedEjemplar, getPersistedEjemplar(returnedEjemplar));

        insertedEjemplar = returnedEjemplar;
    }

    @Test
    @Transactional
    void createEjemplarWithExistingId() throws Exception {
        // Create the Ejemplar with an existing ID
        ejemplar.setId(1L);
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(ejemplar);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restEjemplarMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ejemplarDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Ejemplar in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodigoBarrasIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        ejemplar.setCodigoBarras(null);

        // Create the Ejemplar, which fails.
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(ejemplar);

        restEjemplarMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ejemplarDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEstadoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        ejemplar.setEstado(null);

        // Create the Ejemplar, which fails.
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(ejemplar);

        restEjemplarMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ejemplarDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkUbicacionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        ejemplar.setUbicacion(null);

        // Create the Ejemplar, which fails.
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(ejemplar);

        restEjemplarMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ejemplarDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllEjemplars() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList
        restEjemplarMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ejemplar.getId().intValue())))
            .andExpect(jsonPath("$.[*].codigoBarras").value(hasItem(DEFAULT_CODIGO_BARRAS)))
            .andExpect(jsonPath("$.[*].estado").value(hasItem(DEFAULT_ESTADO.toString())))
            .andExpect(jsonPath("$.[*].ubicacion").value(hasItem(DEFAULT_UBICACION)));
    }

    @Test
    @Transactional
    void getEjemplar() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get the ejemplar
        restEjemplarMockMvc
            .perform(get(ENTITY_API_URL_ID, ejemplar.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(ejemplar.getId().intValue()))
            .andExpect(jsonPath("$.codigoBarras").value(DEFAULT_CODIGO_BARRAS))
            .andExpect(jsonPath("$.estado").value(DEFAULT_ESTADO.toString()))
            .andExpect(jsonPath("$.ubicacion").value(DEFAULT_UBICACION));
    }

    @Test
    @Transactional
    void getEjemplarsByIdFiltering() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        Long id = ejemplar.getId();

        defaultEjemplarFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultEjemplarFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultEjemplarFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllEjemplarsByCodigoBarrasIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where codigoBarras equals to
        defaultEjemplarFiltering("codigoBarras.equals=" + DEFAULT_CODIGO_BARRAS, "codigoBarras.equals=" + UPDATED_CODIGO_BARRAS);
    }

    @Test
    @Transactional
    void getAllEjemplarsByCodigoBarrasIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where codigoBarras in
        defaultEjemplarFiltering(
            "codigoBarras.in=" + DEFAULT_CODIGO_BARRAS + "," + UPDATED_CODIGO_BARRAS,
            "codigoBarras.in=" + UPDATED_CODIGO_BARRAS
        );
    }

    @Test
    @Transactional
    void getAllEjemplarsByCodigoBarrasIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where codigoBarras is not null
        defaultEjemplarFiltering("codigoBarras.specified=true", "codigoBarras.specified=false");
    }

    @Test
    @Transactional
    void getAllEjemplarsByCodigoBarrasContainsSomething() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where codigoBarras contains
        defaultEjemplarFiltering("codigoBarras.contains=" + DEFAULT_CODIGO_BARRAS, "codigoBarras.contains=" + UPDATED_CODIGO_BARRAS);
    }

    @Test
    @Transactional
    void getAllEjemplarsByCodigoBarrasNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where codigoBarras does not contain
        defaultEjemplarFiltering(
            "codigoBarras.doesNotContain=" + UPDATED_CODIGO_BARRAS,
            "codigoBarras.doesNotContain=" + DEFAULT_CODIGO_BARRAS
        );
    }

    @Test
    @Transactional
    void getAllEjemplarsByEstadoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where estado equals to
        defaultEjemplarFiltering("estado.equals=" + DEFAULT_ESTADO, "estado.equals=" + UPDATED_ESTADO);
    }

    @Test
    @Transactional
    void getAllEjemplarsByEstadoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where estado in
        defaultEjemplarFiltering("estado.in=" + DEFAULT_ESTADO + "," + UPDATED_ESTADO, "estado.in=" + UPDATED_ESTADO);
    }

    @Test
    @Transactional
    void getAllEjemplarsByEstadoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where estado is not null
        defaultEjemplarFiltering("estado.specified=true", "estado.specified=false");
    }

    @Test
    @Transactional
    void getAllEjemplarsByUbicacionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where ubicacion equals to
        defaultEjemplarFiltering("ubicacion.equals=" + DEFAULT_UBICACION, "ubicacion.equals=" + UPDATED_UBICACION);
    }

    @Test
    @Transactional
    void getAllEjemplarsByUbicacionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where ubicacion in
        defaultEjemplarFiltering("ubicacion.in=" + DEFAULT_UBICACION + "," + UPDATED_UBICACION, "ubicacion.in=" + UPDATED_UBICACION);
    }

    @Test
    @Transactional
    void getAllEjemplarsByUbicacionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where ubicacion is not null
        defaultEjemplarFiltering("ubicacion.specified=true", "ubicacion.specified=false");
    }

    @Test
    @Transactional
    void getAllEjemplarsByUbicacionContainsSomething() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where ubicacion contains
        defaultEjemplarFiltering("ubicacion.contains=" + DEFAULT_UBICACION, "ubicacion.contains=" + UPDATED_UBICACION);
    }

    @Test
    @Transactional
    void getAllEjemplarsByUbicacionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        // Get all the ejemplarList where ubicacion does not contain
        defaultEjemplarFiltering("ubicacion.doesNotContain=" + UPDATED_UBICACION, "ubicacion.doesNotContain=" + DEFAULT_UBICACION);
    }

    @Test
    @Transactional
    void getAllEjemplarsByEdicionIsEqualToSomething() throws Exception {
        Edicion edicion;
        if (TestUtil.findAll(em, Edicion.class).isEmpty()) {
            ejemplarRepository.saveAndFlush(ejemplar);
            edicion = EdicionResourceIT.createEntity(em);
        } else {
            edicion = TestUtil.findAll(em, Edicion.class).get(0);
        }
        em.persist(edicion);
        em.flush();
        ejemplar.setEdicion(edicion);
        ejemplarRepository.saveAndFlush(ejemplar);
        Long edicionId = edicion.getId();
        // Get all the ejemplarList where edicion equals to edicionId
        defaultEjemplarShouldBeFound("edicionId.equals=" + edicionId);

        // Get all the ejemplarList where edicion equals to (edicionId + 1)
        defaultEjemplarShouldNotBeFound("edicionId.equals=" + (edicionId + 1));
    }

    private void defaultEjemplarFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultEjemplarShouldBeFound(shouldBeFound);
        defaultEjemplarShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultEjemplarShouldBeFound(String filter) throws Exception {
        restEjemplarMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ejemplar.getId().intValue())))
            .andExpect(jsonPath("$.[*].codigoBarras").value(hasItem(DEFAULT_CODIGO_BARRAS)))
            .andExpect(jsonPath("$.[*].estado").value(hasItem(DEFAULT_ESTADO.toString())))
            .andExpect(jsonPath("$.[*].ubicacion").value(hasItem(DEFAULT_UBICACION)));

        // Check, that the count call also returns 1
        restEjemplarMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultEjemplarShouldNotBeFound(String filter) throws Exception {
        restEjemplarMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restEjemplarMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingEjemplar() throws Exception {
        // Get the ejemplar
        restEjemplarMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingEjemplar() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ejemplar
        Ejemplar updatedEjemplar = ejemplarRepository.findById(ejemplar.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedEjemplar are not directly saved in db
        em.detach(updatedEjemplar);
        updatedEjemplar.codigoBarras(UPDATED_CODIGO_BARRAS).estado(UPDATED_ESTADO).ubicacion(UPDATED_UBICACION);
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(updatedEjemplar);

        restEjemplarMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ejemplarDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ejemplarDTO))
            )
            .andExpect(status().isOk());

        // Validate the Ejemplar in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEjemplarToMatchAllProperties(updatedEjemplar);
    }

    @Test
    @Transactional
    void putNonExistingEjemplar() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        ejemplar.setId(longCount.incrementAndGet());

        // Create the Ejemplar
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(ejemplar);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEjemplarMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ejemplarDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ejemplarDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Ejemplar in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchEjemplar() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        ejemplar.setId(longCount.incrementAndGet());

        // Create the Ejemplar
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(ejemplar);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEjemplarMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ejemplarDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Ejemplar in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamEjemplar() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        ejemplar.setId(longCount.incrementAndGet());

        // Create the Ejemplar
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(ejemplar);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEjemplarMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ejemplarDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Ejemplar in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateEjemplarWithPatch() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ejemplar using partial update
        Ejemplar partialUpdatedEjemplar = new Ejemplar();
        partialUpdatedEjemplar.setId(ejemplar.getId());

        partialUpdatedEjemplar.estado(UPDATED_ESTADO).ubicacion(UPDATED_UBICACION);

        restEjemplarMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEjemplar.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEjemplar))
            )
            .andExpect(status().isOk());

        // Validate the Ejemplar in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEjemplarUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedEjemplar, ejemplar), getPersistedEjemplar(ejemplar));
    }

    @Test
    @Transactional
    void fullUpdateEjemplarWithPatch() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ejemplar using partial update
        Ejemplar partialUpdatedEjemplar = new Ejemplar();
        partialUpdatedEjemplar.setId(ejemplar.getId());

        partialUpdatedEjemplar.codigoBarras(UPDATED_CODIGO_BARRAS).estado(UPDATED_ESTADO).ubicacion(UPDATED_UBICACION);

        restEjemplarMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEjemplar.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEjemplar))
            )
            .andExpect(status().isOk());

        // Validate the Ejemplar in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEjemplarUpdatableFieldsEquals(partialUpdatedEjemplar, getPersistedEjemplar(partialUpdatedEjemplar));
    }

    @Test
    @Transactional
    void patchNonExistingEjemplar() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        ejemplar.setId(longCount.incrementAndGet());

        // Create the Ejemplar
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(ejemplar);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEjemplarMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, ejemplarDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ejemplarDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Ejemplar in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchEjemplar() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        ejemplar.setId(longCount.incrementAndGet());

        // Create the Ejemplar
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(ejemplar);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEjemplarMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ejemplarDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Ejemplar in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamEjemplar() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        ejemplar.setId(longCount.incrementAndGet());

        // Create the Ejemplar
        EjemplarDTO ejemplarDTO = ejemplarMapper.toDto(ejemplar);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEjemplarMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(ejemplarDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Ejemplar in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteEjemplar() throws Exception {
        // Initialize the database
        insertedEjemplar = ejemplarRepository.saveAndFlush(ejemplar);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the ejemplar
        restEjemplarMockMvc
            .perform(delete(ENTITY_API_URL_ID, ejemplar.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return ejemplarRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Ejemplar getPersistedEjemplar(Ejemplar ejemplar) {
        return ejemplarRepository.findById(ejemplar.getId()).orElseThrow();
    }

    protected void assertPersistedEjemplarToMatchAllProperties(Ejemplar expectedEjemplar) {
        assertEjemplarAllPropertiesEquals(expectedEjemplar, getPersistedEjemplar(expectedEjemplar));
    }

    protected void assertPersistedEjemplarToMatchUpdatableProperties(Ejemplar expectedEjemplar) {
        assertEjemplarAllUpdatablePropertiesEquals(expectedEjemplar, getPersistedEjemplar(expectedEjemplar));
    }
}
