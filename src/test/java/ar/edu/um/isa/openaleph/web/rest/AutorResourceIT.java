package ar.edu.um.isa.openaleph.web.rest;

import static ar.edu.um.isa.openaleph.domain.AutorAsserts.*;
import static ar.edu.um.isa.openaleph.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ar.edu.um.isa.openaleph.IntegrationTest;
import ar.edu.um.isa.openaleph.domain.Autor;
import ar.edu.um.isa.openaleph.repository.AutorRepository;
import ar.edu.um.isa.openaleph.service.dto.AutorDTO;
import ar.edu.um.isa.openaleph.service.mapper.AutorMapper;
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
 * Integration tests for the {@link AutorResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class AutorResourceIT {

    private static final String DEFAULT_NOMBRE = "AAAAAAAAAA";
    private static final String UPDATED_NOMBRE = "BBBBBBBBBB";

    private static final String DEFAULT_NOMBRE_NORMALIZADO = "AAAAAAAAAA";
    private static final String UPDATED_NOMBRE_NORMALIZADO = "BBBBBBBBBB";

    private static final Integer DEFAULT_ANIO_NACIMIENTO = -3000;
    private static final Integer UPDATED_ANIO_NACIMIENTO = -2999;

    private static final Integer DEFAULT_ANIO_FALLECIMIENTO = -3000;
    private static final Integer UPDATED_ANIO_FALLECIMIENTO = -2999;

    private static final String ENTITY_API_URL = "/api/autors";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private AutorMapper autorMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAutorMockMvc;

    private Autor autor;

    private Autor insertedAutor;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Autor createEntity() {
        return new Autor()
            .nombre(DEFAULT_NOMBRE)
            .nombreNormalizado(DEFAULT_NOMBRE_NORMALIZADO)
            .anioNacimiento(DEFAULT_ANIO_NACIMIENTO)
            .anioFallecimiento(DEFAULT_ANIO_FALLECIMIENTO);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Autor createUpdatedEntity() {
        return new Autor()
            .nombre(UPDATED_NOMBRE)
            .nombreNormalizado(UPDATED_NOMBRE_NORMALIZADO)
            .anioNacimiento(UPDATED_ANIO_NACIMIENTO)
            .anioFallecimiento(UPDATED_ANIO_FALLECIMIENTO);
    }

    @BeforeEach
    void initTest() {
        autor = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAutor != null) {
            autorRepository.delete(insertedAutor);
            insertedAutor = null;
        }
    }

    @Test
    @Transactional
    void createAutor() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Autor
        AutorDTO autorDTO = autorMapper.toDto(autor);
        var returnedAutorDTO = om.readValue(
            restAutorMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(autorDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AutorDTO.class
        );

        // Validate the Autor in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAutor = autorMapper.toEntity(returnedAutorDTO);
        assertAutorUpdatableFieldsEquals(returnedAutor, getPersistedAutor(returnedAutor));

        insertedAutor = returnedAutor;
    }

    @Test
    @Transactional
    void createAutorWithExistingId() throws Exception {
        // Create the Autor with an existing ID
        autor.setId(1L);
        AutorDTO autorDTO = autorMapper.toDto(autor);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAutorMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(autorDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Autor in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNombreIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        autor.setNombre(null);

        // Create the Autor, which fails.
        AutorDTO autorDTO = autorMapper.toDto(autor);

        restAutorMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(autorDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNombreNormalizadoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        autor.setNombreNormalizado(null);

        // Create the Autor, which fails.
        AutorDTO autorDTO = autorMapper.toDto(autor);

        restAutorMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(autorDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAutors() throws Exception {
        // Initialize the database
        insertedAutor = autorRepository.saveAndFlush(autor);

        // Get all the autorList
        restAutorMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(autor.getId().intValue())))
            .andExpect(jsonPath("$.[*].nombre").value(hasItem(DEFAULT_NOMBRE)))
            .andExpect(jsonPath("$.[*].nombreNormalizado").value(hasItem(DEFAULT_NOMBRE_NORMALIZADO)))
            .andExpect(jsonPath("$.[*].anioNacimiento").value(hasItem(DEFAULT_ANIO_NACIMIENTO)))
            .andExpect(jsonPath("$.[*].anioFallecimiento").value(hasItem(DEFAULT_ANIO_FALLECIMIENTO)));
    }

    @Test
    @Transactional
    void getAutor() throws Exception {
        // Initialize the database
        insertedAutor = autorRepository.saveAndFlush(autor);

        // Get the autor
        restAutorMockMvc
            .perform(get(ENTITY_API_URL_ID, autor.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(autor.getId().intValue()))
            .andExpect(jsonPath("$.nombre").value(DEFAULT_NOMBRE))
            .andExpect(jsonPath("$.nombreNormalizado").value(DEFAULT_NOMBRE_NORMALIZADO))
            .andExpect(jsonPath("$.anioNacimiento").value(DEFAULT_ANIO_NACIMIENTO))
            .andExpect(jsonPath("$.anioFallecimiento").value(DEFAULT_ANIO_FALLECIMIENTO));
    }

    @Test
    @Transactional
    void getNonExistingAutor() throws Exception {
        // Get the autor
        restAutorMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAutor() throws Exception {
        // Initialize the database
        insertedAutor = autorRepository.saveAndFlush(autor);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the autor
        Autor updatedAutor = autorRepository.findById(autor.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAutor are not directly saved in db
        em.detach(updatedAutor);
        updatedAutor
            .nombre(UPDATED_NOMBRE)
            .nombreNormalizado(UPDATED_NOMBRE_NORMALIZADO)
            .anioNacimiento(UPDATED_ANIO_NACIMIENTO)
            .anioFallecimiento(UPDATED_ANIO_FALLECIMIENTO);
        AutorDTO autorDTO = autorMapper.toDto(updatedAutor);

        restAutorMockMvc
            .perform(
                put(ENTITY_API_URL_ID, autorDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(autorDTO))
            )
            .andExpect(status().isOk());

        // Validate the Autor in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAutorToMatchAllProperties(updatedAutor);
    }

    @Test
    @Transactional
    void putNonExistingAutor() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        autor.setId(longCount.incrementAndGet());

        // Create the Autor
        AutorDTO autorDTO = autorMapper.toDto(autor);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAutorMockMvc
            .perform(
                put(ENTITY_API_URL_ID, autorDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(autorDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Autor in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAutor() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        autor.setId(longCount.incrementAndGet());

        // Create the Autor
        AutorDTO autorDTO = autorMapper.toDto(autor);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAutorMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(autorDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Autor in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAutor() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        autor.setId(longCount.incrementAndGet());

        // Create the Autor
        AutorDTO autorDTO = autorMapper.toDto(autor);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAutorMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(autorDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Autor in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAutorWithPatch() throws Exception {
        // Initialize the database
        insertedAutor = autorRepository.saveAndFlush(autor);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the autor using partial update
        Autor partialUpdatedAutor = new Autor();
        partialUpdatedAutor.setId(autor.getId());

        partialUpdatedAutor
            .nombre(UPDATED_NOMBRE)
            .nombreNormalizado(UPDATED_NOMBRE_NORMALIZADO)
            .anioNacimiento(UPDATED_ANIO_NACIMIENTO)
            .anioFallecimiento(UPDATED_ANIO_FALLECIMIENTO);

        restAutorMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAutor.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAutor))
            )
            .andExpect(status().isOk());

        // Validate the Autor in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAutorUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedAutor, autor), getPersistedAutor(autor));
    }

    @Test
    @Transactional
    void fullUpdateAutorWithPatch() throws Exception {
        // Initialize the database
        insertedAutor = autorRepository.saveAndFlush(autor);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the autor using partial update
        Autor partialUpdatedAutor = new Autor();
        partialUpdatedAutor.setId(autor.getId());

        partialUpdatedAutor
            .nombre(UPDATED_NOMBRE)
            .nombreNormalizado(UPDATED_NOMBRE_NORMALIZADO)
            .anioNacimiento(UPDATED_ANIO_NACIMIENTO)
            .anioFallecimiento(UPDATED_ANIO_FALLECIMIENTO);

        restAutorMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAutor.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAutor))
            )
            .andExpect(status().isOk());

        // Validate the Autor in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAutorUpdatableFieldsEquals(partialUpdatedAutor, getPersistedAutor(partialUpdatedAutor));
    }

    @Test
    @Transactional
    void patchNonExistingAutor() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        autor.setId(longCount.incrementAndGet());

        // Create the Autor
        AutorDTO autorDTO = autorMapper.toDto(autor);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAutorMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, autorDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(autorDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Autor in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAutor() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        autor.setId(longCount.incrementAndGet());

        // Create the Autor
        AutorDTO autorDTO = autorMapper.toDto(autor);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAutorMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(autorDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Autor in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAutor() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        autor.setId(longCount.incrementAndGet());

        // Create the Autor
        AutorDTO autorDTO = autorMapper.toDto(autor);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAutorMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(autorDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Autor in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAutor() throws Exception {
        // Initialize the database
        insertedAutor = autorRepository.saveAndFlush(autor);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the autor
        restAutorMockMvc
            .perform(delete(ENTITY_API_URL_ID, autor.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return autorRepository.count();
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

    protected Autor getPersistedAutor(Autor autor) {
        return autorRepository.findById(autor.getId()).orElseThrow();
    }

    protected void assertPersistedAutorToMatchAllProperties(Autor expectedAutor) {
        assertAutorAllPropertiesEquals(expectedAutor, getPersistedAutor(expectedAutor));
    }

    protected void assertPersistedAutorToMatchUpdatableProperties(Autor expectedAutor) {
        assertAutorAllUpdatablePropertiesEquals(expectedAutor, getPersistedAutor(expectedAutor));
    }
}
