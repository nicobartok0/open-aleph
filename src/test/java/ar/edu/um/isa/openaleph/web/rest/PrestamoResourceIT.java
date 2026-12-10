package ar.edu.um.isa.openaleph.web.rest;

import static ar.edu.um.isa.openaleph.domain.PrestamoAsserts.*;
import static ar.edu.um.isa.openaleph.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ar.edu.um.isa.openaleph.IntegrationTest;
import ar.edu.um.isa.openaleph.domain.Ejemplar;
import ar.edu.um.isa.openaleph.domain.Prestamo;
import ar.edu.um.isa.openaleph.domain.User;
import ar.edu.um.isa.openaleph.repository.PrestamoRepository;
import ar.edu.um.isa.openaleph.repository.UserRepository;
import ar.edu.um.isa.openaleph.service.PrestamoService;
import ar.edu.um.isa.openaleph.service.dto.PrestamoDTO;
import ar.edu.um.isa.openaleph.service.mapper.PrestamoMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link PrestamoResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class PrestamoResourceIT {

    private static final Instant DEFAULT_PRESTADO_EN = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_PRESTADO_EN = Instant.ofEpochMilli(1702666167689L);

    private static final Instant DEFAULT_VENCE_EN = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_VENCE_EN = Instant.ofEpochMilli(1702666167689L);

    private static final Instant DEFAULT_DEVUELTO_EN = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DEVUELTO_EN = Instant.ofEpochMilli(1702666167689L);

    private static final String DEFAULT_NOTAS = "AAAAAAAAAA";
    private static final String UPDATED_NOTAS = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/prestamos";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private PrestamoRepository prestamoRepositoryMock;

    @Autowired
    private PrestamoMapper prestamoMapper;

    @Mock
    private PrestamoService prestamoServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPrestamoMockMvc;

    private Prestamo prestamo;

    private Prestamo insertedPrestamo;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Prestamo createEntity(EntityManager em) {
        Prestamo prestamo = new Prestamo()
            .prestadoEn(DEFAULT_PRESTADO_EN)
            .venceEn(DEFAULT_VENCE_EN)
            .devueltoEn(DEFAULT_DEVUELTO_EN)
            .notas(DEFAULT_NOTAS);
        // Add required entity
        Ejemplar ejemplar;
        if (TestUtil.findAll(em, Ejemplar.class).isEmpty()) {
            ejemplar = EjemplarResourceIT.createEntity(em);
            em.persist(ejemplar);
            em.flush();
        } else {
            ejemplar = TestUtil.findAll(em, Ejemplar.class).get(0);
        }
        prestamo.setEjemplar(ejemplar);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        prestamo.setUsuario(user);
        return prestamo;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Prestamo createUpdatedEntity(EntityManager em) {
        Prestamo updatedPrestamo = new Prestamo()
            .prestadoEn(UPDATED_PRESTADO_EN)
            .venceEn(UPDATED_VENCE_EN)
            .devueltoEn(UPDATED_DEVUELTO_EN)
            .notas(UPDATED_NOTAS);
        // Add required entity
        Ejemplar ejemplar;
        if (TestUtil.findAll(em, Ejemplar.class).isEmpty()) {
            ejemplar = EjemplarResourceIT.createUpdatedEntity(em);
            em.persist(ejemplar);
            em.flush();
        } else {
            ejemplar = TestUtil.findAll(em, Ejemplar.class).get(0);
        }
        updatedPrestamo.setEjemplar(ejemplar);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedPrestamo.setUsuario(user);
        return updatedPrestamo;
    }

    @BeforeEach
    void initTest() {
        prestamo = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedPrestamo != null) {
            prestamoRepository.delete(insertedPrestamo);
            insertedPrestamo = null;
        }
    }

    @Test
    @Transactional
    void createPrestamo() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Prestamo
        PrestamoDTO prestamoDTO = prestamoMapper.toDto(prestamo);
        var returnedPrestamoDTO = om.readValue(
            restPrestamoMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(prestamoDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PrestamoDTO.class
        );

        // Validate the Prestamo in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPrestamo = prestamoMapper.toEntity(returnedPrestamoDTO);
        assertPrestamoUpdatableFieldsEquals(returnedPrestamo, getPersistedPrestamo(returnedPrestamo));

        insertedPrestamo = returnedPrestamo;
    }

    @Test
    @Transactional
    void createPrestamoWithExistingId() throws Exception {
        // Create the Prestamo with an existing ID
        prestamo.setId(1L);
        PrestamoDTO prestamoDTO = prestamoMapper.toDto(prestamo);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPrestamoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(prestamoDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Prestamo in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkPrestadoEnIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        prestamo.setPrestadoEn(null);

        // Create the Prestamo, which fails.
        PrestamoDTO prestamoDTO = prestamoMapper.toDto(prestamo);

        restPrestamoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(prestamoDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkVenceEnIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        prestamo.setVenceEn(null);

        // Create the Prestamo, which fails.
        PrestamoDTO prestamoDTO = prestamoMapper.toDto(prestamo);

        restPrestamoMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(prestamoDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllPrestamos() throws Exception {
        // Initialize the database
        insertedPrestamo = prestamoRepository.saveAndFlush(prestamo);

        // Get all the prestamoList
        restPrestamoMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(prestamo.getId().intValue())))
            .andExpect(jsonPath("$.[*].prestadoEn").value(hasItem(DEFAULT_PRESTADO_EN.toString())))
            .andExpect(jsonPath("$.[*].venceEn").value(hasItem(DEFAULT_VENCE_EN.toString())))
            .andExpect(jsonPath("$.[*].devueltoEn").value(hasItem(DEFAULT_DEVUELTO_EN.toString())))
            .andExpect(jsonPath("$.[*].notas").value(hasItem(DEFAULT_NOTAS)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPrestamosWithEagerRelationshipsIsEnabled() throws Exception {
        when(prestamoServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPrestamoMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(prestamoServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPrestamosWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(prestamoServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPrestamoMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(prestamoRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getPrestamo() throws Exception {
        // Initialize the database
        insertedPrestamo = prestamoRepository.saveAndFlush(prestamo);

        // Get the prestamo
        restPrestamoMockMvc
            .perform(get(ENTITY_API_URL_ID, prestamo.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(prestamo.getId().intValue()))
            .andExpect(jsonPath("$.prestadoEn").value(DEFAULT_PRESTADO_EN.toString()))
            .andExpect(jsonPath("$.venceEn").value(DEFAULT_VENCE_EN.toString()))
            .andExpect(jsonPath("$.devueltoEn").value(DEFAULT_DEVUELTO_EN.toString()))
            .andExpect(jsonPath("$.notas").value(DEFAULT_NOTAS));
    }

    @Test
    @Transactional
    void getNonExistingPrestamo() throws Exception {
        // Get the prestamo
        restPrestamoMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPrestamo() throws Exception {
        // Initialize the database
        insertedPrestamo = prestamoRepository.saveAndFlush(prestamo);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the prestamo
        Prestamo updatedPrestamo = prestamoRepository.findById(prestamo.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPrestamo are not directly saved in db
        em.detach(updatedPrestamo);
        updatedPrestamo.prestadoEn(UPDATED_PRESTADO_EN).venceEn(UPDATED_VENCE_EN).devueltoEn(UPDATED_DEVUELTO_EN).notas(UPDATED_NOTAS);
        PrestamoDTO prestamoDTO = prestamoMapper.toDto(updatedPrestamo);

        restPrestamoMockMvc
            .perform(
                put(ENTITY_API_URL_ID, prestamoDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(prestamoDTO))
            )
            .andExpect(status().isOk());

        // Validate the Prestamo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPrestamoToMatchAllProperties(updatedPrestamo);
    }

    @Test
    @Transactional
    void putNonExistingPrestamo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prestamo.setId(longCount.incrementAndGet());

        // Create the Prestamo
        PrestamoDTO prestamoDTO = prestamoMapper.toDto(prestamo);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPrestamoMockMvc
            .perform(
                put(ENTITY_API_URL_ID, prestamoDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(prestamoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Prestamo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPrestamo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prestamo.setId(longCount.incrementAndGet());

        // Create the Prestamo
        PrestamoDTO prestamoDTO = prestamoMapper.toDto(prestamo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPrestamoMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(prestamoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Prestamo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPrestamo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prestamo.setId(longCount.incrementAndGet());

        // Create the Prestamo
        PrestamoDTO prestamoDTO = prestamoMapper.toDto(prestamo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPrestamoMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(prestamoDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Prestamo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePrestamoWithPatch() throws Exception {
        // Initialize the database
        insertedPrestamo = prestamoRepository.saveAndFlush(prestamo);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the prestamo using partial update
        Prestamo partialUpdatedPrestamo = new Prestamo();
        partialUpdatedPrestamo.setId(prestamo.getId());

        partialUpdatedPrestamo.devueltoEn(UPDATED_DEVUELTO_EN).notas(UPDATED_NOTAS);

        restPrestamoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPrestamo.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPrestamo))
            )
            .andExpect(status().isOk());

        // Validate the Prestamo in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPrestamoUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedPrestamo, prestamo), getPersistedPrestamo(prestamo));
    }

    @Test
    @Transactional
    void fullUpdatePrestamoWithPatch() throws Exception {
        // Initialize the database
        insertedPrestamo = prestamoRepository.saveAndFlush(prestamo);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the prestamo using partial update
        Prestamo partialUpdatedPrestamo = new Prestamo();
        partialUpdatedPrestamo.setId(prestamo.getId());

        partialUpdatedPrestamo
            .prestadoEn(UPDATED_PRESTADO_EN)
            .venceEn(UPDATED_VENCE_EN)
            .devueltoEn(UPDATED_DEVUELTO_EN)
            .notas(UPDATED_NOTAS);

        restPrestamoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPrestamo.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPrestamo))
            )
            .andExpect(status().isOk());

        // Validate the Prestamo in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPrestamoUpdatableFieldsEquals(partialUpdatedPrestamo, getPersistedPrestamo(partialUpdatedPrestamo));
    }

    @Test
    @Transactional
    void patchNonExistingPrestamo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prestamo.setId(longCount.incrementAndGet());

        // Create the Prestamo
        PrestamoDTO prestamoDTO = prestamoMapper.toDto(prestamo);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPrestamoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, prestamoDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(prestamoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Prestamo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPrestamo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prestamo.setId(longCount.incrementAndGet());

        // Create the Prestamo
        PrestamoDTO prestamoDTO = prestamoMapper.toDto(prestamo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPrestamoMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(prestamoDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Prestamo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPrestamo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prestamo.setId(longCount.incrementAndGet());

        // Create the Prestamo
        PrestamoDTO prestamoDTO = prestamoMapper.toDto(prestamo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPrestamoMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(prestamoDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Prestamo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePrestamo() throws Exception {
        // Initialize the database
        insertedPrestamo = prestamoRepository.saveAndFlush(prestamo);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the prestamo
        restPrestamoMockMvc
            .perform(delete(ENTITY_API_URL_ID, prestamo.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return prestamoRepository.count();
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

    protected Prestamo getPersistedPrestamo(Prestamo prestamo) {
        return prestamoRepository.findById(prestamo.getId()).orElseThrow();
    }

    protected void assertPersistedPrestamoToMatchAllProperties(Prestamo expectedPrestamo) {
        assertPrestamoAllPropertiesEquals(expectedPrestamo, getPersistedPrestamo(expectedPrestamo));
    }

    protected void assertPersistedPrestamoToMatchUpdatableProperties(Prestamo expectedPrestamo) {
        assertPrestamoAllUpdatablePropertiesEquals(expectedPrestamo, getPersistedPrestamo(expectedPrestamo));
    }
}
