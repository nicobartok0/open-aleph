package ar.edu.um.isa.openaleph.service.catalogo;

/**
 * De que fuente vino una de las apariciones de una obra.
 *
 * @param nombre nombre de la fuente
 * @param idRemoto identificador del resultado dentro de esa fuente
 * @param puntaje relevancia que le asigno la fuente
 */
public record FuenteEncontrada(String nombre, String idRemoto, Double puntaje) {}
