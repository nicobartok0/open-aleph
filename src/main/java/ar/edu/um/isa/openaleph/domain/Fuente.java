package ar.edu.um.isa.openaleph.domain;

import ar.edu.um.isa.openaleph.domain.enumeration.TipoFuente;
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
 * Un catalogo que consulta el portal. Puede ser una API externa
 * (Open Library, Apple Books, Internet Archive) o la propia biblioteca
 * de Open Aleph, que tambien se modela como una fuente.
 *
 * `tipo` identifica el adaptador de codigo que sabe hablarle: agregar
 * una API nueva es agregar una fila aqui, no cambiar el esquema.
 */
@Entity
@Table(name = "fuente")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Fuente implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /**
     * Nombre visible de la fuente en la interfaz.
     */
    @NotNull
    @Size(max = 60)
    @Column(name = "nombre", length = 60, nullable = false)
    private String nombre;

    /**
     * Determina que adaptador se usa para consultarla. Uno por tipo.
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, unique = true)
    private TipoFuente tipo;

    /**
     * URL base de la API. Nulo para la fuente propia (Open Aleph).
     */
    @Size(max = 500)
    @Column(name = "api_url", length = 500)
    private String apiUrl;

    /**
     * Si la fuente participa de las consultas.
     */
    @NotNull
    @Column(name = "activa", nullable = false)
    private Boolean activa;

    /**
     * Milisegundos que se espera su respuesta antes de abandonar. Nulo si no aplica.
     */
    @Min(value = 500)
    @Max(value = 30000)
    @Column(name = "timeout_ms")
    private Integer timeoutMs;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "fuente")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "obra", "fuente", "ejemplars" }, allowSetters = true)
    private Set<Edicion> edicions = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "fuente")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "consulta", "fuente", "obra" }, allowSetters = true)
    private Set<ResultadoDeConsulta> resultados = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Fuente id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return this.nombre;
    }

    public Fuente nombre(String nombre) {
        this.setNombre(nombre);
        return this;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoFuente getTipo() {
        return this.tipo;
    }

    public Fuente tipo(TipoFuente tipo) {
        this.setTipo(tipo);
        return this;
    }

    public void setTipo(TipoFuente tipo) {
        this.tipo = tipo;
    }

    public String getApiUrl() {
        return this.apiUrl;
    }

    public Fuente apiUrl(String apiUrl) {
        this.setApiUrl(apiUrl);
        return this;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public Boolean getActiva() {
        return this.activa;
    }

    public Fuente activa(Boolean activa) {
        this.setActiva(activa);
        return this;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public Integer getTimeoutMs() {
        return this.timeoutMs;
    }

    public Fuente timeoutMs(Integer timeoutMs) {
        this.setTimeoutMs(timeoutMs);
        return this;
    }

    public void setTimeoutMs(Integer timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public Set<Edicion> getEdicions() {
        return this.edicions;
    }

    public void setEdicions(Set<Edicion> edicions) {
        if (this.edicions != null) {
            this.edicions.forEach(i -> i.setFuente(null));
        }
        if (edicions != null) {
            edicions.forEach(i -> i.setFuente(this));
        }
        this.edicions = edicions;
    }

    public Fuente edicions(Set<Edicion> edicions) {
        this.setEdicions(edicions);
        return this;
    }

    public Fuente addEdicion(Edicion edicion) {
        this.edicions.add(edicion);
        edicion.setFuente(this);
        return this;
    }

    public Fuente removeEdicion(Edicion edicion) {
        this.edicions.remove(edicion);
        edicion.setFuente(null);
        return this;
    }

    public Set<ResultadoDeConsulta> getResultados() {
        return this.resultados;
    }

    public void setResultados(Set<ResultadoDeConsulta> resultadoDeConsultas) {
        if (this.resultados != null) {
            this.resultados.forEach(i -> i.setFuente(null));
        }
        if (resultadoDeConsultas != null) {
            resultadoDeConsultas.forEach(i -> i.setFuente(this));
        }
        this.resultados = resultadoDeConsultas;
    }

    public Fuente resultados(Set<ResultadoDeConsulta> resultadoDeConsultas) {
        this.setResultados(resultadoDeConsultas);
        return this;
    }

    public Fuente addResultado(ResultadoDeConsulta resultadoDeConsulta) {
        this.resultados.add(resultadoDeConsulta);
        resultadoDeConsulta.setFuente(this);
        return this;
    }

    public Fuente removeResultado(ResultadoDeConsulta resultadoDeConsulta) {
        this.resultados.remove(resultadoDeConsulta);
        resultadoDeConsulta.setFuente(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Fuente)) {
            return false;
        }
        return getId() != null && getId().equals(((Fuente) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Fuente{" +
            "id=" + getId() +
            ", nombre='" + getNombre() + "'" +
            ", tipo='" + getTipo() + "'" +
            ", apiUrl='" + getApiUrl() + "'" +
            ", activa='" + getActiva() + "'" +
            ", timeoutMs=" + getTimeoutMs() +
            "}";
    }
}
