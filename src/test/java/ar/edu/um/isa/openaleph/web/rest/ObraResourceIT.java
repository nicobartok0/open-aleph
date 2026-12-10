package ar.edu.um.isa.openaleph.web.rest;

import static ar.edu.um.isa.openaleph.domain.ObraAsserts.*;
import static ar.edu.um.isa.openaleph.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ar.edu.um.isa.openaleph.IntegrationTest;
import ar.edu.um.isa.openaleph.domain.Autor;
import ar.edu.um.isa.openaleph.domain.Obra;
import ar.edu.um.isa.openaleph.repository.ObraRepository;
import ar.edu.um.isa.openaleph.service.ObraService;
import ar.edu.um.isa.openaleph.service.dto.ObraDTO;
import ar.edu.um.isa.openaleph.service.mapper.ObraMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link ObraResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ObraResourceIT {

    private static final String DEFAULT_TITULO = "AAAAAAAAAA";
    private static final String UPDATED_TITULO = "BBBBBBBBBB";

    private static final String DEFAULT_TITULO_NORMALIZADO = "AAAAAAAAAA";
    private static final String UPDATED_TITULO_NORMALIZADO = "BBBBBBBBBB";

    private static final Integer DEFAULT_ANIO_ORIGINAL = -3000;
    private static final Integer UPDATED_ANIO_ORIGINAL = -2999;
    private static final Integer SMALLER_ANIO_ORIGINAL = -3000 - 1;

    private static final String DEFAULT_SINOPSIS = "AAAAAAAAAA";
    private static final String UPDATED_SINOPSIS = "BBBBBBBBBB";

    private static final String DEFAULT_PORTADA_URL = "AAAAAAAAAA";
    private static final String UPDATED_PORTADA_URL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/obras";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ObraRepository obraRepository;

    @Mock
    private ObraRepository obraRepositoryMock;

    @Autowired
    private ObraMapper obraMapper;

    @Mock
    private ObraService obraServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restObraMockMvc;

    private Obra obra;

    private Obra insertedObra;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Obra createEntity() {
        return new Obra()
            .titulo(DEFAULT_TITULO)
            .tituloNormalizado(DEFAULT_TITULO_NORMALIZADO)
            .anioOriginal(DEFAULT_ANIO_ORIGINAL)
            .sinopsis(DEFAULT_SINOPSIS)
            .portadaUrl(DEFAULT_PORTADA_URL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Obra createUpdatedEntity() {
        return new Obra()
            .titulo(UPDATED_TITULO)
            .tituloNormalizado(UPDATED_TITULO_NORMALIZADO)
            .anioOriginal(UPDATED_ANIO_ORIGINAL)
            .sinopsis(UPDATED_SINOPSIS)
            .portadaUrl(UPDATED_PORTADA_URL);
    }

    @BeforeEach
    void initTest() {
        obra = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedObra != null) {
            obraRepository.delete(insertedObra);
            insertedObra = null;
        }
    }

    @Test
    @Transactional
    void createObra() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Obra
        ObraDTO obraDTO = obraMapper.toDto(obra);
        var returnedObraDTO = om.readValue(
            restObraMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(obraDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ObraDTO.class
        );

        // Validate the Obra in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedObra = obraMapper.toEntity(returnedObraDTO);
        assertObraUpdatableFieldsEquals(returnedObra, getPersistedObra(returnedObra));

        insertedObra = returnedObra;
    }

    @Test
    @Transactional
    void createObraWithExistingId() throws Exception {
        // Create the Obra with an existing ID
        obra.setId(1L);
        ObraDTO obraDTO = obraMapper.toDto(obra);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restObraMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(obraDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Obra in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTituloIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        obra.setTitulo(null);

        // Create the Obra, which fails.
        ObraDTO obraDTO = obraMapper.toDto(obra);

        restObraMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(obraDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTituloNormalizadoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        obra.setTituloNormalizado(null);

        // Create the Obra, which fails.
        ObraDTO obraDTO = obraMapper.toDto(obra);

        restObraMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(obraDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllObras() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList
        restObraMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(obra.getId().intValue())))
            .andExpect(jsonPath("$.[*].titulo").value(hasItem(DEFAULT_TITULO)))
            .andExpect(jsonPath("$.[*].tituloNormalizado").value(hasItem(DEFAULT_TITULO_NORMALIZADO)))
            .andExpect(jsonPath("$.[*].anioOriginal").value(hasItem(DEFAULT_ANIO_ORIGINAL)))
            .andExpect(jsonPath("$.[*].sinopsis").value(hasItem(DEFAULT_SINOPSIS)))
            .andExpect(jsonPath("$.[*].portadaUrl").value(hasItem(DEFAULT_PORTADA_URL)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllObrasWithEagerRelationshipsIsEnabled() throws Exception {
        when(obraServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restObraMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(obraServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllObrasWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(obraServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restObraMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(obraRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getObra() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get the obra
        restObraMockMvc
            .perform(get(ENTITY_API_URL_ID, obra.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(obra.getId().intValue()))
            .andExpect(jsonPath("$.titulo").value(DEFAULT_TITULO))
            .andExpect(jsonPath("$.tituloNormalizado").value(DEFAULT_TITULO_NORMALIZADO))
            .andExpect(jsonPath("$.anioOriginal").value(DEFAULT_ANIO_ORIGINAL))
            .andExpect(jsonPath("$.sinopsis").value(DEFAULT_SINOPSIS))
            .andExpect(jsonPath("$.portadaUrl").value(DEFAULT_PORTADA_URL));
    }

    @Test
    @Transactional
    void getObrasByIdFiltering() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        Long id = obra.getId();

        defaultObraFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultObraFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultObraFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllObrasByTituloIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where titulo equals to
        defaultObraFiltering("titulo.equals=" + DEFAULT_TITULO, "titulo.equals=" + UPDATED_TITULO);
    }

    @Test
    @Transactional
    void getAllObrasByTituloIsInShouldWork() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where titulo in
        defaultObraFiltering("titulo.in=" + DEFAULT_TITULO + "," + UPDATED_TITULO, "titulo.in=" + UPDATED_TITULO);
    }

    @Test
    @Transactional
    void getAllObrasByTituloIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where titulo is not null
        defaultObraFiltering("titulo.specified=true", "titulo.specified=false");
    }

    @Test
    @Transactional
    void getAllObrasByTituloContainsSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where titulo contains
        defaultObraFiltering("titulo.contains=" + DEFAULT_TITULO, "titulo.contains=" + UPDATED_TITULO);
    }

    @Test
    @Transactional
    void getAllObrasByTituloNotContainsSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where titulo does not contain
        defaultObraFiltering("titulo.doesNotContain=" + UPDATED_TITULO, "titulo.doesNotContain=" + DEFAULT_TITULO);
    }

    @Test
    @Transactional
    void getAllObrasByTituloNormalizadoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where tituloNormalizado equals to
        defaultObraFiltering(
            "tituloNormalizado.equals=" + DEFAULT_TITULO_NORMALIZADO,
            "tituloNormalizado.equals=" + UPDATED_TITULO_NORMALIZADO
        );
    }

    @Test
    @Transactional
    void getAllObrasByTituloNormalizadoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where tituloNormalizado in
        defaultObraFiltering(
            "tituloNormalizado.in=" + DEFAULT_TITULO_NORMALIZADO + "," + UPDATED_TITULO_NORMALIZADO,
            "tituloNormalizado.in=" + UPDATED_TITULO_NORMALIZADO
        );
    }

    @Test
    @Transactional
    void getAllObrasByTituloNormalizadoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where tituloNormalizado is not null
        defaultObraFiltering("tituloNormalizado.specified=true", "tituloNormalizado.specified=false");
    }

    @Test
    @Transactional
    void getAllObrasByTituloNormalizadoContainsSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where tituloNormalizado contains
        defaultObraFiltering(
            "tituloNormalizado.contains=" + DEFAULT_TITULO_NORMALIZADO,
            "tituloNormalizado.contains=" + UPDATED_TITULO_NORMALIZADO
        );
    }

    @Test
    @Transactional
    void getAllObrasByTituloNormalizadoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where tituloNormalizado does not contain
        defaultObraFiltering(
            "tituloNormalizado.doesNotContain=" + UPDATED_TITULO_NORMALIZADO,
            "tituloNormalizado.doesNotContain=" + DEFAULT_TITULO_NORMALIZADO
        );
    }

    @Test
    @Transactional
    void getAllObrasByAnioOriginalIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where anioOriginal equals to
        defaultObraFiltering("anioOriginal.equals=" + DEFAULT_ANIO_ORIGINAL, "anioOriginal.equals=" + UPDATED_ANIO_ORIGINAL);
    }

    @Test
    @Transactional
    void getAllObrasByAnioOriginalIsInShouldWork() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where anioOriginal in
        defaultObraFiltering(
            "anioOriginal.in=" + DEFAULT_ANIO_ORIGINAL + "," + UPDATED_ANIO_ORIGINAL,
            "anioOriginal.in=" + UPDATED_ANIO_ORIGINAL
        );
    }

    @Test
    @Transactional
    void getAllObrasByAnioOriginalIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where anioOriginal is not null
        defaultObraFiltering("anioOriginal.specified=true", "anioOriginal.specified=false");
    }

    @Test
    @Transactional
    void getAllObrasByAnioOriginalIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where anioOriginal is greater than or equal to
        defaultObraFiltering(
            "anioOriginal.greaterThanOrEqual=" + DEFAULT_ANIO_ORIGINAL,
            "anioOriginal.greaterThanOrEqual=" + (DEFAULT_ANIO_ORIGINAL + 1)
        );
    }

    @Test
    @Transactional
    void getAllObrasByAnioOriginalIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where anioOriginal is less than or equal to
        defaultObraFiltering(
            "anioOriginal.lessThanOrEqual=" + DEFAULT_ANIO_ORIGINAL,
            "anioOriginal.lessThanOrEqual=" + SMALLER_ANIO_ORIGINAL
        );
    }

    @Test
    @Transactional
    void getAllObrasByAnioOriginalIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where anioOriginal is less than
        defaultObraFiltering("anioOriginal.lessThan=" + (DEFAULT_ANIO_ORIGINAL + 1), "anioOriginal.lessThan=" + DEFAULT_ANIO_ORIGINAL);
    }

    @Test
    @Transactional
    void getAllObrasByAnioOriginalIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where anioOriginal is greater than
        defaultObraFiltering("anioOriginal.greaterThan=" + SMALLER_ANIO_ORIGINAL, "anioOriginal.greaterThan=" + DEFAULT_ANIO_ORIGINAL);
    }

    @Test
    @Transactional
    void getAllObrasBySinopsisIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where sinopsis equals to
        defaultObraFiltering("sinopsis.equals=" + DEFAULT_SINOPSIS, "sinopsis.equals=" + UPDATED_SINOPSIS);
    }

    @Test
    @Transactional
    void getAllObrasBySinopsisIsInShouldWork() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where sinopsis in
        defaultObraFiltering("sinopsis.in=" + DEFAULT_SINOPSIS + "," + UPDATED_SINOPSIS, "sinopsis.in=" + UPDATED_SINOPSIS);
    }

    @Test
    @Transactional
    void getAllObrasBySinopsisIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where sinopsis is not null
        defaultObraFiltering("sinopsis.specified=true", "sinopsis.specified=false");
    }

    @Test
    @Transactional
    void getAllObrasBySinopsisContainsSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where sinopsis contains
        defaultObraFiltering("sinopsis.contains=" + DEFAULT_SINOPSIS, "sinopsis.contains=" + UPDATED_SINOPSIS);
    }

    @Test
    @Transactional
    void getAllObrasBySinopsisNotContainsSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where sinopsis does not contain
        defaultObraFiltering("sinopsis.doesNotContain=" + UPDATED_SINOPSIS, "sinopsis.doesNotContain=" + DEFAULT_SINOPSIS);
    }

    @Test
    @Transactional
    void getAllObrasByPortadaUrlIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where portadaUrl equals to
        defaultObraFiltering("portadaUrl.equals=" + DEFAULT_PORTADA_URL, "portadaUrl.equals=" + UPDATED_PORTADA_URL);
    }

    @Test
    @Transactional
    void getAllObrasByPortadaUrlIsInShouldWork() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where portadaUrl in
        defaultObraFiltering("portadaUrl.in=" + DEFAULT_PORTADA_URL + "," + UPDATED_PORTADA_URL, "portadaUrl.in=" + UPDATED_PORTADA_URL);
    }

    @Test
    @Transactional
    void getAllObrasByPortadaUrlIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where portadaUrl is not null
        defaultObraFiltering("portadaUrl.specified=true", "portadaUrl.specified=false");
    }

    @Test
    @Transactional
    void getAllObrasByPortadaUrlContainsSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where portadaUrl contains
        defaultObraFiltering("portadaUrl.contains=" + DEFAULT_PORTADA_URL, "portadaUrl.contains=" + UPDATED_PORTADA_URL);
    }

    @Test
    @Transactional
    void getAllObrasByPortadaUrlNotContainsSomething() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        // Get all the obraList where portadaUrl does not contain
        defaultObraFiltering("portadaUrl.doesNotContain=" + UPDATED_PORTADA_URL, "portadaUrl.doesNotContain=" + DEFAULT_PORTADA_URL);
    }

    @Test
    @Transactional
    void getAllObrasByAutorIsEqualToSomething() throws Exception {
        Autor autor;
        if (TestUtil.findAll(em, Autor.class).isEmpty()) {
            obraRepository.saveAndFlush(obra);
            autor = AutorResourceIT.createEntity();
        } else {
            autor = TestUtil.findAll(em, Autor.class).get(0);
        }
        em.persist(autor);
        em.flush();
        obra.addAutor(autor);
        obraRepository.saveAndFlush(obra);
        Long autorId = autor.getId();
        // Get all the obraList where autor equals to autorId
        defaultObraShouldBeFound("autorId.equals=" + autorId);

        // Get all the obraList where autor equals to (autorId + 1)
        defaultObraShouldNotBeFound("autorId.equals=" + (autorId + 1));
    }

    private void defaultObraFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultObraShouldBeFound(shouldBeFound);
        defaultObraShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultObraShouldBeFound(String filter) throws Exception {
        restObraMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(obra.getId().intValue())))
            .andExpect(jsonPath("$.[*].titulo").value(hasItem(DEFAULT_TITULO)))
            .andExpect(jsonPath("$.[*].tituloNormalizado").value(hasItem(DEFAULT_TITULO_NORMALIZADO)))
            .andExpect(jsonPath("$.[*].anioOriginal").value(hasItem(DEFAULT_ANIO_ORIGINAL)))
            .andExpect(jsonPath("$.[*].sinopsis").value(hasItem(DEFAULT_SINOPSIS)))
            .andExpect(jsonPath("$.[*].portadaUrl").value(hasItem(DEFAULT_PORTADA_URL)));

        // Check, that the count call also returns 1
        restObraMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultObraShouldNotBeFound(String filter) throws Exception {
        restObraMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restObraMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingObra() throws Exception {
        // Get the obra
        restObraMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingObra() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the obra
        Obra updatedObra = obraRepository.findById(obra.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedObra are not directly saved in db
        em.detach(updatedObra);
        updatedObra
            .titulo(UPDATED_TITULO)
            .tituloNormalizado(UPDATED_TITULO_NORMALIZADO)
            .anioOriginal(UPDATED_ANIO_ORIGINAL)
            .sinopsis(UPDATED_SINOPSIS)
            .portadaUrl(UPDATED_PORTADA_URL);
        ObraDTO obraDTO = obraMapper.toDto(updatedObra);

        restObraMockMvc
            .perform(put(ENTITY_API_URL_ID, obraDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(obraDTO)))
            .andExpect(status().isOk());

        // Validate the Obra in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedObraToMatchAllProperties(updatedObra);
    }

    @Test
    @Transactional
    void putNonExistingObra() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        obra.setId(longCount.incrementAndGet());

        // Create the Obra
        ObraDTO obraDTO = obraMapper.toDto(obra);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restObraMockMvc
            .perform(put(ENTITY_API_URL_ID, obraDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(obraDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Obra in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchObra() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        obra.setId(longCount.incrementAndGet());

        // Create the Obra
        ObraDTO obraDTO = obraMapper.toDto(obra);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restObraMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(obraDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Obra in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamObra() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        obra.setId(longCount.incrementAndGet());

        // Create the Obra
        ObraDTO obraDTO = obraMapper.toDto(obra);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restObraMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(obraDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Obra in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateObraWithPatch() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the obra using partial update
        Obra partialUpdatedObra = new Obra();
        partialUpdatedObra.setId(obra.getId());

        partialUpdatedObra.titulo(UPDATED_TITULO).anioOriginal(UPDATED_ANIO_ORIGINAL).portadaUrl(UPDATED_PORTADA_URL);

        restObraMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedObra.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedObra))
            )
            .andExpect(status().isOk());

        // Validate the Obra in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertObraUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedObra, obra), getPersistedObra(obra));
    }

    @Test
    @Transactional
    void fullUpdateObraWithPatch() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the obra using partial update
        Obra partialUpdatedObra = new Obra();
        partialUpdatedObra.setId(obra.getId());

        partialUpdatedObra
            .titulo(UPDATED_TITULO)
            .tituloNormalizado(UPDATED_TITULO_NORMALIZADO)
            .anioOriginal(UPDATED_ANIO_ORIGINAL)
            .sinopsis(UPDATED_SINOPSIS)
            .portadaUrl(UPDATED_PORTADA_URL);

        restObraMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedObra.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedObra))
            )
            .andExpect(status().isOk());

        // Validate the Obra in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertObraUpdatableFieldsEquals(partialUpdatedObra, getPersistedObra(partialUpdatedObra));
    }

    @Test
    @Transactional
    void patchNonExistingObra() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        obra.setId(longCount.incrementAndGet());

        // Create the Obra
        ObraDTO obraDTO = obraMapper.toDto(obra);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restObraMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, obraDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(obraDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Obra in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchObra() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        obra.setId(longCount.incrementAndGet());

        // Create the Obra
        ObraDTO obraDTO = obraMapper.toDto(obra);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restObraMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(obraDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Obra in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamObra() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        obra.setId(longCount.incrementAndGet());

        // Create the Obra
        ObraDTO obraDTO = obraMapper.toDto(obra);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restObraMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(obraDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Obra in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteObra() throws Exception {
        // Initialize the database
        insertedObra = obraRepository.saveAndFlush(obra);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the obra
        restObraMockMvc
            .perform(delete(ENTITY_API_URL_ID, obra.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return obraRepository.count();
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

    protected Obra getPersistedObra(Obra obra) {
        return obraRepository.findById(obra.getId()).orElseThrow();
    }

    protected void assertPersistedObraToMatchAllProperties(Obra expectedObra) {
        assertObraAllPropertiesEquals(expectedObra, getPersistedObra(expectedObra));
    }

    protected void assertPersistedObraToMatchUpdatableProperties(Obra expectedObra) {
        assertObraAllUpdatablePropertiesEquals(expectedObra, getPersistedObra(expectedObra));
    }
}
