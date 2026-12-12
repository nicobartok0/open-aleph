package ar.edu.um.isa.openaleph.service.catalogo;

import java.util.List;

/**
 * Una fuente de la que el portal obtiene resultados: una API externa o el catalogo
 * propio. Cada fuente es independiente de las demas y responde con su propio formato.
 */
public interface FuenteDeLibros {
    /** Nombre con el que la fuente se muestra en la respuesta. */
    String nombre();

    /**
     * Busca un termino en la fuente.
     *
     * @param termino lo que se busca
     * @return los resultados crudos de la fuente
     */
    List<ResultadoDeFuente> buscar(String termino);
}
