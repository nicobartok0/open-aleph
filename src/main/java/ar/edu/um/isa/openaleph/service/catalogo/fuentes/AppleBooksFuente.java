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
 * Apple Books: el catalogo de libros electronicos de Apple. Devuelve el titulo, el
 * autor, la fecha de publicacion y la portada.
 */
@Component
public class AppleBooksFuente implements FuenteDeLibros {

    private static final Logger log = LoggerFactory.getLogger(AppleBooksFuente.class);
    private static final String BASE = "https://itunes.apple.com";
    private static final int TIMEOUT = 20000;

    private final ClienteHttp cliente;
    private final RegistroDeFuentes registro;

    public AppleBooksFuente(ClienteHttp cliente, RegistroDeFuentes registro) {
        this.cliente = cliente;
        this.registro = registro;
    }

    @Override
    public String nombre() {
        return "Apple Books";
    }

    @Override
    public List<ResultadoDeFuente> buscar(String termino) {
        if (!registro.estaActiva(TipoFuente.APPLE_BOOKS)) {
            return List.of();
        }
        String url =
            registro.baseUrl(TipoFuente.APPLE_BOOKS, BASE) + "/search?term=" + ClienteHttp.codificar(termino) + "&media=ebook&limit=20";
        try {
            JsonNode raiz = cliente.pedir(url, registro.timeoutMs(TipoFuente.APPLE_BOOKS, TIMEOUT));
            List<ResultadoDeFuente> resultados = new ArrayList<>();
            for (JsonNode item : raiz.path("results")) {
                String publicacion = item.path("releaseDate").asText(null);
                Integer anio = publicacion != null && publicacion.length() >= 4 ? Integer.valueOf(publicacion.substring(0, 4)) : null;
                resultados.add(
                    new ResultadoDeFuente(
                        item.path("trackId").asText(null),
                        item.path("trackName").asText(null),
                        item.path("artistName").asText(null),
                        anio,
                        null,
                        portada(item.path("artworkUrl100").asText(null))
                    )
                );
            }
            return resultados;
        } catch (IOException e) {
            log.warn("Apple Books no respondio: {}", e.getMessage());
            return List.of();
        }
    }

    /** La portada que devuelve Apple es de 100 px: se pide la grande. */
    private String portada(String url) {
        return url == null ? null : url.replace("100x100", "600x600");
    }
}
