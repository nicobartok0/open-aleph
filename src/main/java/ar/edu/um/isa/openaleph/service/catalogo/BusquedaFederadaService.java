package ar.edu.um.isa.openaleph.service.catalogo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * La regla de la busqueda federada (spec 001).
 *
 * Consulta a todas las fuentes y unifica sus resultados: dos resultados son la misma
 * obra cuando su titulo canonico y su autor canonico coinciden. Las obras se avisan a
 * medida que se encuentran, sin esperar a que terminen las demas fuentes, y una fuente
 * que falla o tarda no impide ver lo que ya se encontro.
 */
@Service
public class BusquedaFederadaService {

    private static final Logger log = LoggerFactory.getLogger(BusquedaFederadaService.class);

    private final List<FuenteDeLibros> fuentes;
    private final Normalizador normalizador;

    /** Spring usa este constructor: las fuentes se inyectan solas. */
    @Autowired
    public BusquedaFederadaService(List<FuenteDeLibros> fuentes) {
        this(fuentes, new Normalizador());
    }

    BusquedaFederadaService(List<FuenteDeLibros> fuentes, Normalizador normalizador) {
        this.fuentes = List.copyOf(fuentes);
        this.normalizador = normalizador;
    }

    /**
     * Busca un termino en todas las fuentes y unifica lo que devuelven.
     *
     * @param termino lo que se busca
     * @param alEncontrar se avisa cada vez que aparece o cambia una obra
     * @return las obras unificadas, en el orden en que aparecieron
     */
    public List<ObraUnificada> buscar(String termino, ConsumidorDeObras alEncontrar) {
        List<ObraUnificada> obras = Collections.synchronizedList(new ArrayList<>());
        String terminoNormalizado = normalizador.tituloCanonico(termino);

        List<CompletableFuture<Void>> consultas = new ArrayList<>();
        for (int posicion = 0; posicion < fuentes.size(); posicion++) {
            int indice = posicion;
            FuenteDeLibros fuente = fuentes.get(posicion);
            consultas.add(
                CompletableFuture.runAsync(() -> {
                    List<ResultadoDeFuente> resultados;
                    try {
                        resultados = fuente.buscar(termino);
                    } catch (Exception e) {
                        log.warn("La fuente {} no respondio: {}", fuente.nombre(), e.getMessage());
                        return;
                    }
                    synchronized (obras) {
                        for (ResultadoDeFuente resultado : resultados) {
                            if (!coincideConElTermino(resultado, terminoNormalizado)) {
                                continue;
                            }
                            ObraUnificada obra = unificar(obras, resultado, indice, fuente.nombre());
                            try {
                                alEncontrar.onObra(obra);
                            } catch (Exception e) {
                                log.warn("No se pudo avisar la obra {}: {}", obra.getTitulo(), e.getMessage());
                            }
                        }
                    }
                })
            );
        }

        CompletableFuture.allOf(consultas.toArray(new CompletableFuture[0])).join();
        return new ArrayList<>(obras);
    }

    /**
     * Si el resultado es del termino buscado. Las fuentes devuelven tambien cosas que
     * no son del termino, y el portal las descarta. Un resultado cuyo titulo no se
     * puede identificar no se puede descartar, asi que se muestra solo.
     */
    private boolean coincideConElTermino(ResultadoDeFuente resultado, String terminoNormalizado) {
        if (terminoNormalizado.isEmpty()) {
            return true;
        }
        String titulo = normalizador.tituloCanonico(resultado.titulo());
        if (titulo.isEmpty()) {
            return true;
        }
        if (titulo.contains(terminoNormalizado)) {
            return true;
        }
        String autor = normalizador.autorCanonico(resultado.autor());
        return !autor.isEmpty() && autor.contains(terminoNormalizado);
    }

    /**
     * Busca la obra a la que pertenece el resultado y la crea si no existia. Dos
     * resultados son la misma obra cuando su titulo canonico coincide y su autor
     * canonico es compatible. Si el autor canonico esta vacio, la obra no se une con
     * ninguna otra.
     */
    private ObraUnificada unificar(List<ObraUnificada> obras, ResultadoDeFuente resultado, int posicion, String nombreFuente) {
        String tituloNormalizado = normalizador.tituloCanonico(resultado.titulo());
        String autorNormalizado = normalizador.autorCanonico(resultado.autor());

        ObraUnificada obra = null;
        if (!tituloNormalizado.isEmpty() && !autorNormalizado.isEmpty()) {
            obra = obras
                .stream()
                .filter(o -> tituloNormalizado.equals(o.getTituloNormalizado()))
                .filter(o -> normalizador.autoresCompatibles(o.getAutorNormalizado(), autorNormalizado))
                .findFirst()
                .orElse(null);
        }
        if (obra == null) {
            obra = new ObraUnificada(resultado.titulo(), tituloNormalizado, resultado.autor(), autorNormalizado);
            obras.add(obra);
        }

        obra.agregarFuente(posicion, new FuenteEncontrada(nombreFuente, resultado.idRemoto(), resultado.puntaje()));

        if (resultado.anio() != null && (obra.getAnio() == null || resultado.anio() < obra.getAnio())) {
            obra.setAnio(resultado.anio());
        }
        if (obra.getPortadaUrl() == null && resultado.portadaUrl() != null) {
            obra.setPortadaUrl(resultado.portadaUrl());
        }
        return obra;
    }
}
