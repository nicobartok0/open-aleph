package ar.edu.um.isa.openaleph.service.catalogo.fuentes;

import ar.edu.um.isa.openaleph.domain.Fuente;
import ar.edu.um.isa.openaleph.domain.enumeration.TipoFuente;
import ar.edu.um.isa.openaleph.repository.FuenteRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * El registro de fuentes: que fuentes consulta el portal, de donde saca cada una su
 * direccion y si esta activa. Vive en la tabla de fuentes, que se llena desde el
 * seed, y no en el codigo: agregar una fuente es agregar una fila.
 */
@Component
public class RegistroDeFuentes {

    private final FuenteRepository fuenteRepository;

    public RegistroDeFuentes(FuenteRepository fuenteRepository) {
        this.fuenteRepository = fuenteRepository;
    }

    /** La fila de la fuente, si esta. */
    public Optional<Fuente> buscar(TipoFuente tipo) {
        return fuenteRepository
            .findAll()
            .stream()
            .filter(f -> f.getTipo() == tipo)
            .findFirst();
    }

    /** Si la fuente participa de las busquedas. */
    public boolean estaActiva(TipoFuente tipo) {
        return buscar(tipo).map(Fuente::getActiva).orElse(false);
    }

    /**
     * La direccion base de la fuente. Si la fila no la tiene, se usa la que conoce
     * el adaptador.
     */
    public String baseUrl(TipoFuente tipo, String porDefecto) {
        return buscar(tipo)
            .map(Fuente::getApiUrl)
            .filter(url -> url != null && !url.isBlank())
            .orElse(porDefecto);
    }

    /** El tiempo maximo de espera de la fuente, en milisegundos. */
    public int timeoutMs(TipoFuente tipo, int porDefecto) {
        return buscar(tipo)
            .map(Fuente::getTimeoutMs)
            .filter(timeout -> timeout != null && timeout > 0)
            .orElse(porDefecto);
    }
}
