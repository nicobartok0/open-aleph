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
 * Quien escribio la obra. Se referencia por nombre normalizado para
 * poder reconocer al mismo autor escrito de distintas formas
 * (\"Dostoievski\" / \"Fiodor Dostoievski\" / \"Фёдор Достоевский\").
 */
@Entity
@Table(name = "autor")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Autor implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /**
     * Nombre tal como lo publica la fuente.
     */
    @NotNull
    @Size(max = 200)
    @Column(name = "nombre", length = 200, nullable = false)
    private String nombre;

    /**
     * Nombre normalizado: es la clave de fusion de autores.
     */
    @NotNull
    @Size(max = 200)
    @Column(name = "nombre_normalizado", length = 200, nullable = false)
    private String nombreNormalizado;

    @Min(value = -3000)
    @Max(value = 2200)
    @Column(name = "anio_nacimiento")
    private Integer anioNacimiento;

    @Min(value = -3000)
    @Max(value = 2200)
    @Column(name = "anio_fallecimiento")
    private Integer anioFallecimiento;

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "autors")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "autors", "edicions", "resultados" }, allowSetters = true)
    private Set<Obra> obras = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Autor id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return this.nombre;
    }

    public Autor nombre(String nombre) {
        this.setNombre(nombre);
        return this;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNombreNormalizado() {
        return this.nombreNormalizado;
    }

    public Autor nombreNormalizado(String nombreNormalizado) {
        this.setNombreNormalizado(nombreNormalizado);
        return this;
    }

    public void setNombreNormalizado(String nombreNormalizado) {
        this.nombreNormalizado = nombreNormalizado;
    }

    public Integer getAnioNacimiento() {
        return this.anioNacimiento;
    }

    public Autor anioNacimiento(Integer anioNacimiento) {
        this.setAnioNacimiento(anioNacimiento);
        return this;
    }

    public void setAnioNacimiento(Integer anioNacimiento) {
        this.anioNacimiento = anioNacimiento;
    }

    public Integer getAnioFallecimiento() {
        return this.anioFallecimiento;
    }

    public Autor anioFallecimiento(Integer anioFallecimiento) {
        this.setAnioFallecimiento(anioFallecimiento);
        return this;
    }

    public void setAnioFallecimiento(Integer anioFallecimiento) {
        this.anioFallecimiento = anioFallecimiento;
    }

    public Set<Obra> getObras() {
        return this.obras;
    }

    public void setObras(Set<Obra> obras) {
        if (this.obras != null) {
            this.obras.forEach(i -> i.removeAutor(this));
        }
        if (obras != null) {
            obras.forEach(i -> i.addAutor(this));
        }
        this.obras = obras;
    }

    public Autor obras(Set<Obra> obras) {
        this.setObras(obras);
        return this;
    }

    public Autor addObra(Obra obra) {
        this.obras.add(obra);
        obra.getAutors().add(this);
        return this;
    }

    public Autor removeObra(Obra obra) {
        this.obras.remove(obra);
        obra.getAutors().remove(this);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Autor)) {
            return false;
        }
        return getId() != null && getId().equals(((Autor) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Autor{" +
            "id=" + getId() +
            ", nombre='" + getNombre() + "'" +
            ", nombreNormalizado='" + getNombreNormalizado() + "'" +
            ", anioNacimiento=" + getAnioNacimiento() +
            ", anioFallecimiento=" + getAnioFallecimiento() +
            "}";
    }
}
