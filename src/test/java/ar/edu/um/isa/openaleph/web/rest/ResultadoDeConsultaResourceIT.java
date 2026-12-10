package ar.edu.um.isa.openaleph.web.rest;

import static ar.edu.um.isa.openaleph.domain.ResultadoDeConsultaAsserts.*;
import static ar.edu.um.isa.openaleph.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ar.edu.um.isa.openaleph.IntegrationTest;
import ar.edu.um.isa.openaleph.domain.Consulta;
import ar.edu.um.isa.openaleph.domain.Fuente;
import ar.edu.um.isa.openaleph.domain.Obra;
import ar.edu.um.isa.openaleph.domain.ResultadoDeConsulta;
import ar.edu.um.isa.openaleph.repository.ResultadoDeConsultaRepository;
import ar.edu.um.isa.openaleph.service.ResultadoDeConsultaService;
import ar.edu.um.isa.openaleph.service.dto.ResultadoDeConsultaDTO;
import ar.edu.um.isa.openaleph.service.mapper.ResultadoDeConsultaMapper;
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
 * Integration tests for the {@link ResultadoDeConsultaResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ResultadoDeConsultaResourceIT {

    private static final String DEFAULT_ID_REMOTO = "AAAAAAAAAA";
    private static final String UPDATED_ID_REMOTO = "BBBBBBBBBB";

    private static final String DEFAULT_TITULO_CRUDO = "AAAAAAAAAA";
    private static final String UPDATED_TITULO_CRUDO = "BBBBBBBBBB";

    private static final String DEFAULT_AUTOR_CRUDO = "AAAAAAAAAA";
    private static final String UPDATED_AUTOR_CRUDO = "BBBBBBBBBB";

    private static final Integer DEFAULT_ANIO_CRUDO = 1;
    private static final Integer UPDATED_ANIO_CRUDO = 2;
    private static final Integer SMALLER_ANIO_CRUDO = 1 - 1;

    private static final Double DEFAULT_PUNTAJE = 0D;
    private static final Double UPDATED_PUNTAJE = 1D;
    private static final Double SMALLER_PUNTAJE = 0D - 1D;

    private static final String ENTITY_API_URL = "/api/resultado-de-consultas";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ResultadoDeConsultaRepository resultadoDeConsultaRepository;

    @Mock
    private ResultadoDeConsultaRepository resultadoDeConsultaRepositoryMock;

    @Autowired
    private ResultadoDeConsultaMapper resultadoDeConsultaMapper;

    @Mock
    private ResultadoDeConsultaService resultadoDeConsultaServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restResultadoDeConsultaMockMvc;

    private ResultadoDeConsulta resultadoDeConsulta;

    private ResultadoDeConsulta insertedResultadoDeConsulta;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ResultadoDeConsulta createEntity(EntityManager em) {
        ResultadoDeConsulta resultadoDeConsulta = new ResultadoDeConsulta()
            .idRemoto(DEFAULT_ID_REMOTO)
            .tituloCrudo(DEFAULT_TITULO_CRUDO)
            .autorCrudo(DEFAULT_AUTOR_CRUDO)
            .anioCrudo(DEFAULT_ANIO_CRUDO)
            .puntaje(DEFAULT_PUNTAJE);
        // Add required entity
        Consulta consulta;
        if (TestUtil.findAll(em, Consulta.class).isEmpty()) {
            consulta = ConsultaResourceIT.createEntity();
            em.persist(consulta);
            em.flush();
        } else {
            consulta = TestUtil.findAll(em, Consulta.class).get(0);
        }
        resultadoDeConsulta.setConsulta(consulta);
        // Add required entity
        Fuente fuente;
        if (TestUtil.findAll(em, Fuente.class).isEmpty()) {
            fuente = FuenteResourceIT.createEntity();
            em.persist(fuente);
            em.flush();
        } else {
            fuente = TestUtil.findAll(em, Fuente.class).get(0);
        }
        resultadoDeConsulta.setFuente(fuente);
        return resultadoDeConsulta;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ResultadoDeConsulta createUpdatedEntity(EntityManager em) {
        ResultadoDeConsulta updatedResultadoDeConsulta = new ResultadoDeConsulta()
            .idRemoto(UPDATED_ID_REMOTO)
            .tituloCrudo(UPDATED_TITULO_CRUDO)
            .autorCrudo(UPDATED_AUTOR_CRUDO)
            .anioCrudo(UPDATED_ANIO_CRUDO)
            .puntaje(UPDATED_PUNTAJE);
        // Add required entity
        Consulta consulta;
        if (TestUtil.findAll(em, Consulta.class).isEmpty()) {
            consulta = ConsultaResourceIT.createUpdatedEntity();
            em.persist(consulta);
            em.flush();
        } else {
            consulta = TestUtil.findAll(em, Consulta.class).get(0);
        }
        updatedResultadoDeConsulta.setConsulta(consulta);
        // Add required entity
        Fuente fuente;
        if (TestUtil.findAll(em, Fuente.class).isEmpty()) {
            fuente = FuenteResourceIT.createUpdatedEntity();
            em.persist(fuente);
            em.flush();
        } else {
            fuente = TestUtil.findAll(em, Fuente.class).get(0);
        }
        updatedResultadoDeConsulta.setFuente(fuente);
        return updatedResultadoDeConsulta;
    }

    @BeforeEach
    void initTest() {
        resultadoDeConsulta = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedResultadoDeConsulta != null) {
            resultadoDeConsultaRepository.delete(insertedResultadoDeConsulta);
            insertedResultadoDeConsulta = null;
        }
    }

    @Test
    @Transactional
    void createResultadoDeConsulta() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ResultadoDeConsulta
        ResultadoDeConsultaDTO resultadoDeConsultaDTO = resultadoDeConsultaMapper.toDto(resultadoDeConsulta);
        var returnedResultadoDeConsultaDTO = om.readValue(
            restResultadoDeConsultaMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(resultadoDeConsultaDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ResultadoDeConsultaDTO.class
        );

        // Validate the ResultadoDeConsulta in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedResultadoDeConsulta = resultadoDeConsultaMapper.toEntity(returnedResultadoDeConsultaDTO);
        assertResultadoDeConsultaUpdatableFieldsEquals(
            returnedResultadoDeConsulta,
            getPersistedResultadoDeConsulta(returnedResultadoDeConsulta)
        );

        insertedResultadoDeConsulta = returnedResultadoDeConsulta;
    }

    @Test
    @Transactional
    void createResultadoDeConsultaWithExistingId() throws Exception {
        // Create the ResultadoDeConsulta with an existing ID
        resultadoDeConsulta.setId(1L);
        ResultadoDeConsultaDTO resultadoDeConsultaDTO = resultadoDeConsultaMapper.toDto(resultadoDeConsulta);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restResultadoDeConsultaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(resultadoDeConsultaDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ResultadoDeConsulta in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkIdRemotoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        resultadoDeConsulta.setIdRemoto(null);

        // Create the ResultadoDeConsulta, which fails.
        ResultadoDeConsultaDTO resultadoDeConsultaDTO = resultadoDeConsultaMapper.toDto(resultadoDeConsulta);

        restResultadoDeConsultaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(resultadoDeConsultaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTituloCrudoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        resultadoDeConsulta.setTituloCrudo(null);

        // Create the ResultadoDeConsulta, which fails.
        ResultadoDeConsultaDTO resultadoDeConsultaDTO = resultadoDeConsultaMapper.toDto(resultadoDeConsulta);

        restResultadoDeConsultaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(resultadoDeConsultaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultas() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList
        restResultadoDeConsultaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(resultadoDeConsulta.getId().intValue())))
            .andExpect(jsonPath("$.[*].idRemoto").value(hasItem(DEFAULT_ID_REMOTO)))
            .andExpect(jsonPath("$.[*].tituloCrudo").value(hasItem(DEFAULT_TITULO_CRUDO)))
            .andExpect(jsonPath("$.[*].autorCrudo").value(hasItem(DEFAULT_AUTOR_CRUDO)))
            .andExpect(jsonPath("$.[*].anioCrudo").value(hasItem(DEFAULT_ANIO_CRUDO)))
            .andExpect(jsonPath("$.[*].puntaje").value(hasItem(DEFAULT_PUNTAJE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllResultadoDeConsultasWithEagerRelationshipsIsEnabled() throws Exception {
        when(resultadoDeConsultaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restResultadoDeConsultaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(resultadoDeConsultaServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllResultadoDeConsultasWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(resultadoDeConsultaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restResultadoDeConsultaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(resultadoDeConsultaRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getResultadoDeConsulta() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get the resultadoDeConsulta
        restResultadoDeConsultaMockMvc
            .perform(get(ENTITY_API_URL_ID, resultadoDeConsulta.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(resultadoDeConsulta.getId().intValue()))
            .andExpect(jsonPath("$.idRemoto").value(DEFAULT_ID_REMOTO))
            .andExpect(jsonPath("$.tituloCrudo").value(DEFAULT_TITULO_CRUDO))
            .andExpect(jsonPath("$.autorCrudo").value(DEFAULT_AUTOR_CRUDO))
            .andExpect(jsonPath("$.anioCrudo").value(DEFAULT_ANIO_CRUDO))
            .andExpect(jsonPath("$.puntaje").value(DEFAULT_PUNTAJE));
    }

    @Test
    @Transactional
    void getResultadoDeConsultasByIdFiltering() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        Long id = resultadoDeConsulta.getId();

        defaultResultadoDeConsultaFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultResultadoDeConsultaFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultResultadoDeConsultaFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByIdRemotoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where idRemoto equals to
        defaultResultadoDeConsultaFiltering("idRemoto.equals=" + DEFAULT_ID_REMOTO, "idRemoto.equals=" + UPDATED_ID_REMOTO);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByIdRemotoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where idRemoto in
        defaultResultadoDeConsultaFiltering(
            "idRemoto.in=" + DEFAULT_ID_REMOTO + "," + UPDATED_ID_REMOTO,
            "idRemoto.in=" + UPDATED_ID_REMOTO
        );
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByIdRemotoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where idRemoto is not null
        defaultResultadoDeConsultaFiltering("idRemoto.specified=true", "idRemoto.specified=false");
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByIdRemotoContainsSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where idRemoto contains
        defaultResultadoDeConsultaFiltering("idRemoto.contains=" + DEFAULT_ID_REMOTO, "idRemoto.contains=" + UPDATED_ID_REMOTO);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByIdRemotoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where idRemoto does not contain
        defaultResultadoDeConsultaFiltering("idRemoto.doesNotContain=" + UPDATED_ID_REMOTO, "idRemoto.doesNotContain=" + DEFAULT_ID_REMOTO);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByTituloCrudoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where tituloCrudo equals to
        defaultResultadoDeConsultaFiltering("tituloCrudo.equals=" + DEFAULT_TITULO_CRUDO, "tituloCrudo.equals=" + UPDATED_TITULO_CRUDO);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByTituloCrudoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where tituloCrudo in
        defaultResultadoDeConsultaFiltering(
            "tituloCrudo.in=" + DEFAULT_TITULO_CRUDO + "," + UPDATED_TITULO_CRUDO,
            "tituloCrudo.in=" + UPDATED_TITULO_CRUDO
        );
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByTituloCrudoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where tituloCrudo is not null
        defaultResultadoDeConsultaFiltering("tituloCrudo.specified=true", "tituloCrudo.specified=false");
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByTituloCrudoContainsSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where tituloCrudo contains
        defaultResultadoDeConsultaFiltering("tituloCrudo.contains=" + DEFAULT_TITULO_CRUDO, "tituloCrudo.contains=" + UPDATED_TITULO_CRUDO);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByTituloCrudoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where tituloCrudo does not contain
        defaultResultadoDeConsultaFiltering(
            "tituloCrudo.doesNotContain=" + UPDATED_TITULO_CRUDO,
            "tituloCrudo.doesNotContain=" + DEFAULT_TITULO_CRUDO
        );
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAutorCrudoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where autorCrudo equals to
        defaultResultadoDeConsultaFiltering("autorCrudo.equals=" + DEFAULT_AUTOR_CRUDO, "autorCrudo.equals=" + UPDATED_AUTOR_CRUDO);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAutorCrudoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where autorCrudo in
        defaultResultadoDeConsultaFiltering(
            "autorCrudo.in=" + DEFAULT_AUTOR_CRUDO + "," + UPDATED_AUTOR_CRUDO,
            "autorCrudo.in=" + UPDATED_AUTOR_CRUDO
        );
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAutorCrudoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where autorCrudo is not null
        defaultResultadoDeConsultaFiltering("autorCrudo.specified=true", "autorCrudo.specified=false");
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAutorCrudoContainsSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where autorCrudo contains
        defaultResultadoDeConsultaFiltering("autorCrudo.contains=" + DEFAULT_AUTOR_CRUDO, "autorCrudo.contains=" + UPDATED_AUTOR_CRUDO);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAutorCrudoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where autorCrudo does not contain
        defaultResultadoDeConsultaFiltering(
            "autorCrudo.doesNotContain=" + UPDATED_AUTOR_CRUDO,
            "autorCrudo.doesNotContain=" + DEFAULT_AUTOR_CRUDO
        );
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAnioCrudoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where anioCrudo equals to
        defaultResultadoDeConsultaFiltering("anioCrudo.equals=" + DEFAULT_ANIO_CRUDO, "anioCrudo.equals=" + UPDATED_ANIO_CRUDO);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAnioCrudoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where anioCrudo in
        defaultResultadoDeConsultaFiltering(
            "anioCrudo.in=" + DEFAULT_ANIO_CRUDO + "," + UPDATED_ANIO_CRUDO,
            "anioCrudo.in=" + UPDATED_ANIO_CRUDO
        );
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAnioCrudoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where anioCrudo is not null
        defaultResultadoDeConsultaFiltering("anioCrudo.specified=true", "anioCrudo.specified=false");
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAnioCrudoIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where anioCrudo is greater than or equal to
        defaultResultadoDeConsultaFiltering(
            "anioCrudo.greaterThanOrEqual=" + DEFAULT_ANIO_CRUDO,
            "anioCrudo.greaterThanOrEqual=" + UPDATED_ANIO_CRUDO
        );
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAnioCrudoIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where anioCrudo is less than or equal to
        defaultResultadoDeConsultaFiltering(
            "anioCrudo.lessThanOrEqual=" + DEFAULT_ANIO_CRUDO,
            "anioCrudo.lessThanOrEqual=" + SMALLER_ANIO_CRUDO
        );
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAnioCrudoIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where anioCrudo is less than
        defaultResultadoDeConsultaFiltering("anioCrudo.lessThan=" + UPDATED_ANIO_CRUDO, "anioCrudo.lessThan=" + DEFAULT_ANIO_CRUDO);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByAnioCrudoIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where anioCrudo is greater than
        defaultResultadoDeConsultaFiltering("anioCrudo.greaterThan=" + SMALLER_ANIO_CRUDO, "anioCrudo.greaterThan=" + DEFAULT_ANIO_CRUDO);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByPuntajeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where puntaje equals to
        defaultResultadoDeConsultaFiltering("puntaje.equals=" + DEFAULT_PUNTAJE, "puntaje.equals=" + UPDATED_PUNTAJE);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByPuntajeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where puntaje in
        defaultResultadoDeConsultaFiltering("puntaje.in=" + DEFAULT_PUNTAJE + "," + UPDATED_PUNTAJE, "puntaje.in=" + UPDATED_PUNTAJE);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByPuntajeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where puntaje is not null
        defaultResultadoDeConsultaFiltering("puntaje.specified=true", "puntaje.specified=false");
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByPuntajeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where puntaje is greater than or equal to
        defaultResultadoDeConsultaFiltering(
            "puntaje.greaterThanOrEqual=" + DEFAULT_PUNTAJE,
            "puntaje.greaterThanOrEqual=" + (DEFAULT_PUNTAJE + 1)
        );
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByPuntajeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where puntaje is less than or equal to
        defaultResultadoDeConsultaFiltering("puntaje.lessThanOrEqual=" + DEFAULT_PUNTAJE, "puntaje.lessThanOrEqual=" + SMALLER_PUNTAJE);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByPuntajeIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where puntaje is less than
        defaultResultadoDeConsultaFiltering("puntaje.lessThan=" + (DEFAULT_PUNTAJE + 1), "puntaje.lessThan=" + DEFAULT_PUNTAJE);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByPuntajeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        // Get all the resultadoDeConsultaList where puntaje is greater than
        defaultResultadoDeConsultaFiltering("puntaje.greaterThan=" + SMALLER_PUNTAJE, "puntaje.greaterThan=" + DEFAULT_PUNTAJE);
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByConsultaIsEqualToSomething() throws Exception {
        Consulta consulta;
        if (TestUtil.findAll(em, Consulta.class).isEmpty()) {
            resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);
            consulta = ConsultaResourceIT.createEntity();
        } else {
            consulta = TestUtil.findAll(em, Consulta.class).get(0);
        }
        em.persist(consulta);
        em.flush();
        resultadoDeConsulta.setConsulta(consulta);
        resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);
        Long consultaId = consulta.getId();
        // Get all the resultadoDeConsultaList where consulta equals to consultaId
        defaultResultadoDeConsultaShouldBeFound("consultaId.equals=" + consultaId);

        // Get all the resultadoDeConsultaList where consulta equals to (consultaId + 1)
        defaultResultadoDeConsultaShouldNotBeFound("consultaId.equals=" + (consultaId + 1));
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByFuenteIsEqualToSomething() throws Exception {
        Fuente fuente;
        if (TestUtil.findAll(em, Fuente.class).isEmpty()) {
            resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);
            fuente = FuenteResourceIT.createEntity();
        } else {
            fuente = TestUtil.findAll(em, Fuente.class).get(0);
        }
        em.persist(fuente);
        em.flush();
        resultadoDeConsulta.setFuente(fuente);
        resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);
        Long fuenteId = fuente.getId();
        // Get all the resultadoDeConsultaList where fuente equals to fuenteId
        defaultResultadoDeConsultaShouldBeFound("fuenteId.equals=" + fuenteId);

        // Get all the resultadoDeConsultaList where fuente equals to (fuenteId + 1)
        defaultResultadoDeConsultaShouldNotBeFound("fuenteId.equals=" + (fuenteId + 1));
    }

    @Test
    @Transactional
    void getAllResultadoDeConsultasByObraIsEqualToSomething() throws Exception {
        Obra obra;
        if (TestUtil.findAll(em, Obra.class).isEmpty()) {
            resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);
            obra = ObraResourceIT.createEntity();
        } else {
            obra = TestUtil.findAll(em, Obra.class).get(0);
        }
        em.persist(obra);
        em.flush();
        resultadoDeConsulta.setObra(obra);
        resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);
        Long obraId = obra.getId();
        // Get all the resultadoDeConsultaList where obra equals to obraId
        defaultResultadoDeConsultaShouldBeFound("obraId.equals=" + obraId);

        // Get all the resultadoDeConsultaList where obra equals to (obraId + 1)
        defaultResultadoDeConsultaShouldNotBeFound("obraId.equals=" + (obraId + 1));
    }

    private void defaultResultadoDeConsultaFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultResultadoDeConsultaShouldBeFound(shouldBeFound);
        defaultResultadoDeConsultaShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultResultadoDeConsultaShouldBeFound(String filter) throws Exception {
        restResultadoDeConsultaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(resultadoDeConsulta.getId().intValue())))
            .andExpect(jsonPath("$.[*].idRemoto").value(hasItem(DEFAULT_ID_REMOTO)))
            .andExpect(jsonPath("$.[*].tituloCrudo").value(hasItem(DEFAULT_TITULO_CRUDO)))
            .andExpect(jsonPath("$.[*].autorCrudo").value(hasItem(DEFAULT_AUTOR_CRUDO)))
            .andExpect(jsonPath("$.[*].anioCrudo").value(hasItem(DEFAULT_ANIO_CRUDO)))
            .andExpect(jsonPath("$.[*].puntaje").value(hasItem(DEFAULT_PUNTAJE)));

        // Check, that the count call also returns 1
        restResultadoDeConsultaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultResultadoDeConsultaShouldNotBeFound(String filter) throws Exception {
        restResultadoDeConsultaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restResultadoDeConsultaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingResultadoDeConsulta() throws Exception {
        // Get the resultadoDeConsulta
        restResultadoDeConsultaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingResultadoDeConsulta() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the resultadoDeConsulta
        ResultadoDeConsulta updatedResultadoDeConsulta = resultadoDeConsultaRepository.findById(resultadoDeConsulta.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedResultadoDeConsulta are not directly saved in db
        em.detach(updatedResultadoDeConsulta);
        updatedResultadoDeConsulta
            .idRemoto(UPDATED_ID_REMOTO)
            .tituloCrudo(UPDATED_TITULO_CRUDO)
            .autorCrudo(UPDATED_AUTOR_CRUDO)
            .anioCrudo(UPDATED_ANIO_CRUDO)
            .puntaje(UPDATED_PUNTAJE);
        ResultadoDeConsultaDTO resultadoDeConsultaDTO = resultadoDeConsultaMapper.toDto(updatedResultadoDeConsulta);

        restResultadoDeConsultaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, resultadoDeConsultaDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(resultadoDeConsultaDTO))
            )
            .andExpect(status().isOk());

        // Validate the ResultadoDeConsulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedResultadoDeConsultaToMatchAllProperties(updatedResultadoDeConsulta);
    }

    @Test
    @Transactional
    void putNonExistingResultadoDeConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        resultadoDeConsulta.setId(longCount.incrementAndGet());

        // Create the ResultadoDeConsulta
        ResultadoDeConsultaDTO resultadoDeConsultaDTO = resultadoDeConsultaMapper.toDto(resultadoDeConsulta);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restResultadoDeConsultaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, resultadoDeConsultaDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(resultadoDeConsultaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ResultadoDeConsulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchResultadoDeConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        resultadoDeConsulta.setId(longCount.incrementAndGet());

        // Create the ResultadoDeConsulta
        ResultadoDeConsultaDTO resultadoDeConsultaDTO = resultadoDeConsultaMapper.toDto(resultadoDeConsulta);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restResultadoDeConsultaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(resultadoDeConsultaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ResultadoDeConsulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamResultadoDeConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        resultadoDeConsulta.setId(longCount.incrementAndGet());

        // Create the ResultadoDeConsulta
        ResultadoDeConsultaDTO resultadoDeConsultaDTO = resultadoDeConsultaMapper.toDto(resultadoDeConsulta);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restResultadoDeConsultaMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(resultadoDeConsultaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ResultadoDeConsulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateResultadoDeConsultaWithPatch() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the resultadoDeConsulta using partial update
        ResultadoDeConsulta partialUpdatedResultadoDeConsulta = new ResultadoDeConsulta();
        partialUpdatedResultadoDeConsulta.setId(resultadoDeConsulta.getId());

        partialUpdatedResultadoDeConsulta.autorCrudo(UPDATED_AUTOR_CRUDO).anioCrudo(UPDATED_ANIO_CRUDO).puntaje(UPDATED_PUNTAJE);

        restResultadoDeConsultaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedResultadoDeConsulta.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedResultadoDeConsulta))
            )
            .andExpect(status().isOk());

        // Validate the ResultadoDeConsulta in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertResultadoDeConsultaUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedResultadoDeConsulta, resultadoDeConsulta),
            getPersistedResultadoDeConsulta(resultadoDeConsulta)
        );
    }

    @Test
    @Transactional
    void fullUpdateResultadoDeConsultaWithPatch() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the resultadoDeConsulta using partial update
        ResultadoDeConsulta partialUpdatedResultadoDeConsulta = new ResultadoDeConsulta();
        partialUpdatedResultadoDeConsulta.setId(resultadoDeConsulta.getId());

        partialUpdatedResultadoDeConsulta
            .idRemoto(UPDATED_ID_REMOTO)
            .tituloCrudo(UPDATED_TITULO_CRUDO)
            .autorCrudo(UPDATED_AUTOR_CRUDO)
            .anioCrudo(UPDATED_ANIO_CRUDO)
            .puntaje(UPDATED_PUNTAJE);

        restResultadoDeConsultaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedResultadoDeConsulta.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedResultadoDeConsulta))
            )
            .andExpect(status().isOk());

        // Validate the ResultadoDeConsulta in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertResultadoDeConsultaUpdatableFieldsEquals(
            partialUpdatedResultadoDeConsulta,
            getPersistedResultadoDeConsulta(partialUpdatedResultadoDeConsulta)
        );
    }

    @Test
    @Transactional
    void patchNonExistingResultadoDeConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        resultadoDeConsulta.setId(longCount.incrementAndGet());

        // Create the ResultadoDeConsulta
        ResultadoDeConsultaDTO resultadoDeConsultaDTO = resultadoDeConsultaMapper.toDto(resultadoDeConsulta);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restResultadoDeConsultaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, resultadoDeConsultaDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(resultadoDeConsultaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ResultadoDeConsulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchResultadoDeConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        resultadoDeConsulta.setId(longCount.incrementAndGet());

        // Create the ResultadoDeConsulta
        ResultadoDeConsultaDTO resultadoDeConsultaDTO = resultadoDeConsultaMapper.toDto(resultadoDeConsulta);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restResultadoDeConsultaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(resultadoDeConsultaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ResultadoDeConsulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamResultadoDeConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        resultadoDeConsulta.setId(longCount.incrementAndGet());

        // Create the ResultadoDeConsulta
        ResultadoDeConsultaDTO resultadoDeConsultaDTO = resultadoDeConsultaMapper.toDto(resultadoDeConsulta);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restResultadoDeConsultaMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(resultadoDeConsultaDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ResultadoDeConsulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteResultadoDeConsulta() throws Exception {
        // Initialize the database
        insertedResultadoDeConsulta = resultadoDeConsultaRepository.saveAndFlush(resultadoDeConsulta);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the resultadoDeConsulta
        restResultadoDeConsultaMockMvc
            .perform(delete(ENTITY_API_URL_ID, resultadoDeConsulta.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return resultadoDeConsultaRepository.count();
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

    protected ResultadoDeConsulta getPersistedResultadoDeConsulta(ResultadoDeConsulta resultadoDeConsulta) {
        return resultadoDeConsultaRepository.findById(resultadoDeConsulta.getId()).orElseThrow();
    }

    protected void assertPersistedResultadoDeConsultaToMatchAllProperties(ResultadoDeConsulta expectedResultadoDeConsulta) {
        assertResultadoDeConsultaAllPropertiesEquals(
            expectedResultadoDeConsulta,
            getPersistedResultadoDeConsulta(expectedResultadoDeConsulta)
        );
    }

    protected void assertPersistedResultadoDeConsultaToMatchUpdatableProperties(ResultadoDeConsulta expectedResultadoDeConsulta) {
        assertResultadoDeConsultaAllUpdatablePropertiesEquals(
            expectedResultadoDeConsulta,
            getPersistedResultadoDeConsulta(expectedResultadoDeConsulta)
        );
    }
}
