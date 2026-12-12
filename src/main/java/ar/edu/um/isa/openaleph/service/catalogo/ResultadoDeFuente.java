package ar.edu.um.isa.openaleph.service.catalogo;

/**
 * Lo que responde una fuente para una consulta, tal cual lo responde, antes de
 * normalizarlo. Es la materia prima de la unificacion: guardar el resultado crudo
 * es lo que permite despues mostrar de que fuente salio cada obra.
 *
 * @param idRemoto identificador del resultado dentro de la fuente
 * @param titulo titulo tal como lo escribe la fuente
 * @param autor autor tal como lo escribe la fuente
 * @param anio anio de publicacion, si la fuente lo informa
 * @param puntaje relevancia que le asigna la fuente, si la fuente la informa
 * @param portadaUrl donde se puede ver la portada del libro, si la fuente la informa
 */
public record ResultadoDeFuente(String idRemoto, String titulo, String autor, Integer anio, Double puntaje, String portadaUrl) {
    /** Un resultado sin portada, que es lo habitual. */
    public ResultadoDeFuente(String idRemoto, String titulo, String autor, Integer anio, Double puntaje) {
        this(idRemoto, titulo, autor, anio, puntaje, null);
    }
}
