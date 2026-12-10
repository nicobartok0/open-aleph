package ar.edu.um.isa.openaleph.web.rest;

import static ar.edu.um.isa.openaleph.domain.ConsultaAsserts.*;
import static ar.edu.um.isa.openaleph.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ar.edu.um.isa.openaleph.IntegrationTest;
import ar.edu.um.isa.openaleph.domain.Consulta;
import ar.edu.um.isa.openaleph.domain.User;
import ar.edu.um.isa.openaleph.repository.ConsultaRepository;
import ar.edu.um.isa.openaleph.repository.UserRepository;
import ar.edu.um.isa.openaleph.service.ConsultaService;
import ar.edu.um.isa.openaleph.service.dto.ConsultaDTO;
import ar.edu.um.isa.openaleph.service.mapper.ConsultaMapper;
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
 * Integration tests for the {@link ConsultaResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ConsultaResourceIT {

    private static final String DEFAULT_TERMINO = "AAAAAAAAAA";
    private static final String UPDATED_TERMINO = "BBBBBBBBBB";

    private static final Instant DEFAULT_EJECUTADA_EN = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_EJECUTADA_EN = Instant.ofEpochMilli(1702666167689L);

    private static final Integer DEFAULT_DURACION_MS = 0;
    private static final Integer UPDATED_DURACION_MS = 1;
    private static final Integer SMALLER_DURACION_MS = 0 - 1;

    private static final Integer DEFAULT_CANTIDAD_TOTAL = 0;
    private static final Integer UPDATED_CANTIDAD_TOTAL = 1;
    private static final Integer SMALLER_CANTIDAD_TOTAL = 0 - 1;

    private static final Integer DEFAULT_CANTIDAD_FUSIONADA = 0;
    private static final Integer UPDATED_CANTIDAD_FUSIONADA = 1;
    private static final Integer SMALLER_CANTIDAD_FUSIONADA = 0 - 1;

    private static final Boolean DEFAULT_EXITO = false;
    private static final Boolean UPDATED_EXITO = true;

    private static final String ENTITY_API_URL = "/api/consultas";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private ConsultaRepository consultaRepositoryMock;

    @Autowired
    private ConsultaMapper consultaMapper;

    @Mock
    private ConsultaService consultaServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restConsultaMockMvc;

    private Consulta consulta;

    private Consulta insertedConsulta;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Consulta createEntity() {
        return new Consulta()
            .termino(DEFAULT_TERMINO)
            .ejecutadaEn(DEFAULT_EJECUTADA_EN)
            .duracionMs(DEFAULT_DURACION_MS)
            .cantidadTotal(DEFAULT_CANTIDAD_TOTAL)
            .cantidadFusionada(DEFAULT_CANTIDAD_FUSIONADA)
            .exito(DEFAULT_EXITO);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Consulta createUpdatedEntity() {
        return new Consulta()
            .termino(UPDATED_TERMINO)
            .ejecutadaEn(UPDATED_EJECUTADA_EN)
            .duracionMs(UPDATED_DURACION_MS)
            .cantidadTotal(UPDATED_CANTIDAD_TOTAL)
            .cantidadFusionada(UPDATED_CANTIDAD_FUSIONADA)
            .exito(UPDATED_EXITO);
    }

    @BeforeEach
    void initTest() {
        consulta = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedConsulta != null) {
            consultaRepository.delete(insertedConsulta);
            insertedConsulta = null;
        }
    }

    @Test
    @Transactional
    void createConsulta() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Consulta
        ConsultaDTO consultaDTO = consultaMapper.toDto(consulta);
        var returnedConsultaDTO = om.readValue(
            restConsultaMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(consultaDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ConsultaDTO.class
        );

        // Validate the Consulta in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedConsulta = consultaMapper.toEntity(returnedConsultaDTO);
        assertConsultaUpdatableFieldsEquals(returnedConsulta, getPersistedConsulta(returnedConsulta));

        insertedConsulta = returnedConsulta;
    }

    @Test
    @Transactional
    void createConsultaWithExistingId() throws Exception {
        // Create the Consulta with an existing ID
        consulta.setId(1L);
        ConsultaDTO consultaDTO = consultaMapper.toDto(consulta);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restConsultaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(consultaDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Consulta in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTerminoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        consulta.setTermino(null);

        // Create the Consulta, which fails.
        ConsultaDTO consultaDTO = consultaMapper.toDto(consulta);

        restConsultaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(consultaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEjecutadaEnIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        consulta.setEjecutadaEn(null);

        // Create the Consulta, which fails.
        ConsultaDTO consultaDTO = consultaMapper.toDto(consulta);

        restConsultaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(consultaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkExitoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        consulta.setExito(null);

        // Create the Consulta, which fails.
        ConsultaDTO consultaDTO = consultaMapper.toDto(consulta);

        restConsultaMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(consultaDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllConsultas() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList
        restConsultaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(consulta.getId().intValue())))
            .andExpect(jsonPath("$.[*].termino").value(hasItem(DEFAULT_TERMINO)))
            .andExpect(jsonPath("$.[*].ejecutadaEn").value(hasItem(DEFAULT_EJECUTADA_EN.toString())))
            .andExpect(jsonPath("$.[*].duracionMs").value(hasItem(DEFAULT_DURACION_MS)))
            .andExpect(jsonPath("$.[*].cantidadTotal").value(hasItem(DEFAULT_CANTIDAD_TOTAL)))
            .andExpect(jsonPath("$.[*].cantidadFusionada").value(hasItem(DEFAULT_CANTIDAD_FUSIONADA)))
            .andExpect(jsonPath("$.[*].exito").value(hasItem(DEFAULT_EXITO)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllConsultasWithEagerRelationshipsIsEnabled() throws Exception {
        when(consultaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restConsultaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(consultaServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllConsultasWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(consultaServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restConsultaMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(consultaRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getConsulta() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get the consulta
        restConsultaMockMvc
            .perform(get(ENTITY_API_URL_ID, consulta.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(consulta.getId().intValue()))
            .andExpect(jsonPath("$.termino").value(DEFAULT_TERMINO))
            .andExpect(jsonPath("$.ejecutadaEn").value(DEFAULT_EJECUTADA_EN.toString()))
            .andExpect(jsonPath("$.duracionMs").value(DEFAULT_DURACION_MS))
            .andExpect(jsonPath("$.cantidadTotal").value(DEFAULT_CANTIDAD_TOTAL))
            .andExpect(jsonPath("$.cantidadFusionada").value(DEFAULT_CANTIDAD_FUSIONADA))
            .andExpect(jsonPath("$.exito").value(DEFAULT_EXITO));
    }

    @Test
    @Transactional
    void getConsultasByIdFiltering() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        Long id = consulta.getId();

        defaultConsultaFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultConsultaFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultConsultaFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllConsultasByTerminoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where termino equals to
        defaultConsultaFiltering("termino.equals=" + DEFAULT_TERMINO, "termino.equals=" + UPDATED_TERMINO);
    }

    @Test
    @Transactional
    void getAllConsultasByTerminoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where termino in
        defaultConsultaFiltering("termino.in=" + DEFAULT_TERMINO + "," + UPDATED_TERMINO, "termino.in=" + UPDATED_TERMINO);
    }

    @Test
    @Transactional
    void getAllConsultasByTerminoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where termino is not null
        defaultConsultaFiltering("termino.specified=true", "termino.specified=false");
    }

    @Test
    @Transactional
    void getAllConsultasByTerminoContainsSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where termino contains
        defaultConsultaFiltering("termino.contains=" + DEFAULT_TERMINO, "termino.contains=" + UPDATED_TERMINO);
    }

    @Test
    @Transactional
    void getAllConsultasByTerminoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where termino does not contain
        defaultConsultaFiltering("termino.doesNotContain=" + UPDATED_TERMINO, "termino.doesNotContain=" + DEFAULT_TERMINO);
    }

    @Test
    @Transactional
    void getAllConsultasByEjecutadaEnIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where ejecutadaEn equals to
        defaultConsultaFiltering("ejecutadaEn.equals=" + DEFAULT_EJECUTADA_EN, "ejecutadaEn.equals=" + UPDATED_EJECUTADA_EN);
    }

    @Test
    @Transactional
    void getAllConsultasByEjecutadaEnIsInShouldWork() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where ejecutadaEn in
        defaultConsultaFiltering(
            "ejecutadaEn.in=" + DEFAULT_EJECUTADA_EN + "," + UPDATED_EJECUTADA_EN,
            "ejecutadaEn.in=" + UPDATED_EJECUTADA_EN
        );
    }

    @Test
    @Transactional
    void getAllConsultasByEjecutadaEnIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where ejecutadaEn is not null
        defaultConsultaFiltering("ejecutadaEn.specified=true", "ejecutadaEn.specified=false");
    }

    @Test
    @Transactional
    void getAllConsultasByDuracionMsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where duracionMs equals to
        defaultConsultaFiltering("duracionMs.equals=" + DEFAULT_DURACION_MS, "duracionMs.equals=" + UPDATED_DURACION_MS);
    }

    @Test
    @Transactional
    void getAllConsultasByDuracionMsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where duracionMs in
        defaultConsultaFiltering(
            "duracionMs.in=" + DEFAULT_DURACION_MS + "," + UPDATED_DURACION_MS,
            "duracionMs.in=" + UPDATED_DURACION_MS
        );
    }

    @Test
    @Transactional
    void getAllConsultasByDuracionMsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where duracionMs is not null
        defaultConsultaFiltering("duracionMs.specified=true", "duracionMs.specified=false");
    }

    @Test
    @Transactional
    void getAllConsultasByDuracionMsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where duracionMs is greater than or equal to
        defaultConsultaFiltering(
            "duracionMs.greaterThanOrEqual=" + DEFAULT_DURACION_MS,
            "duracionMs.greaterThanOrEqual=" + (DEFAULT_DURACION_MS + 1)
        );
    }

    @Test
    @Transactional
    void getAllConsultasByDuracionMsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where duracionMs is less than or equal to
        defaultConsultaFiltering("duracionMs.lessThanOrEqual=" + DEFAULT_DURACION_MS, "duracionMs.lessThanOrEqual=" + SMALLER_DURACION_MS);
    }

    @Test
    @Transactional
    void getAllConsultasByDuracionMsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where duracionMs is less than
        defaultConsultaFiltering("duracionMs.lessThan=" + (DEFAULT_DURACION_MS + 1), "duracionMs.lessThan=" + DEFAULT_DURACION_MS);
    }

    @Test
    @Transactional
    void getAllConsultasByDuracionMsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where duracionMs is greater than
        defaultConsultaFiltering("duracionMs.greaterThan=" + SMALLER_DURACION_MS, "duracionMs.greaterThan=" + DEFAULT_DURACION_MS);
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadTotalIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadTotal equals to
        defaultConsultaFiltering("cantidadTotal.equals=" + DEFAULT_CANTIDAD_TOTAL, "cantidadTotal.equals=" + UPDATED_CANTIDAD_TOTAL);
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadTotalIsInShouldWork() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadTotal in
        defaultConsultaFiltering(
            "cantidadTotal.in=" + DEFAULT_CANTIDAD_TOTAL + "," + UPDATED_CANTIDAD_TOTAL,
            "cantidadTotal.in=" + UPDATED_CANTIDAD_TOTAL
        );
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadTotalIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadTotal is not null
        defaultConsultaFiltering("cantidadTotal.specified=true", "cantidadTotal.specified=false");
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadTotalIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadTotal is greater than or equal to
        defaultConsultaFiltering(
            "cantidadTotal.greaterThanOrEqual=" + DEFAULT_CANTIDAD_TOTAL,
            "cantidadTotal.greaterThanOrEqual=" + UPDATED_CANTIDAD_TOTAL
        );
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadTotalIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadTotal is less than or equal to
        defaultConsultaFiltering(
            "cantidadTotal.lessThanOrEqual=" + DEFAULT_CANTIDAD_TOTAL,
            "cantidadTotal.lessThanOrEqual=" + SMALLER_CANTIDAD_TOTAL
        );
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadTotalIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadTotal is less than
        defaultConsultaFiltering("cantidadTotal.lessThan=" + UPDATED_CANTIDAD_TOTAL, "cantidadTotal.lessThan=" + DEFAULT_CANTIDAD_TOTAL);
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadTotalIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadTotal is greater than
        defaultConsultaFiltering(
            "cantidadTotal.greaterThan=" + SMALLER_CANTIDAD_TOTAL,
            "cantidadTotal.greaterThan=" + DEFAULT_CANTIDAD_TOTAL
        );
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadFusionadaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadFusionada equals to
        defaultConsultaFiltering(
            "cantidadFusionada.equals=" + DEFAULT_CANTIDAD_FUSIONADA,
            "cantidadFusionada.equals=" + UPDATED_CANTIDAD_FUSIONADA
        );
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadFusionadaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadFusionada in
        defaultConsultaFiltering(
            "cantidadFusionada.in=" + DEFAULT_CANTIDAD_FUSIONADA + "," + UPDATED_CANTIDAD_FUSIONADA,
            "cantidadFusionada.in=" + UPDATED_CANTIDAD_FUSIONADA
        );
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadFusionadaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadFusionada is not null
        defaultConsultaFiltering("cantidadFusionada.specified=true", "cantidadFusionada.specified=false");
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadFusionadaIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadFusionada is greater than or equal to
        defaultConsultaFiltering(
            "cantidadFusionada.greaterThanOrEqual=" + DEFAULT_CANTIDAD_FUSIONADA,
            "cantidadFusionada.greaterThanOrEqual=" + UPDATED_CANTIDAD_FUSIONADA
        );
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadFusionadaIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadFusionada is less than or equal to
        defaultConsultaFiltering(
            "cantidadFusionada.lessThanOrEqual=" + DEFAULT_CANTIDAD_FUSIONADA,
            "cantidadFusionada.lessThanOrEqual=" + SMALLER_CANTIDAD_FUSIONADA
        );
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadFusionadaIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadFusionada is less than
        defaultConsultaFiltering(
            "cantidadFusionada.lessThan=" + UPDATED_CANTIDAD_FUSIONADA,
            "cantidadFusionada.lessThan=" + DEFAULT_CANTIDAD_FUSIONADA
        );
    }

    @Test
    @Transactional
    void getAllConsultasByCantidadFusionadaIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where cantidadFusionada is greater than
        defaultConsultaFiltering(
            "cantidadFusionada.greaterThan=" + SMALLER_CANTIDAD_FUSIONADA,
            "cantidadFusionada.greaterThan=" + DEFAULT_CANTIDAD_FUSIONADA
        );
    }

    @Test
    @Transactional
    void getAllConsultasByExitoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where exito equals to
        defaultConsultaFiltering("exito.equals=" + DEFAULT_EXITO, "exito.equals=" + UPDATED_EXITO);
    }

    @Test
    @Transactional
    void getAllConsultasByExitoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where exito in
        defaultConsultaFiltering("exito.in=" + DEFAULT_EXITO + "," + UPDATED_EXITO, "exito.in=" + UPDATED_EXITO);
    }

    @Test
    @Transactional
    void getAllConsultasByExitoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        // Get all the consultaList where exito is not null
        defaultConsultaFiltering("exito.specified=true", "exito.specified=false");
    }

    @Test
    @Transactional
    void getAllConsultasByUsuarioIsEqualToSomething() throws Exception {
        User usuario;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            consultaRepository.saveAndFlush(consulta);
            usuario = UserResourceIT.createEntity();
        } else {
            usuario = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(usuario);
        em.flush();
        consulta.setUsuario(usuario);
        consultaRepository.saveAndFlush(consulta);
        Long usuarioId = usuario.getId();
        // Get all the consultaList where usuario equals to usuarioId
        defaultConsultaShouldBeFound("usuarioId.equals=" + usuarioId);

        // Get all the consultaList where usuario equals to (usuarioId + 1)
        defaultConsultaShouldNotBeFound("usuarioId.equals=" + (usuarioId + 1));
    }

    private void defaultConsultaFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultConsultaShouldBeFound(shouldBeFound);
        defaultConsultaShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultConsultaShouldBeFound(String filter) throws Exception {
        restConsultaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(consulta.getId().intValue())))
            .andExpect(jsonPath("$.[*].termino").value(hasItem(DEFAULT_TERMINO)))
            .andExpect(jsonPath("$.[*].ejecutadaEn").value(hasItem(DEFAULT_EJECUTADA_EN.toString())))
            .andExpect(jsonPath("$.[*].duracionMs").value(hasItem(DEFAULT_DURACION_MS)))
            .andExpect(jsonPath("$.[*].cantidadTotal").value(hasItem(DEFAULT_CANTIDAD_TOTAL)))
            .andExpect(jsonPath("$.[*].cantidadFusionada").value(hasItem(DEFAULT_CANTIDAD_FUSIONADA)))
            .andExpect(jsonPath("$.[*].exito").value(hasItem(DEFAULT_EXITO)));

        // Check, that the count call also returns 1
        restConsultaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultConsultaShouldNotBeFound(String filter) throws Exception {
        restConsultaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restConsultaMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingConsulta() throws Exception {
        // Get the consulta
        restConsultaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingConsulta() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the consulta
        Consulta updatedConsulta = consultaRepository.findById(consulta.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedConsulta are not directly saved in db
        em.detach(updatedConsulta);
        updatedConsulta
            .termino(UPDATED_TERMINO)
            .ejecutadaEn(UPDATED_EJECUTADA_EN)
            .duracionMs(UPDATED_DURACION_MS)
            .cantidadTotal(UPDATED_CANTIDAD_TOTAL)
            .cantidadFusionada(UPDATED_CANTIDAD_FUSIONADA)
            .exito(UPDATED_EXITO);
        ConsultaDTO consultaDTO = consultaMapper.toDto(updatedConsulta);

        restConsultaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, consultaDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(consultaDTO))
            )
            .andExpect(status().isOk());

        // Validate the Consulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedConsultaToMatchAllProperties(updatedConsulta);
    }

    @Test
    @Transactional
    void putNonExistingConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        consulta.setId(longCount.incrementAndGet());

        // Create the Consulta
        ConsultaDTO consultaDTO = consultaMapper.toDto(consulta);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restConsultaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, consultaDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(consultaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Consulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        consulta.setId(longCount.incrementAndGet());

        // Create the Consulta
        ConsultaDTO consultaDTO = consultaMapper.toDto(consulta);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restConsultaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(consultaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Consulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        consulta.setId(longCount.incrementAndGet());

        // Create the Consulta
        ConsultaDTO consultaDTO = consultaMapper.toDto(consulta);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restConsultaMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(consultaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Consulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateConsultaWithPatch() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the consulta using partial update
        Consulta partialUpdatedConsulta = new Consulta();
        partialUpdatedConsulta.setId(consulta.getId());

        partialUpdatedConsulta
            .ejecutadaEn(UPDATED_EJECUTADA_EN)
            .cantidadTotal(UPDATED_CANTIDAD_TOTAL)
            .cantidadFusionada(UPDATED_CANTIDAD_FUSIONADA)
            .exito(UPDATED_EXITO);

        restConsultaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedConsulta.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedConsulta))
            )
            .andExpect(status().isOk());

        // Validate the Consulta in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertConsultaUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedConsulta, consulta), getPersistedConsulta(consulta));
    }

    @Test
    @Transactional
    void fullUpdateConsultaWithPatch() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the consulta using partial update
        Consulta partialUpdatedConsulta = new Consulta();
        partialUpdatedConsulta.setId(consulta.getId());

        partialUpdatedConsulta
            .termino(UPDATED_TERMINO)
            .ejecutadaEn(UPDATED_EJECUTADA_EN)
            .duracionMs(UPDATED_DURACION_MS)
            .cantidadTotal(UPDATED_CANTIDAD_TOTAL)
            .cantidadFusionada(UPDATED_CANTIDAD_FUSIONADA)
            .exito(UPDATED_EXITO);

        restConsultaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedConsulta.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedConsulta))
            )
            .andExpect(status().isOk());

        // Validate the Consulta in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertConsultaUpdatableFieldsEquals(partialUpdatedConsulta, getPersistedConsulta(partialUpdatedConsulta));
    }

    @Test
    @Transactional
    void patchNonExistingConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        consulta.setId(longCount.incrementAndGet());

        // Create the Consulta
        ConsultaDTO consultaDTO = consultaMapper.toDto(consulta);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restConsultaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, consultaDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(consultaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Consulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        consulta.setId(longCount.incrementAndGet());

        // Create the Consulta
        ConsultaDTO consultaDTO = consultaMapper.toDto(consulta);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restConsultaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(consultaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Consulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamConsulta() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        consulta.setId(longCount.incrementAndGet());

        // Create the Consulta
        ConsultaDTO consultaDTO = consultaMapper.toDto(consulta);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restConsultaMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(consultaDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Consulta in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteConsulta() throws Exception {
        // Initialize the database
        insertedConsulta = consultaRepository.saveAndFlush(consulta);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the consulta
        restConsultaMockMvc
            .perform(delete(ENTITY_API_URL_ID, consulta.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return consultaRepository.count();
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

    protected Consulta getPersistedConsulta(Consulta consulta) {
        return consultaRepository.findById(consulta.getId()).orElseThrow();
    }

    protected void assertPersistedConsultaToMatchAllProperties(Consulta expectedConsulta) {
        assertConsultaAllPropertiesEquals(expectedConsulta, getPersistedConsulta(expectedConsulta));
    }

    protected void assertPersistedConsultaToMatchUpdatableProperties(Consulta expectedConsulta) {
        assertConsultaAllUpdatablePropertiesEquals(expectedConsulta, getPersistedConsulta(expectedConsulta));
    }
}
