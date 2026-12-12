package ar.edu.um.isa.openaleph.service.catalogo.fuentes;

import ar.edu.um.isa.openaleph.domain.enumeration.TipoFuente;
import ar.edu.um.isa.openaleph.service.catalogo.FuenteDeLibros;
import ar.edu.um.isa.openaleph.service.catalogo.ResultadoDeFuente;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Open Library: el catalogo abierto mas grande. Devuelve obras con su titulo, sus
 * autores y su ano de primera publicacion.
 */
@Component
public class OpenLibraryFuente implements FuenteDeLibros {

    private static final Logger log = LoggerFactory.getLogger(OpenLibraryFuente.class);
    private static final String BASE = "https://openlibrary.org";
    private static final int TIMEOUT = 20000;

    private final ClienteHttp cliente;
    private final RegistroDeFuentes registro;

    public OpenLibraryFuente(ClienteHttp cliente, RegistroDeFuentes registro) {
        this.cliente = cliente;
        this.registro = registro;
    }

    @Override
    public String nombre() {
        return "Open Library";
    }

    @Override
    public List<ResultadoDeFuente> buscar(String termino) {
        if (!registro.estaActiva(TipoFuente.OPEN_LIBRARY)) {
            return List.of();
        }
        String url =
            registro.baseUrl(TipoFuente.OPEN_LIBRARY, BASE) +
            "/search.json?q=" +
            ClienteHttp.codificar(termino) +
            "&limit=20&fields=title,author_name,first_publish_year,key,cover_i";
        try {
            JsonNode raiz = cliente.pedir(url, registro.timeoutMs(TipoFuente.OPEN_LIBRARY, TIMEOUT));
            List<ResultadoDeFuente> resultados = new ArrayList<>();
            for (JsonNode doc : raiz.path("docs")) {
                Integer anio = doc.path("first_publish_year").isNumber() ? doc.path("first_publish_year").asInt() : null;
                resultados.add(
                    new ResultadoDeFuente(
                        doc.path("key").asText(null),
                        doc.path("title").asText(null),
                        ClienteHttp.primero(doc.path("author_name")),
                        anio,
                        null,
                        portada(doc.path("cover_i"))
                    )
                );
            }
            return resultados;
        } catch (IOException e) {
            log.warn("Open Library no respondio: {}", e.getMessage());
            return List.of();
        }
    }

    private String portada(JsonNode cover) {
        if (!cover.isNumber()) {
            return null;
        }
        return "https://covers.openlibrary.org/b/id/" + cover.asInt() + "-L.jpg";
    }
}
