package ar.edu.um.isa.openaleph.service.catalogo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test de la regla de busqueda federada (spec 001).
 *
 * Los criterios de aceptacion de la spec son los tests de esta clase: cada metodo
 * de test es una fila de la tabla de la spec. Los datos que se usan son reales, se
 * tomaron de la prueba de fuego (scripts/prueba-fuego.mjs) con el termino
 * "noches blancas".
 *
 * Este test no necesita base de datos ni Spring: las fuentes se simulan con una
 * implementacion falsa de FuenteDeLibros. El streaming de la respuesta vive en el
 * resource; aca se prueba la unificacion.
 */
class BusquedaFederadaServiceTest {

    private BusquedaFederadaService service;

    @BeforeEach
    void setUp() {
        service = new BusquedaFederadaService(List.of());
    }

    // ------------------------------------------------------------------ helpers

    /** Fuente de mentira que devuelve siempre los mismos resultados. */
    private static FuenteDeLibros fuente(String nombre, ResultadoDeFuente... resultados) {
        return new FuenteDeLibros() {
            @Override
            public String nombre() {
                return nombre;
            }

            @Override
            public List<ResultadoDeFuente> buscar(String termino) {
                return List.of(resultados);
            }
        };
    }

    /** Fuente de mentira que no responde. */
    private static FuenteDeLibros fuenteCaida(String nombre) {
        return new FuenteDeLibros() {
            @Override
            public String nombre() {
                return nombre;
            }

            @Override
            public List<ResultadoDeFuente> buscar(String termino) {
                throw new IllegalStateException("la fuente " + nombre + " no responde");
            }
        };
    }

    private static ResultadoDeFuente resultado(String id, String titulo, String autor, Integer anio) {
        return new ResultadoDeFuente(id, titulo, autor, anio, 1.0d);
    }

    /** El mismo libro, escrito de tres maneras distintas. */
    private static final ResultadoDeFuente DE_OPEN_LIBRARY = resultado("/works/OL36168612W", "Noches Blancas", "Fiódor Dostoievski", 2020);

    private static final ResultadoDeFuente DE_APPLE_BOOKS = resultado("6753091512", "Noches Blancas", "Fiodor Dostoyevski", 2025);

    private static final ResultadoDeFuente DE_INTERNET_ARCHIVE = resultado(
        "nochesblancas_2509_librivox",
        "Las noches blancas",
        "Fyodor Dostoyevsky",
        2015
    );

    // -------------------------------------------------------------------- tests

    @Test
    @DisplayName("la misma obra en dos fuentes se muestra una sola vez, con sus dos fuentes")
    void unaObraQueApareceEnDosFuentesApareceUnaSolaVezConSusDosFuentes() {
        service = new BusquedaFederadaService(List.of(fuente("Open Library", DE_OPEN_LIBRARY), fuente("Apple Books", DE_APPLE_BOOKS)));

        List<ObraUnificada> resultado = service.buscar("noches blancas", obra -> {});

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getFuentes()).extracting(FuenteEncontrada::nombre).containsExactly("Open Library", "Apple Books");
    }

    @Test
    @DisplayName("el apellido escrito de dos formas es el mismo autor")
    void elApellidoEscritoDeDosFormasEsElMismoAutor() {
        service = new BusquedaFederadaService(List.of(fuente("Open Library", DE_OPEN_LIBRARY), fuente("Apple Books", DE_APPLE_BOOKS)));

        List<ObraUnificada> resultado = service.buscar("noches blancas", obra -> {});

        assertThat(resultado).hasSize(1);
    }

    @Test
    @DisplayName("el mismo titulo con autor distinto son dos obras distintas")
    void dosObrasConElMismoTituloYAutorDistintoNoSeUnen() {
        service = new BusquedaFederadaService(
            List.of(
                fuente("Open Library", DE_OPEN_LIBRARY, resultado("/works/OL999X", "Noches Blancas", "GREEN", 2014)),
                fuente("Apple Books", DE_APPLE_BOOKS)
            )
        );

        List<ObraUnificada> resultado = service.buscar("noches blancas", obra -> {});

        assertThat(resultado).hasSize(2);
    }

    @Test
    @DisplayName("un resultado sin autor no se une con ningun otro")
    void unResultadoSinAutorNoSeUneConNinguno() {
        service = new BusquedaFederadaService(
            List.of(
                fuente("Open Library", DE_OPEN_LIBRARY),
                fuente("Internet Archive", resultado("sin-autor", "Las Noches Blancas", null, null))
            )
        );

        List<ObraUnificada> resultado = service.buscar("noches blancas", obra -> {});

        assertThat(resultado).hasSize(2);
    }

    @Test
    @DisplayName("un titulo con calificativo de edicion es la misma obra")
    void unTituloConCalificativoEsLaMismaObra() {
        service = new BusquedaFederadaService(
            List.of(
                fuente("Open Library", DE_OPEN_LIBRARY),
                fuente("Apple Books", resultado("123", "Noches Blancas (Ilustrado)", "Fiodor Dostoyevski", 2026))
            )
        );

        List<ObraUnificada> resultado = service.buscar("noches blancas", obra -> {});

        assertThat(resultado).hasSize(1);
    }

    @Test
    @DisplayName("un autor con varios nombres escrita se identifica por el primero")
    void unAutorConVariosNombresSeIdentificaPorElPrimero() {
        service = new BusquedaFederadaService(
            List.of(
                fuente("Open Library", DE_OPEN_LIBRARY),
                fuente("Apple Books", resultado("999", "Noches Blancas", "Fiodor Dostoyevski & Golden Deer Classics", 2018))
            )
        );

        List<ObraUnificada> resultado = service.buscar("noches blancas", obra -> {});

        assertThat(resultado).hasSize(1);
    }

    @Test
    @DisplayName("una fuente que no responde no impide ver lo que trajeron las demas")
    void unaFuenteQueFallaNoImpideVerLoQueTrajeronLasDemas() {
        service = new BusquedaFederadaService(List.of(fuenteCaida("Open Library"), fuente("Apple Books", DE_APPLE_BOOKS)));

        List<ObraUnificada> resultado = service.buscar("noches blancas", obra -> {});

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getFuentes()).extracting(FuenteEncontrada::nombre).containsExactly("Apple Books");
    }

    @Test
    @DisplayName("una busqueda sin coincidencias devuelve una lista vacia")
    void unaBusquedaSinCoincidenciasDevuelveUnaListaVacia() {
        service = new BusquedaFederadaService(List.of(fuente("Open Library", DE_OPEN_LIBRARY)));

        List<ObraUnificada> resultado = service.buscar("zxqwerty", obra -> {});

        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("la obra muestra el anio mas bajo, que es el de la primera publicacion")
    void laObraMuestraElAnioMasBajo() {
        service = new BusquedaFederadaService(
            List.of(fuente("Open Library", DE_OPEN_LIBRARY), fuente("Internet Archive", DE_INTERNET_ARCHIVE))
        );

        List<ObraUnificada> resultado = service.buscar("noches blancas", obra -> {});

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getAnio()).isEqualTo(2015);
    }

    @Test
    @DisplayName("cada obra se avisa a medida que se encuentra, sin esperar a las demas fuentes")
    void cadaObraSeAvisaAMedidaQueSeEncuentra() {
        List<ObraUnificada> recibidas = new ArrayList<>();
        service = new BusquedaFederadaService(List.of(fuente("Open Library", DE_OPEN_LIBRARY), fuente("Apple Books", DE_APPLE_BOOKS)));

        List<ObraUnificada> resultado = service.buscar("noches blancas", recibidas::add);

        assertThat(recibidas).isNotEmpty();
        assertThat(recibidas.size()).isLessThanOrEqualTo(resultado.size() + 1);
    }
}
