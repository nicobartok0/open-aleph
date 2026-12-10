package ar.edu.um.isa.openaleph.domain;

import ar.edu.um.isa.openaleph.domain.enumeration.EstadoEjemplar;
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
 * Un ejemplar fisico de la biblioteca propia de Open Aleph.
 */
@Entity
@Table(name = "ejemplar")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Ejemplar implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /**
     * Codigo de barras del ejemplar fisico.
     */
    @NotNull
    @Size(max = 40)
    @Column(name = "codigo_barras", length = 40, nullable = false, unique = true)
    private String codigoBarras;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoEjemplar estado;

    /**
     * Estanteria o deposito donde esta el ejemplar.
     */
    @NotNull
    @Size(max = 80)
    @Column(name = "ubicacion", length = 80, nullable = false)
    private String ubicacion;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "obra", "fuente", "ejemplars" }, allowSetters = true)
    private Edicion edicion;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "ejemplar")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "ejemplar", "usuario" }, allowSetters = true)
    private Set<Prestamo> prestamos = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Ejemplar id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoBarras() {
        return this.codigoBarras;
    }

    public Ejemplar codigoBarras(String codigoBarras) {
        this.setCodigoBarras(codigoBarras);
        return this;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public EstadoEjemplar getEstado() {
        return this.estado;
    }

    public Ejemplar estado(EstadoEjemplar estado) {
        this.setEstado(estado);
        return this;
    }

    public void setEstado(EstadoEjemplar estado) {
        this.estado = estado;
    }

    public String getUbicacion() {
        return this.ubicacion;
    }

    public Ejemplar ubicacion(String ubicacion) {
        this.setUbicacion(ubicacion);
        return this;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Edicion getEdicion() {
        return this.edicion;
    }

    public void setEdicion(Edicion edicion) {
        this.edicion = edicion;
    }

    public Ejemplar edicion(Edicion edicion) {
        this.setEdicion(edicion);
        return this;
    }

    public Set<Prestamo> getPrestamos() {
        return this.prestamos;
    }

    public void setPrestamos(Set<Prestamo> prestamos) {
        if (this.prestamos != null) {
            this.prestamos.forEach(i -> i.setEjemplar(null));
        }
        if (prestamos != null) {
            prestamos.forEach(i -> i.setEjemplar(this));
        }
        this.prestamos = prestamos;
    }

    public Ejemplar prestamos(Set<Prestamo> prestamos) {
        this.setPrestamos(prestamos);
        return this;
    }

    public Ejemplar addPrestamo(Prestamo prestamo) {
        this.prestamos.add(prestamo);
        prestamo.setEjemplar(this);
        return this;
    }

    public Ejemplar removePrestamo(Prestamo prestamo) {
        this.prestamos.remove(prestamo);
        prestamo.setEjemplar(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Ejemplar)) {
            return false;
        }
        return getId() != null && getId().equals(((Ejemplar) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Ejemplar{" +
            "id=" + getId() +
            ", codigoBarras='" + getCodigoBarras() + "'" +
            ", estado='" + getEstado() + "'" +
            ", ubicacion='" + getUbicacion() + "'" +
            "}";
    }
}
