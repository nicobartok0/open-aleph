package ar.edu.um.isa.openaleph.web.rest;

import static ar.edu.um.isa.openaleph.domain.FuenteAsserts.*;
import static ar.edu.um.isa.openaleph.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ar.edu.um.isa.openaleph.IntegrationTest;
import ar.edu.um.isa.openaleph.domain.Fuente;
import ar.edu.um.isa.openaleph.domain.enumeration.TipoFuente;
import ar.edu.um.isa.openaleph.repository.FuenteRepository;
import ar.edu.um.isa.openaleph.service.dto.FuenteDTO;
import ar.edu.um.isa.openaleph.service.mapper.FuenteMapper;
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
 * Integration tests for the {@link FuenteResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class FuenteResourceIT {

    private static final String DEFAULT_NOMBRE = "AAAAAAAAAA";
    private static final String UPDATED_NOMBRE = "BBBBBBBBBB";

    private static final TipoFuente DEFAULT_TIPO = TipoFuente.OPEN_LIBRARY;
    private static final TipoFuente UPDATED_TIPO = TipoFuente.APPLE_BOOKS;

    private static final String DEFAULT_API_URL = "AAAAAAAAAA";
    private static final String UPDATED_API_URL = "BBBBBBBBBB";

    private static final Boolean DEFAULT_ACTIVA = false;
    private static final Boolean UPDATED_ACTIVA = true;

    private static final Integer DEFAULT_TIMEOUT_MS = 500;
    private static final Integer UPDATED_TIMEOUT_MS = 501;

    private static final String ENTITY_API_URL = "/api/fuentes";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private FuenteRepository fuenteRepository;

    @Autowired
    private FuenteMapper fuenteMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restFuenteMockMvc;

    private Fuente fuente;

    private Fuente insertedFuente;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Fuente createEntity() {
        return new Fuente()
            .nombre(DEFAULT_NOMBRE)
            .tipo(DEFAULT_TIPO)
            .apiUrl(DEFAULT_API_URL)
            .activa(DEFAULT_ACTIVA)
            .timeoutMs(DEFAULT_TIMEOUT_MS);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Fuente createUpdatedEntity() {
        return new Fuente()
            .nombre(UPDATED_NOMBRE)
            .tipo(UPDATED_TIPO)
            .apiUrl(UPDATED_API_URL)
            .activa(UPDATED_ACTIVA)
            .timeoutMs(UPDATED_TIMEOUT_MS);
    }

    @BeforeEach
    void initTest() {
        fuente = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedFuente != null) {
            fuenteRepository.delete(insertedFuente);
            insertedFuente = null;
        }
    }

    @Test
    @Transactional
    void createFuente() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Fuente
        FuenteDTO fuenteDTO = fuenteMapper.toDto(fuente);
        var returnedFuenteDTO = om.readValue(
            restFuenteMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(fuenteDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            FuenteDTO.class
        );

        // Validate the Fuente in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedFuente = fuenteMapper.toEntity(returnedFuenteDTO);
        assertFuenteUpdatableFieldsEquals(returnedFuente, getPersistedFuente(returnedFuente));

        insertedFuente = returnedFuente;
    }

    @Test
    @Transactional
    void createFuenteWithExistingId() throws Exception {
        // Create the Fuente with an existing ID
        fuente.setId(1L);
        FuenteDTO fuenteDTO = fuenteMapper.toDto(fuente);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restFuenteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(fuenteDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Fuente in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNombreIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        fuente.setNombre(null);

        // Create the Fuente, which fails.
        FuenteDTO fuenteDTO = fuenteMapper.toDto(fuente);

        restFuenteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(fuenteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTipoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        fuente.setTipo(null);

        // Create the Fuente, which fails.
        FuenteDTO fuenteDTO = fuenteMapper.toDto(fuente);

        restFuenteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(fuenteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkActivaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        fuente.setActiva(null);

        // Create the Fuente, which fails.
        FuenteDTO fuenteDTO = fuenteMapper.toDto(fuente);

        restFuenteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(fuenteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllFuentes() throws Exception {
        // Initialize the database
        insertedFuente = fuenteRepository.saveAndFlush(fuente);

        // Get all the fuenteList
        restFuenteMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(fuente.getId().intValue())))
            .andExpect(jsonPath("$.[*].nombre").value(hasItem(DEFAULT_NOMBRE)))
            .andExpect(jsonPath("$.[*].tipo").value(hasItem(DEFAULT_TIPO.toString())))
            .andExpect(jsonPath("$.[*].apiUrl").value(hasItem(DEFAULT_API_URL)))
            .andExpect(jsonPath("$.[*].activa").value(hasItem(DEFAULT_ACTIVA)))
            .andExpect(jsonPath("$.[*].timeoutMs").value(hasItem(DEFAULT_TIMEOUT_MS)));
    }

    @Test
    @Transactional
    void getFuente() throws Exception {
        // Initialize the database
        insertedFuente = fuenteRepository.saveAndFlush(fuente);

        // Get the fuente
        restFuenteMockMvc
            .perform(get(ENTITY_API_URL_ID, fuente.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(fuente.getId().intValue()))
            .andExpect(jsonPath("$.nombre").value(DEFAULT_NOMBRE))
            .andExpect(jsonPath("$.tipo").value(DEFAULT_TIPO.toString()))
            .andExpect(jsonPath("$.apiUrl").value(DEFAULT_API_URL))
            .andExpect(jsonPath("$.activa").value(DEFAULT_ACTIVA))
            .andExpect(jsonPath("$.timeoutMs").value(DEFAULT_TIMEOUT_MS));
    }

    @Test
    @Transactional
    void getNonExistingFuente() throws Exception {
        // Get the fuente
        restFuenteMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingFuente() throws Exception {
        // Initialize the database
        insertedFuente = fuenteRepository.saveAndFlush(fuente);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the fuente
        Fuente updatedFuente = fuenteRepository.findById(fuente.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedFuente are not directly saved in db
        em.detach(updatedFuente);
        updatedFuente
            .nombre(UPDATED_NOMBRE)
            .tipo(UPDATED_TIPO)
            .apiUrl(UPDATED_API_URL)
            .activa(UPDATED_ACTIVA)
            .timeoutMs(UPDATED_TIMEOUT_MS);
        FuenteDTO fuenteDTO = fuenteMapper.toDto(updatedFuente);

        restFuenteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, fuenteDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(fuenteDTO))
            )
            .andExpect(status().isOk());

        // Validate the Fuente in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedFuenteToMatchAllProperties(updatedFuente);
    }

    @Test
    @Transactional
    void putNonExistingFuente() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        fuente.setId(longCount.incrementAndGet());

        // Create the Fuente
        FuenteDTO fuenteDTO = fuenteMapper.toDto(fuente);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFuenteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, fuenteDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(fuenteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Fuente in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchFuente() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        fuente.setId(longCount.incrementAndGet());

        // Create the Fuente
        FuenteDTO fuenteDTO = fuenteMapper.toDto(fuente);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFuenteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(fuenteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Fuente in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamFuente() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        fuente.setId(longCount.incrementAndGet());

        // Create the Fuente
        FuenteDTO fuenteDTO = fuenteMapper.toDto(fuente);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFuenteMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(fuenteDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Fuente in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateFuenteWithPatch() throws Exception {
        // Initialize the database
        insertedFuente = fuenteRepository.saveAndFlush(fuente);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the fuente using partial update
        Fuente partialUpdatedFuente = new Fuente();
        partialUpdatedFuente.setId(fuente.getId());

        partialUpdatedFuente
            .nombre(UPDATED_NOMBRE)
            .tipo(UPDATED_TIPO)
            .apiUrl(UPDATED_API_URL)
            .activa(UPDATED_ACTIVA)
            .timeoutMs(UPDATED_TIMEOUT_MS);

        restFuenteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFuente.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFuente))
            )
            .andExpect(status().isOk());

        // Validate the Fuente in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFuenteUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedFuente, fuente), getPersistedFuente(fuente));
    }

    @Test
    @Transactional
    void fullUpdateFuenteWithPatch() throws Exception {
        // Initialize the database
        insertedFuente = fuenteRepository.saveAndFlush(fuente);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the fuente using partial update
        Fuente partialUpdatedFuente = new Fuente();
        partialUpdatedFuente.setId(fuente.getId());

        partialUpdatedFuente
            .nombre(UPDATED_NOMBRE)
            .tipo(UPDATED_TIPO)
            .apiUrl(UPDATED_API_URL)
            .activa(UPDATED_ACTIVA)
            .timeoutMs(UPDATED_TIMEOUT_MS);

        restFuenteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFuente.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFuente))
            )
            .andExpect(status().isOk());

        // Validate the Fuente in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFuenteUpdatableFieldsEquals(partialUpdatedFuente, getPersistedFuente(partialUpdatedFuente));
    }

    @Test
    @Transactional
    void patchNonExistingFuente() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        fuente.setId(longCount.incrementAndGet());

        // Create the Fuente
        FuenteDTO fuenteDTO = fuenteMapper.toDto(fuente);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFuenteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, fuenteDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(fuenteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Fuente in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchFuente() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        fuente.setId(longCount.incrementAndGet());

        // Create the Fuente
        FuenteDTO fuenteDTO = fuenteMapper.toDto(fuente);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFuenteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(fuenteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Fuente in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamFuente() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        fuente.setId(longCount.incrementAndGet());

        // Create the Fuente
        FuenteDTO fuenteDTO = fuenteMapper.toDto(fuente);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFuenteMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(fuenteDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Fuente in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteFuente() throws Exception {
        // Initialize the database
        insertedFuente = fuenteRepository.saveAndFlush(fuente);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the fuente
        restFuenteMockMvc
            .perform(delete(ENTITY_API_URL_ID, fuente.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return fuenteRepository.count();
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

    protected Fuente getPersistedFuente(Fuente fuente) {
        return fuenteRepository.findById(fuente.getId()).orElseThrow();
    }

    protected void assertPersistedFuenteToMatchAllProperties(Fuente expectedFuente) {
        assertFuenteAllPropertiesEquals(expectedFuente, getPersistedFuente(expectedFuente));
    }

    protected void assertPersistedFuenteToMatchUpdatableProperties(Fuente expectedFuente) {
        assertFuenteAllUpdatablePropertiesEquals(expectedFuente, getPersistedFuente(expectedFuente));
    }
}
