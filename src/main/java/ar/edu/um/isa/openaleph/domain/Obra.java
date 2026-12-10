package ar.edu.um.isa.openaleph.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Una obra, en el sentido en que la entiende el dominio: el libro que
 * el usuario busca, no la edicion concreta ni el archivo digital.
 *
 * La misma obra puede existir en varias fuentes con titulos distintos
 * (\"Noches Blancas\" en Open Library, \"Las noches blancas\" en Internet
 * Archive). Por eso existe `tituloNormalizado`: es la clave con la que
 * el portal decide que dos resultados son la misma obra.
 */
@Entity
@Table(name = "obra")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Obra implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /**
     * Titulo tal como lo publica la fuente.
     */
    @NotNull
    @Size(max = 300)
    @Column(name = "titulo", length = 300, nullable = false)
    private String titulo;

    /**
     * Titulo normalizado: sin tildes, sin puntuacion y sin palabras vacias. Es la clave de fusion.
     */
    @NotNull
    @Size(max = 300)
    @Column(name = "titulo_normalizado", length = 300, nullable = false)
    private String tituloNormalizado;

    /**
     * Anio de la primera publicacion de la obra.
     */
    @Min(value = -3000)
    @Max(value = 2200)
    @Column(name = "anio_original")
    private Integer anioOriginal;

    /**
     * Sinopsis o descripcion, si la fuente la ofrece.
     */
    @Size(max = 4000)
    @Column(name = "sinopsis", length = 4000)
    private String sinopsis;

    /**
     * URL de la portada del libro.
     */
    @Size(max = 500)
    @Column(name = "portada_url", length = 500)
    private String portadaUrl;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rel_obra__autor", joinColumns = @JoinColumn(name = "obra_id"), inverseJoinColumns = @JoinColumn(name = "autor_id"))
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "obras" }, allowSetters = true)
    private Set<Autor> autors = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "obra")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "obra", "fuente", "ejemplars" }, allowSetters = true)
    private Set<Edicion> edicions = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "obra")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "consulta", "fuente", "obra" }, allowSetters = true)
    private Set<ResultadoDeConsulta> resultados = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Obra id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return this.titulo;
    }

    public Obra titulo(String titulo) {
        this.setTitulo(titulo);
        return this;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTituloNormalizado() {
        return this.tituloNormalizado;
    }

    public Obra tituloNormalizado(String tituloNormalizado) {
        this.setTituloNormalizado(tituloNormalizado);
        return this;
    }

    public void setTituloNormalizado(String tituloNormalizado) {
        this.tituloNormalizado = tituloNormalizado;
    }

    public Integer getAnioOriginal() {
        return this.anioOriginal;
    }

    public Obra anioOriginal(Integer anioOriginal) {
        this.setAnioOriginal(anioOriginal);
        return this;
    }

    public void setAnioOriginal(Integer anioOriginal) {
        this.anioOriginal = anioOriginal;
    }

    public String getSinopsis() {
        return this.sinopsis;
    }

    public Obra sinopsis(String sinopsis) {
        this.setSinopsis(sinopsis);
        return this;
    }

    public void setSinopsis(String sinopsis) {
        this.sinopsis = sinopsis;
    }

    public String getPortadaUrl() {
        return this.portadaUrl;
    }

    public Obra portadaUrl(String portadaUrl) {
        this.setPortadaUrl(portadaUrl);
        return this;
    }

    public void setPortadaUrl(String portadaUrl) {
        this.portadaUrl = portadaUrl;
    }

    public Set<Autor> getAutors() {
        return this.autors;
    }

    public void setAutors(Set<Autor> autors) {
        this.autors = autors;
    }

    public Obra autors(Set<Autor> autors) {
        this.setAutors(autors);
        return this;
    }

    public Obra addAutor(Autor autor) {
        this.autors.add(autor);
        return this;
    }

    public Obra removeAutor(Autor autor) {
        this.autors.remove(autor);
        return this;
    }

    public Set<Edicion> getEdicions() {
        return this.edicions;
    }

    public void setEdicions(Set<Edicion> edicions) {
        if (this.edicions != null) {
            this.edicions.forEach(i -> i.setObra(null));
        }
        if (edicions != null) {
            edicions.forEach(i -> i.setObra(this));
        }
        this.edicions = edicions;
    }

    public Obra edicions(Set<Edicion> edicions) {
        this.setEdicions(edicions);
        return this;
    }

    public Obra addEdicion(Edicion edicion) {
        this.edicions.add(edicion);
        edicion.setObra(this);
        return this;
    }

    public Obra removeEdicion(Edicion edicion) {
        this.edicions.remove(edicion);
        edicion.setObra(null);
        return this;
    }

    public Set<ResultadoDeConsulta> getResultados() {
        return this.resultados;
    }

    public void setResultados(Set<ResultadoDeConsulta> resultadoDeConsultas) {
        if (this.resultados != null) {
            this.resultados.forEach(i -> i.setObra(null));
        }
        if (resultadoDeConsultas != null) {
            resultadoDeConsultas.forEach(i -> i.setObra(this));
        }
        this.resultados = resultadoDeConsultas;
    }

    public Obra resultados(Set<ResultadoDeConsulta> resultadoDeConsultas) {
        this.setResultados(resultadoDeConsultas);
        return this;
    }

    public Obra addResultado(ResultadoDeConsulta resultadoDeConsulta) {
        this.resultados.add(resultadoDeConsulta);
        resultadoDeConsulta.setObra(this);
        return this;
    }

    public Obra removeResultado(ResultadoDeConsulta resultadoDeConsulta) {
        this.resultados.remove(resultadoDeConsulta);
        resultadoDeConsulta.setObra(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Obra)) {
            return false;
        }
        return getId() != null && getId().equals(((Obra) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Obra{" +
            "id=" + getId() +
            ", titulo='" + getTitulo() + "'" +
            ", tituloNormalizado='" + getTituloNormalizado() + "'" +
            ", anioOriginal=" + getAnioOriginal() +
            ", sinopsis='" + getSinopsis() + "'" +
            ", portadaUrl='" + getPortadaUrl() + "'" +
            "}";
    }
}
