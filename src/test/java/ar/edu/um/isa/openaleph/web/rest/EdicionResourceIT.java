package ar.edu.um.isa.openaleph.web.rest;

import static ar.edu.um.isa.openaleph.domain.EdicionAsserts.*;
import static ar.edu.um.isa.openaleph.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ar.edu.um.isa.openaleph.IntegrationTest;
import ar.edu.um.isa.openaleph.domain.Edicion;
import ar.edu.um.isa.openaleph.domain.Fuente;
import ar.edu.um.isa.openaleph.domain.Obra;
import ar.edu.um.isa.openaleph.domain.enumeration.FormatoLectura;
import ar.edu.um.isa.openaleph.domain.enumeration.Idioma;
import ar.edu.um.isa.openaleph.repository.EdicionRepository;
import ar.edu.um.isa.openaleph.service.EdicionService;
import ar.edu.um.isa.openaleph.service.dto.EdicionDTO;
import ar.edu.um.isa.openaleph.service.mapper.EdicionMapper;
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
 * Integration tests for the {@link EdicionResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class EdicionResourceIT {

    private static final String DEFAULT_ISBN = "AAAAAAAAAA";
    private static final String UPDATED_ISBN = "BBBBBBBBBB";

    private static final String DEFAULT_EDITORIAL = "AAAAAAAAAA";
    private static final String UPDATED_EDITORIAL = "BBBBBBBBBB";

    private static final Integer DEFAULT_ANIO_EDICION = -3000;
    private static final Integer UPDATED_ANIO_EDICION = -2999;
    private static final Integer SMALLER_ANIO_EDICION = -3000 - 1;

    private static final Integer DEFAULT_PAGINAS = 1;
    private static final Integer UPDATED_PAGINAS = 2;
    private static final Integer SMALLER_PAGINAS = 1 - 1;

    private static final Idioma DEFAULT_IDIOMA = Idioma.ES;
    private static final Idioma UPDATED_IDIOMA = Idioma.EN;

    private static final String DEFAULT_ID_REMOTO = "AAAAAAAAAA";
    private static final String UPDATED_ID_REMOTO = "BBBBBBBBBB";

    private static final String DEFAULT_ENLACE_LECTURA = "AAAAAAAAAA";
    private static final String UPDATED_ENLACE_LECTURA = "BBBBBBBBBB";

    private static final FormatoLectura DEFAULT_FORMATO_LECTURA = FormatoLectura.PDF;
    private static final FormatoLectura UPDATED_FORMATO_LECTURA = FormatoLectura.EPUB;

    private static final String ENTITY_API_URL = "/api/edicions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EdicionRepository edicionRepository;

    @Mock
    private EdicionRepository edicionRepositoryMock;

    @Autowired
    private EdicionMapper edicionMapper;

    @Mock
    private EdicionService edicionServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restEdicionMockMvc;

    private Edicion edicion;

    private Edicion insertedEdicion;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Edicion createEntity(EntityManager em) {
        Edicion edicion = new Edicion()
            .isbn(DEFAULT_ISBN)
            .editorial(DEFAULT_EDITORIAL)
            .anioEdicion(DEFAULT_ANIO_EDICION)
            .paginas(DEFAULT_PAGINAS)
            .idioma(DEFAULT_IDIOMA)
            .idRemoto(DEFAULT_ID_REMOTO)
            .enlaceLectura(DEFAULT_ENLACE_LECTURA)
            .formatoLectura(DEFAULT_FORMATO_LECTURA);
        // Add required entity
        Obra obra;
        if (TestUtil.findAll(em, Obra.class).isEmpty()) {
            obra = ObraResourceIT.createEntity();
            em.persist(obra);
            em.flush();
        } else {
            obra = TestUtil.findAll(em, Obra.class).get(0);
        }
        edicion.setObra(obra);
        // Add required entity
        Fuente fuente;
        if (TestUtil.findAll(em, Fuente.class).isEmpty()) {
            fuente = FuenteResourceIT.createEntity();
            em.persist(fuente);
            em.flush();
        } else {
            fuente = TestUtil.findAll(em, Fuente.class).get(0);
        }
        edicion.setFuente(fuente);
        return edicion;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Edicion createUpdatedEntity(EntityManager em) {
        Edicion updatedEdicion = new Edicion()
            .isbn(UPDATED_ISBN)
            .editorial(UPDATED_EDITORIAL)
            .anioEdicion(UPDATED_ANIO_EDICION)
            .paginas(UPDATED_PAGINAS)
            .idioma(UPDATED_IDIOMA)
            .idRemoto(UPDATED_ID_REMOTO)
            .enlaceLectura(UPDATED_ENLACE_LECTURA)
            .formatoLectura(UPDATED_FORMATO_LECTURA);
        // Add required entity
        Obra obra;
        if (TestUtil.findAll(em, Obra.class).isEmpty()) {
            obra = ObraResourceIT.createUpdatedEntity();
            em.persist(obra);
            em.flush();
        } else {
            obra = TestUtil.findAll(em, Obra.class).get(0);
        }
        updatedEdicion.setObra(obra);
        // Add required entity
        Fuente fuente;
        if (TestUtil.findAll(em, Fuente.class).isEmpty()) {
            fuente = FuenteResourceIT.createUpdatedEntity();
            em.persist(fuente);
            em.flush();
        } else {
            fuente = TestUtil.findAll(em, Fuente.class).get(0);
        }
        updatedEdicion.setFuente(fuente);
        return updatedEdicion;
    }

    @BeforeEach
    void initTest() {
        edicion = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedEdicion != null) {
            edicionRepository.delete(insertedEdicion);
            insertedEdicion = null;
        }
    }

    @Test
    @Transactional
    void createEdicion() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Edicion
        EdicionDTO edicionDTO = edicionMapper.toDto(edicion);
        var returnedEdicionDTO = om.readValue(
            restEdicionMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(edicionDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            EdicionDTO.class
        );

        // Validate the Edicion in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedEdicion = edicionMapper.toEntity(returnedEdicionDTO);
        assertEdicionUpdatableFieldsEquals(returnedEdicion, getPersistedEdicion(returnedEdicion));

        insertedEdicion = returnedEdicion;
    }

    @Test
    @Transactional
    void createEdicionWithExistingId() throws Exception {
        // Create the Edicion with an existing ID
        edicion.setId(1L);
        EdicionDTO edicionDTO = edicionMapper.toDto(edicion);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restEdicionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(edicionDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Edicion in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkIdiomaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        edicion.setIdioma(null);

        // Create the Edicion, which fails.
        EdicionDTO edicionDTO = edicionMapper.toDto(edicion);

        restEdicionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(edicionDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllEdicions() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList
        restEdicionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(edicion.getId().intValue())))
            .andExpect(jsonPath("$.[*].isbn").value(hasItem(DEFAULT_ISBN)))
            .andExpect(jsonPath("$.[*].editorial").value(hasItem(DEFAULT_EDITORIAL)))
            .andExpect(jsonPath("$.[*].anioEdicion").value(hasItem(DEFAULT_ANIO_EDICION)))
            .andExpect(jsonPath("$.[*].paginas").value(hasItem(DEFAULT_PAGINAS)))
            .andExpect(jsonPath("$.[*].idioma").value(hasItem(DEFAULT_IDIOMA.toString())))
            .andExpect(jsonPath("$.[*].idRemoto").value(hasItem(DEFAULT_ID_REMOTO)))
            .andExpect(jsonPath("$.[*].enlaceLectura").value(hasItem(DEFAULT_ENLACE_LECTURA)))
            .andExpect(jsonPath("$.[*].formatoLectura").value(hasItem(DEFAULT_FORMATO_LECTURA.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllEdicionsWithEagerRelationshipsIsEnabled() throws Exception {
        when(edicionServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restEdicionMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(edicionServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllEdicionsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(edicionServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restEdicionMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(edicionRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getEdicion() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get the edicion
        restEdicionMockMvc
            .perform(get(ENTITY_API_URL_ID, edicion.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(edicion.getId().intValue()))
            .andExpect(jsonPath("$.isbn").value(DEFAULT_ISBN))
            .andExpect(jsonPath("$.editorial").value(DEFAULT_EDITORIAL))
            .andExpect(jsonPath("$.anioEdicion").value(DEFAULT_ANIO_EDICION))
            .andExpect(jsonPath("$.paginas").value(DEFAULT_PAGINAS))
            .andExpect(jsonPath("$.idioma").value(DEFAULT_IDIOMA.toString()))
            .andExpect(jsonPath("$.idRemoto").value(DEFAULT_ID_REMOTO))
            .andExpect(jsonPath("$.enlaceLectura").value(DEFAULT_ENLACE_LECTURA))
            .andExpect(jsonPath("$.formatoLectura").value(DEFAULT_FORMATO_LECTURA.toString()));
    }

    @Test
    @Transactional
    void getEdicionsByIdFiltering() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        Long id = edicion.getId();

        defaultEdicionFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultEdicionFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultEdicionFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllEdicionsByIsbnIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where isbn equals to
        defaultEdicionFiltering("isbn.equals=" + DEFAULT_ISBN, "isbn.equals=" + UPDATED_ISBN);
    }

    @Test
    @Transactional
    void getAllEdicionsByIsbnIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where isbn in
        defaultEdicionFiltering("isbn.in=" + DEFAULT_ISBN + "," + UPDATED_ISBN, "isbn.in=" + UPDATED_ISBN);
    }

    @Test
    @Transactional
    void getAllEdicionsByIsbnIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where isbn is not null
        defaultEdicionFiltering("isbn.specified=true", "isbn.specified=false");
    }

    @Test
    @Transactional
    void getAllEdicionsByIsbnContainsSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where isbn contains
        defaultEdicionFiltering("isbn.contains=" + DEFAULT_ISBN, "isbn.contains=" + UPDATED_ISBN);
    }

    @Test
    @Transactional
    void getAllEdicionsByIsbnNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where isbn does not contain
        defaultEdicionFiltering("isbn.doesNotContain=" + UPDATED_ISBN, "isbn.doesNotContain=" + DEFAULT_ISBN);
    }

    @Test
    @Transactional
    void getAllEdicionsByEditorialIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where editorial equals to
        defaultEdicionFiltering("editorial.equals=" + DEFAULT_EDITORIAL, "editorial.equals=" + UPDATED_EDITORIAL);
    }

    @Test
    @Transactional
    void getAllEdicionsByEditorialIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where editorial in
        defaultEdicionFiltering("editorial.in=" + DEFAULT_EDITORIAL + "," + UPDATED_EDITORIAL, "editorial.in=" + UPDATED_EDITORIAL);
    }

    @Test
    @Transactional
    void getAllEdicionsByEditorialIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where editorial is not null
        defaultEdicionFiltering("editorial.specified=true", "editorial.specified=false");
    }

    @Test
    @Transactional
    void getAllEdicionsByEditorialContainsSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where editorial contains
        defaultEdicionFiltering("editorial.contains=" + DEFAULT_EDITORIAL, "editorial.contains=" + UPDATED_EDITORIAL);
    }

    @Test
    @Transactional
    void getAllEdicionsByEditorialNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where editorial does not contain
        defaultEdicionFiltering("editorial.doesNotContain=" + UPDATED_EDITORIAL, "editorial.doesNotContain=" + DEFAULT_EDITORIAL);
    }

    @Test
    @Transactional
    void getAllEdicionsByAnioEdicionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where anioEdicion equals to
        defaultEdicionFiltering("anioEdicion.equals=" + DEFAULT_ANIO_EDICION, "anioEdicion.equals=" + UPDATED_ANIO_EDICION);
    }

    @Test
    @Transactional
    void getAllEdicionsByAnioEdicionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where anioEdicion in
        defaultEdicionFiltering(
            "anioEdicion.in=" + DEFAULT_ANIO_EDICION + "," + UPDATED_ANIO_EDICION,
            "anioEdicion.in=" + UPDATED_ANIO_EDICION
        );
    }

    @Test
    @Transactional
    void getAllEdicionsByAnioEdicionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where anioEdicion is not null
        defaultEdicionFiltering("anioEdicion.specified=true", "anioEdicion.specified=false");
    }

    @Test
    @Transactional
    void getAllEdicionsByAnioEdicionIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where anioEdicion is greater than or equal to
        defaultEdicionFiltering(
            "anioEdicion.greaterThanOrEqual=" + DEFAULT_ANIO_EDICION,
            "anioEdicion.greaterThanOrEqual=" + (DEFAULT_ANIO_EDICION + 1)
        );
    }

    @Test
    @Transactional
    void getAllEdicionsByAnioEdicionIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where anioEdicion is less than or equal to
        defaultEdicionFiltering(
            "anioEdicion.lessThanOrEqual=" + DEFAULT_ANIO_EDICION,
            "anioEdicion.lessThanOrEqual=" + SMALLER_ANIO_EDICION
        );
    }

    @Test
    @Transactional
    void getAllEdicionsByAnioEdicionIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where anioEdicion is less than
        defaultEdicionFiltering("anioEdicion.lessThan=" + (DEFAULT_ANIO_EDICION + 1), "anioEdicion.lessThan=" + DEFAULT_ANIO_EDICION);
    }

    @Test
    @Transactional
    void getAllEdicionsByAnioEdicionIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where anioEdicion is greater than
        defaultEdicionFiltering("anioEdicion.greaterThan=" + SMALLER_ANIO_EDICION, "anioEdicion.greaterThan=" + DEFAULT_ANIO_EDICION);
    }

    @Test
    @Transactional
    void getAllEdicionsByPaginasIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where paginas equals to
        defaultEdicionFiltering("paginas.equals=" + DEFAULT_PAGINAS, "paginas.equals=" + UPDATED_PAGINAS);
    }

    @Test
    @Transactional
    void getAllEdicionsByPaginasIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where paginas in
        defaultEdicionFiltering("paginas.in=" + DEFAULT_PAGINAS + "," + UPDATED_PAGINAS, "paginas.in=" + UPDATED_PAGINAS);
    }

    @Test
    @Transactional
    void getAllEdicionsByPaginasIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where paginas is not null
        defaultEdicionFiltering("paginas.specified=true", "paginas.specified=false");
    }

    @Test
    @Transactional
    void getAllEdicionsByPaginasIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where paginas is greater than or equal to
        defaultEdicionFiltering("paginas.greaterThanOrEqual=" + DEFAULT_PAGINAS, "paginas.greaterThanOrEqual=" + (DEFAULT_PAGINAS + 1));
    }

    @Test
    @Transactional
    void getAllEdicionsByPaginasIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where paginas is less than or equal to
        defaultEdicionFiltering("paginas.lessThanOrEqual=" + DEFAULT_PAGINAS, "paginas.lessThanOrEqual=" + SMALLER_PAGINAS);
    }

    @Test
    @Transactional
    void getAllEdicionsByPaginasIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where paginas is less than
        defaultEdicionFiltering("paginas.lessThan=" + (DEFAULT_PAGINAS + 1), "paginas.lessThan=" + DEFAULT_PAGINAS);
    }

    @Test
    @Transactional
    void getAllEdicionsByPaginasIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where paginas is greater than
        defaultEdicionFiltering("paginas.greaterThan=" + SMALLER_PAGINAS, "paginas.greaterThan=" + DEFAULT_PAGINAS);
    }

    @Test
    @Transactional
    void getAllEdicionsByIdiomaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where idioma equals to
        defaultEdicionFiltering("idioma.equals=" + DEFAULT_IDIOMA, "idioma.equals=" + UPDATED_IDIOMA);
    }

    @Test
    @Transactional
    void getAllEdicionsByIdiomaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where idioma in
        defaultEdicionFiltering("idioma.in=" + DEFAULT_IDIOMA + "," + UPDATED_IDIOMA, "idioma.in=" + UPDATED_IDIOMA);
    }

    @Test
    @Transactional
    void getAllEdicionsByIdiomaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where idioma is not null
        defaultEdicionFiltering("idioma.specified=true", "idioma.specified=false");
    }

    @Test
    @Transactional
    void getAllEdicionsByIdRemotoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where idRemoto equals to
        defaultEdicionFiltering("idRemoto.equals=" + DEFAULT_ID_REMOTO, "idRemoto.equals=" + UPDATED_ID_REMOTO);
    }

    @Test
    @Transactional
    void getAllEdicionsByIdRemotoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where idRemoto in
        defaultEdicionFiltering("idRemoto.in=" + DEFAULT_ID_REMOTO + "," + UPDATED_ID_REMOTO, "idRemoto.in=" + UPDATED_ID_REMOTO);
    }

    @Test
    @Transactional
    void getAllEdicionsByIdRemotoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where idRemoto is not null
        defaultEdicionFiltering("idRemoto.specified=true", "idRemoto.specified=false");
    }

    @Test
    @Transactional
    void getAllEdicionsByIdRemotoContainsSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where idRemoto contains
        defaultEdicionFiltering("idRemoto.contains=" + DEFAULT_ID_REMOTO, "idRemoto.contains=" + UPDATED_ID_REMOTO);
    }

    @Test
    @Transactional
    void getAllEdicionsByIdRemotoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where idRemoto does not contain
        defaultEdicionFiltering("idRemoto.doesNotContain=" + UPDATED_ID_REMOTO, "idRemoto.doesNotContain=" + DEFAULT_ID_REMOTO);
    }

    @Test
    @Transactional
    void getAllEdicionsByEnlaceLecturaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where enlaceLectura equals to
        defaultEdicionFiltering("enlaceLectura.equals=" + DEFAULT_ENLACE_LECTURA, "enlaceLectura.equals=" + UPDATED_ENLACE_LECTURA);
    }

    @Test
    @Transactional
    void getAllEdicionsByEnlaceLecturaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where enlaceLectura in
        defaultEdicionFiltering(
            "enlaceLectura.in=" + DEFAULT_ENLACE_LECTURA + "," + UPDATED_ENLACE_LECTURA,
            "enlaceLectura.in=" + UPDATED_ENLACE_LECTURA
        );
    }

    @Test
    @Transactional
    void getAllEdicionsByEnlaceLecturaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where enlaceLectura is not null
        defaultEdicionFiltering("enlaceLectura.specified=true", "enlaceLectura.specified=false");
    }

    @Test
    @Transactional
    void getAllEdicionsByEnlaceLecturaContainsSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where enlaceLectura contains
        defaultEdicionFiltering("enlaceLectura.contains=" + DEFAULT_ENLACE_LECTURA, "enlaceLectura.contains=" + UPDATED_ENLACE_LECTURA);
    }

    @Test
    @Transactional
    void getAllEdicionsByEnlaceLecturaNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where enlaceLectura does not contain
        defaultEdicionFiltering(
            "enlaceLectura.doesNotContain=" + UPDATED_ENLACE_LECTURA,
            "enlaceLectura.doesNotContain=" + DEFAULT_ENLACE_LECTURA
        );
    }

    @Test
    @Transactional
    void getAllEdicionsByFormatoLecturaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where formatoLectura equals to
        defaultEdicionFiltering("formatoLectura.equals=" + DEFAULT_FORMATO_LECTURA, "formatoLectura.equals=" + UPDATED_FORMATO_LECTURA);
    }

    @Test
    @Transactional
    void getAllEdicionsByFormatoLecturaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where formatoLectura in
        defaultEdicionFiltering(
            "formatoLectura.in=" + DEFAULT_FORMATO_LECTURA + "," + UPDATED_FORMATO_LECTURA,
            "formatoLectura.in=" + UPDATED_FORMATO_LECTURA
        );
    }

    @Test
    @Transactional
    void getAllEdicionsByFormatoLecturaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        // Get all the edicionList where formatoLectura is not null
        defaultEdicionFiltering("formatoLectura.specified=true", "formatoLectura.specified=false");
    }

    @Test
    @Transactional
    void getAllEdicionsByObraIsEqualToSomething() throws Exception {
        Obra obra;
        if (TestUtil.findAll(em, Obra.class).isEmpty()) {
            edicionRepository.saveAndFlush(edicion);
            obra = ObraResourceIT.createEntity();
        } else {
            obra = TestUtil.findAll(em, Obra.class).get(0);
        }
        em.persist(obra);
        em.flush();
        edicion.setObra(obra);
        edicionRepository.saveAndFlush(edicion);
        Long obraId = obra.getId();
        // Get all the edicionList where obra equals to obraId
        defaultEdicionShouldBeFound("obraId.equals=" + obraId);

        // Get all the edicionList where obra equals to (obraId + 1)
        defaultEdicionShouldNotBeFound("obraId.equals=" + (obraId + 1));
    }

    @Test
    @Transactional
    void getAllEdicionsByFuenteIsEqualToSomething() throws Exception {
        Fuente fuente;
        if (TestUtil.findAll(em, Fuente.class).isEmpty()) {
            edicionRepository.saveAndFlush(edicion);
            fuente = FuenteResourceIT.createEntity();
        } else {
            fuente = TestUtil.findAll(em, Fuente.class).get(0);
        }
        em.persist(fuente);
        em.flush();
        edicion.setFuente(fuente);
        edicionRepository.saveAndFlush(edicion);
        Long fuenteId = fuente.getId();
        // Get all the edicionList where fuente equals to fuenteId
        defaultEdicionShouldBeFound("fuenteId.equals=" + fuenteId);

        // Get all the edicionList where fuente equals to (fuenteId + 1)
        defaultEdicionShouldNotBeFound("fuenteId.equals=" + (fuenteId + 1));
    }

    private void defaultEdicionFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultEdicionShouldBeFound(shouldBeFound);
        defaultEdicionShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultEdicionShouldBeFound(String filter) throws Exception {
        restEdicionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(edicion.getId().intValue())))
            .andExpect(jsonPath("$.[*].isbn").value(hasItem(DEFAULT_ISBN)))
            .andExpect(jsonPath("$.[*].editorial").value(hasItem(DEFAULT_EDITORIAL)))
            .andExpect(jsonPath("$.[*].anioEdicion").value(hasItem(DEFAULT_ANIO_EDICION)))
            .andExpect(jsonPath("$.[*].paginas").value(hasItem(DEFAULT_PAGINAS)))
            .andExpect(jsonPath("$.[*].idioma").value(hasItem(DEFAULT_IDIOMA.toString())))
            .andExpect(jsonPath("$.[*].idRemoto").value(hasItem(DEFAULT_ID_REMOTO)))
            .andExpect(jsonPath("$.[*].enlaceLectura").value(hasItem(DEFAULT_ENLACE_LECTURA)))
            .andExpect(jsonPath("$.[*].formatoLectura").value(hasItem(DEFAULT_FORMATO_LECTURA.toString())));

        // Check, that the count call also returns 1
        restEdicionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultEdicionShouldNotBeFound(String filter) throws Exception {
        restEdicionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restEdicionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingEdicion() throws Exception {
        // Get the edicion
        restEdicionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingEdicion() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the edicion
        Edicion updatedEdicion = edicionRepository.findById(edicion.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedEdicion are not directly saved in db
        em.detach(updatedEdicion);
        updatedEdicion
            .isbn(UPDATED_ISBN)
            .editorial(UPDATED_EDITORIAL)
            .anioEdicion(UPDATED_ANIO_EDICION)
            .paginas(UPDATED_PAGINAS)
            .idioma(UPDATED_IDIOMA)
            .idRemoto(UPDATED_ID_REMOTO)
            .enlaceLectura(UPDATED_ENLACE_LECTURA)
            .formatoLectura(UPDATED_FORMATO_LECTURA);
        EdicionDTO edicionDTO = edicionMapper.toDto(updatedEdicion);

        restEdicionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, edicionDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(edicionDTO))
            )
            .andExpect(status().isOk());

        // Validate the Edicion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEdicionToMatchAllProperties(updatedEdicion);
    }

    @Test
    @Transactional
    void putNonExistingEdicion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        edicion.setId(longCount.incrementAndGet());

        // Create the Edicion
        EdicionDTO edicionDTO = edicionMapper.toDto(edicion);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEdicionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, edicionDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(edicionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Edicion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchEdicion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        edicion.setId(longCount.incrementAndGet());

        // Create the Edicion
        EdicionDTO edicionDTO = edicionMapper.toDto(edicion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEdicionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(edicionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Edicion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamEdicion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        edicion.setId(longCount.incrementAndGet());

        // Create the Edicion
        EdicionDTO edicionDTO = edicionMapper.toDto(edicion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEdicionMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(edicionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Edicion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateEdicionWithPatch() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the edicion using partial update
        Edicion partialUpdatedEdicion = new Edicion();
        partialUpdatedEdicion.setId(edicion.getId());

        partialUpdatedEdicion.anioEdicion(UPDATED_ANIO_EDICION).paginas(UPDATED_PAGINAS).enlaceLectura(UPDATED_ENLACE_LECTURA);

        restEdicionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEdicion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEdicion))
            )
            .andExpect(status().isOk());

        // Validate the Edicion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEdicionUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedEdicion, edicion), getPersistedEdicion(edicion));
    }

    @Test
    @Transactional
    void fullUpdateEdicionWithPatch() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the edicion using partial update
        Edicion partialUpdatedEdicion = new Edicion();
        partialUpdatedEdicion.setId(edicion.getId());

        partialUpdatedEdicion
            .isbn(UPDATED_ISBN)
            .editorial(UPDATED_EDITORIAL)
            .anioEdicion(UPDATED_ANIO_EDICION)
            .paginas(UPDATED_PAGINAS)
            .idioma(UPDATED_IDIOMA)
            .idRemoto(UPDATED_ID_REMOTO)
            .enlaceLectura(UPDATED_ENLACE_LECTURA)
            .formatoLectura(UPDATED_FORMATO_LECTURA);

        restEdicionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEdicion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEdicion))
            )
            .andExpect(status().isOk());

        // Validate the Edicion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEdicionUpdatableFieldsEquals(partialUpdatedEdicion, getPersistedEdicion(partialUpdatedEdicion));
    }

    @Test
    @Transactional
    void patchNonExistingEdicion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        edicion.setId(longCount.incrementAndGet());

        // Create the Edicion
        EdicionDTO edicionDTO = edicionMapper.toDto(edicion);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEdicionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, edicionDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(edicionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Edicion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchEdicion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        edicion.setId(longCount.incrementAndGet());

        // Create the Edicion
        EdicionDTO edicionDTO = edicionMapper.toDto(edicion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEdicionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(edicionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Edicion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamEdicion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        edicion.setId(longCount.incrementAndGet());

        // Create the Edicion
        EdicionDTO edicionDTO = edicionMapper.toDto(edicion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEdicionMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(edicionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Edicion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteEdicion() throws Exception {
        // Initialize the database
        insertedEdicion = edicionRepository.saveAndFlush(edicion);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the edicion
        restEdicionMockMvc
            .perform(delete(ENTITY_API_URL_ID, edicion.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return edicionRepository.count();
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

    protected Edicion getPersistedEdicion(Edicion edicion) {
        return edicionRepository.findById(edicion.getId()).orElseThrow();
    }

    protected void assertPersistedEdicionToMatchAllProperties(Edicion expectedEdicion) {
        assertEdicionAllPropertiesEquals(expectedEdicion, getPersistedEdicion(expectedEdicion));
    }

    protected void assertPersistedEdicionToMatchUpdatableProperties(Edicion expectedEdicion) {
        assertEdicionAllUpdatablePropertiesEquals(expectedEdicion, getPersistedEdicion(expectedEdicion));
    }
}
