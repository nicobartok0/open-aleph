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
 * Internet Archive: donde estan los textos completos de las obras de dominio publico.
 * Devuelve el identificador del documento, su titulo, su autor y su ano.
 */
@Component
public class InternetArchiveFuente implements FuenteDeLibros {

    private static final Logger log = LoggerFactory.getLogger(InternetArchiveFuente.class);
    private static final String BASE = "https://archive.org";
    private static final int TIMEOUT = 20000;

    private final ClienteHttp cliente;
    private final RegistroDeFuentes registro;

    public InternetArchiveFuente(ClienteHttp cliente, RegistroDeFuentes registro) {
        this.cliente = cliente;
        this.registro = registro;
    }

    @Override
    public String nombre() {
        return "Internet Archive";
    }

    @Override
    public List<ResultadoDeFuente> buscar(String termino) {
        if (!registro.estaActiva(TipoFuente.INTERNET_ARCHIVE)) {
            return List.of();
        }
        String url =
            registro.baseUrl(TipoFuente.INTERNET_ARCHIVE, BASE) +
            "/advancedsearch.php?q=" +
            ClienteHttp.codificar(termino) +
            "&fl[]=identifier&fl[]=title&fl[]=creator&fl[]=year&rows=20&output=json";
        try {
            JsonNode raiz = cliente.pedir(url, registro.timeoutMs(TipoFuente.INTERNET_ARCHIVE, TIMEOUT));
            List<ResultadoDeFuente> resultados = new ArrayList<>();
            for (JsonNode doc : raiz.path("response").path("docs")) {
                String identificador = doc.path("identifier").asText(null);
                Integer anio = doc.path("year").isNumber() ? doc.path("year").asInt() : null;
                resultados.add(
                    new ResultadoDeFuente(
                        identificador,
                        doc.path("title").asText(null),
                        doc.path("creator").asText(null),
                        anio,
                        null,
                        identificador == null ? null : "https://archive.org/download/" + identificador + "/__ia_thumb.jpg"
                    )
                );
            }
            return resultados;
        } catch (IOException e) {
            log.warn("Internet Archive no respondio: {}", e.getMessage());
            return List.of();
        }
    }
}
