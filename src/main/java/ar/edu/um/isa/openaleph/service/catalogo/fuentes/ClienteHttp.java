package ar.edu.um.isa.openaleph.service.catalogo.fuentes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.stereotype.Component;

/**
 * Cliente HTTP mínimo para las fuentes externas. Cada fuente tiene su propio tiempo
 * maximo de espera, para que una fuente lenta no arrastre a la busqueda.
 */
@Component
public class ClienteHttp {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final HttpClient http = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();

    /**
     * Pide una URL y devuelve el JSON de la respuesta.
     *
     * @param url la direccion a pedir
     * @param timeoutMs el tiempo maximo de espera
     * @return el arbol JSON de la respuesta
     * @throws IOException si la fuente no contesta o devuelve algo que no es JSON
     */
    JsonNode pedir(String url, int timeoutMs) throws IOException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofMillis(timeoutMs))
            .header("Accept", "application/json")
            .header("User-Agent", "OpenAleph/1.0 (Ingenieria de Software Aplicada, UM)")
            .GET()
            .build();
        try {
            HttpResponse<String> respuesta = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (respuesta.statusCode() / 100 != 2) {
                throw new IOException("la fuente respondio " + respuesta.statusCode());
            }
            return MAPPER.readTree(respuesta.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("la consulta se interrumpio", e);
        }
    }

    /** Un termino listo para poner en una URL. */
    static String codificar(String termino) {
        return URLEncoder.encode(termino, StandardCharsets.UTF_8);
    }

    /** El primer elemento de un arreglo de textos, o vacio si no hay. */
    static String primero(JsonNode arreglo) {
        if (arreglo != null && arreglo.isArray() && !arreglo.isEmpty()) {
            return arreglo.get(0).asText(null);
        }
        return null;
    }
}
