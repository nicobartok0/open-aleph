package ar.edu.um.isa.openaleph.web.rest.catalogo;

import ar.edu.um.isa.openaleph.service.catalogo.BusquedaFederadaService;
import ar.edu.um.isa.openaleph.service.catalogo.ObraUnificada;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * La busqueda del portal (spec 001).
 *
 * Hay dos formas de pedirla:
 *
 * - /busqueda responde en streaming: cada obra se manda en el momento en que se
 *   encuentra, sin esperar a que terminen las demas fuentes.
 * - /busqueda/completa responde de una sola vez con toda la lista. La usa el modo
 *   sin conexion, que necesita guardar una respuesta entera.
 */
@RestController
@RequestMapping("/api/catalogo")
public class BusquedaResource {

    private static final Logger log = LoggerFactory.getLogger(BusquedaResource.class);

    /** Sin limite de tiempo: una busqueda puede tardar lo que tarde la fuente mas lenta. */
    private static final long SIN_TIMEOUT = 0L;

    private final BusquedaFederadaService busquedaService;

    public BusquedaResource(BusquedaFederadaService busquedaService) {
        this.busquedaService = busquedaService;
    }

    /**
     * La busqueda en streaming.
     *
     * @param termino lo que se busca
     * @return un flujo de eventos con las obras a medida que aparecen
     */
    @GetMapping(value = "/busqueda", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter buscar(@RequestParam String termino) {
        SseEmitter emitter = new SseEmitter(SIN_TIMEOUT);

        // La busqueda se corre aparte: si corriera en el hilo de la peticion, el
        // navegador no recibiria nada hasta que terminaran todas las fuentes.
        CompletableFuture.runAsync(() -> {
            try {
                busquedaService.buscar(termino, obra -> enviar(emitter, obra));
                emitter.complete();
            } catch (Exception e) {
                log.warn("La busqueda de \"{}\" fallo: {}", termino, e.getMessage());
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    /**
     * La busqueda completa, de una sola vez.
     *
     * @param termino lo que se busca
     * @return todas las obras unificadas
     */
    @GetMapping("/busqueda/completa")
    public List<ObraUnificada> buscarCompleta(@RequestParam String termino) {
        return busquedaService.buscar(termino, obra -> {});
    }

    private void enviar(SseEmitter emitter, ObraUnificada obra) {
        try {
            emitter.send(SseEmitter.event().name("obra").data(obra));
        } catch (Exception e) {
            log.warn("No se pudo enviar la obra {}: {}", obra.getTitulo(), e.getMessage());
        }
    }
}
