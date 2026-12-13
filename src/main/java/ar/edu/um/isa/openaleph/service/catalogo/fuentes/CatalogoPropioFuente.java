package ar.edu.um.isa.openaleph.service.catalogo.fuentes;

import ar.edu.um.isa.openaleph.domain.Autor;
import ar.edu.um.isa.openaleph.domain.Obra;
import ar.edu.um.isa.openaleph.domain.enumeration.TipoFuente;
import ar.edu.um.isa.openaleph.repository.catalogo.CatalogoPropioRepository;
import ar.edu.um.isa.openaleph.service.catalogo.FuenteDeLibros;
import ar.edu.um.isa.openaleph.service.catalogo.ResultadoDeFuente;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * El catalogo propio de Open Aleph. No se llama por HTTP: lee las obras de la base
 * del portal. Es una fuente mas, y por eso sus resultados se unifican con los de las
 * externas de la misma manera.
 */
@Component
public class CatalogoPropioFuente implements FuenteDeLibros {

    private final CatalogoPropioRepository obraRepository;
    private final RegistroDeFuentes registro;

    public CatalogoPropioFuente(CatalogoPropioRepository obraRepository, RegistroDeFuentes registro) {
        this.obraRepository = obraRepository;
        this.registro = registro;
    }

    @Override
    public String nombre() {
        return "Open Aleph";
    }

    @Override
    public List<ResultadoDeFuente> buscar(String termino) {
        if (!registro.estaActiva(TipoFuente.OPEN_ALEPH)) {
            return List.of();
        }
        List<ResultadoDeFuente> resultados = new ArrayList<>();
        for (Obra obra : obraRepository.findAllConAutores()) {
            resultados.add(
                new ResultadoDeFuente(
                    "obra:" + obra.getId(),
                    obra.getTitulo(),
                    autor(obra),
                    obra.getAnioOriginal(),
                    null,
                    obra.getPortadaUrl()
                )
            );
        }
        return resultados;
    }

    private String autor(Obra obra) {
        if (obra.getAutors() == null || obra.getAutors().isEmpty()) {
            return null;
        }
        StringBuilder nombres = new StringBuilder();
        for (Autor autor : obra.getAutors()) {
            if (!nombres.isEmpty()) {
                nombres.append(" / ");
            }
            nombres.append(autor.getNombre());
        }
        return nombres.toString();
    }
}
