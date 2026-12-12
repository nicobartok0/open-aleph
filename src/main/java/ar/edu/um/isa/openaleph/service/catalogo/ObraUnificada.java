package ar.edu.um.isa.openaleph.service.catalogo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Una obra ya unificada: lo que el portal muestra en un recuadro, con las fuentes de
 * las que vino. No es la entidad persistida, es la vista de una busqueda.
 */
public class ObraUnificada {

    private final String titulo;
    private final String tituloNormalizado;
    private final String autor;
    private final String autorNormalizado;

    private Integer anio;
    private String portadaUrl;

    /** Las fuentes de las que vino la obra, ordenadas por la posicion de la fuente. */
    private final Map<Integer, FuenteEncontrada> fuentes = new TreeMap<>();

    public ObraUnificada(String titulo, String tituloNormalizado, String autor, String autorNormalizado) {
        this.titulo = titulo;
        this.tituloNormalizado = tituloNormalizado;
        this.autor = autor;
        this.autorNormalizado = autorNormalizado;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getTituloNormalizado() {
        return tituloNormalizado;
    }

    public String getAutor() {
        return autor;
    }

    public String getAutorNormalizado() {
        return autorNormalizado;
    }

    /** El anio mas bajo de los queugobron las fuentes: el de la primera publicacion. */
    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    /** La portada de la primera fuente que trajo la obra. */
    public String getPortadaUrl() {
        return portadaUrl;
    }

    public void setPortadaUrl(String portadaUrl) {
        this.portadaUrl = portadaUrl;
    }

    /** Las fuentes de las que vino la obra. */
    public List<FuenteEncontrada> getFuentes() {
        return new ArrayList<>(fuentes.values());
    }

    void agregarFuente(int posicion, FuenteEncontrada fuente) {
        fuentes.put(posicion, fuente);
    }
}
