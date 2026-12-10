package ar.edu.um.isa.openaleph.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Una busqueda hecha en el portal. Se guarda entera para poder medir
 * el comportamiento del buscador y para auditar que se consulto a cada
 * fuente y con que resultado.
 */
@Entity
@Table(name = "consulta")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Consulta implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /**
     * Texto que busco el usuario.
     */
    @NotNull
    @Size(max = 200)
    @Column(name = "termino", length = 200, nullable = false)
    private String termino;

    @NotNull
    @Column(name = "ejecutada_en", nullable = false)
    private Instant ejecutadaEn;

    /**
     * Cuanto tardo la consulta completa.
     */
    @Min(value = 0)
    @Max(value = 600000)
    @Column(name = "duracion_ms")
    private Integer duracionMs;

    /**
     * Resultados crudos que devolvieron todas las fuentes juntas.
     */
    @Min(value = 0)
    @Column(name = "cantidad_total")
    private Integer cantidadTotal;

    /**
     * Resultados despues de fusionar las obras repetidas.
     */
    @Min(value = 0)
    @Column(name = "cantidad_fusionada")
    private Integer cantidadFusionada;

    /**
     * False si alguna fuente fallo. La busqueda igual devuelve resultados parciales.
     */
    @NotNull
    @Column(name = "exito", nullable = false)
    private Boolean exito;

    @ManyToOne(fetch = FetchType.LAZY)
    private User usuario;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "consulta")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "consulta", "fuente", "obra" }, allowSetters = true)
    private Set<ResultadoDeConsulta> resultados = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Consulta id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTermino() {
        return this.termino;
    }

    public Consulta termino(String termino) {
        this.setTermino(termino);
        return this;
    }

    public void setTermino(String termino) {
        this.termino = termino;
    }

    public Instant getEjecutadaEn() {
        return this.ejecutadaEn;
    }

    public Consulta ejecutadaEn(Instant ejecutadaEn) {
        this.setEjecutadaEn(ejecutadaEn);
        return this;
    }

    public void setEjecutadaEn(Instant ejecutadaEn) {
        this.ejecutadaEn = ejecutadaEn;
    }

    public Integer getDuracionMs() {
        return this.duracionMs;
    }

    public Consulta duracionMs(Integer duracionMs) {
        this.setDuracionMs(duracionMs);
        return this;
    }

    public void setDuracionMs(Integer duracionMs) {
        this.duracionMs = duracionMs;
    }

    public Integer getCantidadTotal() {
        return this.cantidadTotal;
    }

    public Consulta cantidadTotal(Integer cantidadTotal) {
        this.setCantidadTotal(cantidadTotal);
        return this;
    }

    public void setCantidadTotal(Integer cantidadTotal) {
        this.cantidadTotal = cantidadTotal;
    }

    public Integer getCantidadFusionada() {
        return this.cantidadFusionada;
    }

    public Consulta cantidadFusionada(Integer cantidadFusionada) {
        this.setCantidadFusionada(cantidadFusionada);
        return this;
    }

    public void setCantidadFusionada(Integer cantidadFusionada) {
        this.cantidadFusionada = cantidadFusionada;
    }

    public Boolean getExito() {
        return this.exito;
    }

    public Consulta exito(Boolean exito) {
        this.setExito(exito);
        return this;
    }

    public void setExito(Boolean exito) {
        this.exito = exito;
    }

    public User getUsuario() {
        return this.usuario;
    }

    public void setUsuario(User user) {
        this.usuario = user;
    }

    public Consulta usuario(User user) {
        this.setUsuario(user);
        return this;
    }

    public Set<ResultadoDeConsulta> getResultados() {
        return this.resultados;
    }

    public void setResultados(Set<ResultadoDeConsulta> resultadoDeConsultas) {
        if (this.resultados != null) {
            this.resultados.forEach(i -> i.setConsulta(null));
        }
        if (resultadoDeConsultas != null) {
            resultadoDeConsultas.forEach(i -> i.setConsulta(this));
        }
        this.resultados = resultadoDeConsultas;
    }

    public Consulta resultados(Set<ResultadoDeConsulta> resultadoDeConsultas) {
        this.setResultados(resultadoDeConsultas);
        return this;
    }

    public Consulta addResultado(ResultadoDeConsulta resultadoDeConsulta) {
        this.resultados.add(resultadoDeConsulta);
        resultadoDeConsulta.setConsulta(this);
        return this;
    }

    public Consulta removeResultado(ResultadoDeConsulta resultadoDeConsulta) {
        this.resultados.remove(resultadoDeConsulta);
        resultadoDeConsulta.setConsulta(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Consulta)) {
            return false;
        }
        return getId() != null && getId().equals(((Consulta) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Consulta{" +
            "id=" + getId() +
            ", termino='" + getTermino() + "'" +
            ", ejecutadaEn='" + getEjecutadaEn() + "'" +
            ", duracionMs=" + getDuracionMs() +
            ", cantidadTotal=" + getCantidadTotal() +
            ", cantidadFusionada=" + getCantidadFusionada() +
            ", exito='" + getExito() + "'" +
            "}";
    }
}
