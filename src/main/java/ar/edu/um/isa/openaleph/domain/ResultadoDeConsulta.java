package ar.edu.um.isa.openaleph.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Lo que respondio una fuente para una consulta, tal cual lo respondio.
 *
 * Se guarda en crudo (`tituloCrudo`, `autorCrudo`, `anioCrudo`) y
 * despues de la normalizacion se enlaza con la `obra` que le
 * corresponde. Guardar el crudo es lo que hace auditable la fusion.
 */
@Entity
@Table(name = "resultado_de_consulta")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ResultadoDeConsulta implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /**
     * Identificador del resultado dentro de la fuente.
     */
    @NotNull
    @Size(max = 120)
    @Column(name = "id_remoto", length = 120, nullable = false)
    private String idRemoto;

    /**
     * Titulo tal como lo devolvio la fuente.
     */
    @NotNull
    @Size(max = 300)
    @Column(name = "titulo_crudo", length = 300, nullable = false)
    private String tituloCrudo;

    /**
     * Autor tal como lo devolvio la fuente.
     */
    @Size(max = 300)
    @Column(name = "autor_crudo", length = 300)
    private String autorCrudo;

    @Column(name = "anio_crudo")
    private Integer anioCrudo;

    /**
     * Puntaje de relevancia que asigno la fuente.
     */
    @DecimalMin(value = "0")
    @DecimalMax(value = "1")
    @Column(name = "puntaje")
    private Double puntaje;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "usuario", "resultados" }, allowSetters = true)
    private Consulta consulta;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "edicions", "resultados" }, allowSetters = true)
    private Fuente fuente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "autors", "edicions", "resultados" }, allowSetters = true)
    private Obra obra;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ResultadoDeConsulta id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIdRemoto() {
        return this.idRemoto;
    }

    public ResultadoDeConsulta idRemoto(String idRemoto) {
        this.setIdRemoto(idRemoto);
        return this;
    }

    public void setIdRemoto(String idRemoto) {
        this.idRemoto = idRemoto;
    }

    public String getTituloCrudo() {
        return this.tituloCrudo;
    }

    public ResultadoDeConsulta tituloCrudo(String tituloCrudo) {
        this.setTituloCrudo(tituloCrudo);
        return this;
    }

    public void setTituloCrudo(String tituloCrudo) {
        this.tituloCrudo = tituloCrudo;
    }

    public String getAutorCrudo() {
        return this.autorCrudo;
    }

    public ResultadoDeConsulta autorCrudo(String autorCrudo) {
        this.setAutorCrudo(autorCrudo);
        return this;
    }

    public void setAutorCrudo(String autorCrudo) {
        this.autorCrudo = autorCrudo;
    }

    public Integer getAnioCrudo() {
        return this.anioCrudo;
    }

    public ResultadoDeConsulta anioCrudo(Integer anioCrudo) {
        this.setAnioCrudo(anioCrudo);
        return this;
    }

    public void setAnioCrudo(Integer anioCrudo) {
        this.anioCrudo = anioCrudo;
    }

    public Double getPuntaje() {
        return this.puntaje;
    }

    public ResultadoDeConsulta puntaje(Double puntaje) {
        this.setPuntaje(puntaje);
        return this;
    }

    public void setPuntaje(Double puntaje) {
        this.puntaje = puntaje;
    }

    public Consulta getConsulta() {
        return this.consulta;
    }

    public void setConsulta(Consulta consulta) {
        this.consulta = consulta;
    }

    public ResultadoDeConsulta consulta(Consulta consulta) {
        this.setConsulta(consulta);
        return this;
    }

    public Fuente getFuente() {
        return this.fuente;
    }

    public void setFuente(Fuente fuente) {
        this.fuente = fuente;
    }

    public ResultadoDeConsulta fuente(Fuente fuente) {
        this.setFuente(fuente);
        return this;
    }

    public Obra getObra() {
        return this.obra;
    }

    public void setObra(Obra obra) {
        this.obra = obra;
    }

    public ResultadoDeConsulta obra(Obra obra) {
        this.setObra(obra);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ResultadoDeConsulta)) {
            return false;
        }
        return getId() != null && getId().equals(((ResultadoDeConsulta) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ResultadoDeConsulta{" +
            "id=" + getId() +
            ", idRemoto='" + getIdRemoto() + "'" +
            ", tituloCrudo='" + getTituloCrudo() + "'" +
            ", autorCrudo='" + getAutorCrudo() + "'" +
            ", anioCrudo=" + getAnioCrudo() +
            ", puntaje=" + getPuntaje() +
            "}";
    }
}
