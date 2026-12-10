package ar.edu.um.isa.openaleph.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Un prestamo de un ejemplar a una persona. El estado del prestamo no
 * se guarda: se deduce de `devueltoEn` y de `venceEn`. Guardarlo seria
 * permitir que los dos digan cosas distintas.
 */
@Entity
@Table(name = "prestamo")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Prestamo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "prestado_en", nullable = false)
    private Instant prestadoEn;

    @NotNull
    @Column(name = "vence_en", nullable = false)
    private Instant venceEn;

    /**
     * Nulo mientras el prestamo esta vigente.
     */
    @Column(name = "devuelto_en")
    private Instant devueltoEn;

    @Size(max = 500)
    @Column(name = "notas", length = 500)
    private String notas;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "edicion", "prestamos" }, allowSetters = true)
    private Ejemplar ejemplar;

    @ManyToOne(optional = false)
    @NotNull
    private User usuario;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Prestamo id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getPrestadoEn() {
        return this.prestadoEn;
    }

    public Prestamo prestadoEn(Instant prestadoEn) {
        this.setPrestadoEn(prestadoEn);
        return this;
    }

    public void setPrestadoEn(Instant prestadoEn) {
        this.prestadoEn = prestadoEn;
    }

    public Instant getVenceEn() {
        return this.venceEn;
    }

    public Prestamo venceEn(Instant venceEn) {
        this.setVenceEn(venceEn);
        return this;
    }

    public void setVenceEn(Instant venceEn) {
        this.venceEn = venceEn;
    }

    public Instant getDevueltoEn() {
        return this.devueltoEn;
    }

    public Prestamo devueltoEn(Instant devueltoEn) {
        this.setDevueltoEn(devueltoEn);
        return this;
    }

    public void setDevueltoEn(Instant devueltoEn) {
        this.devueltoEn = devueltoEn;
    }

    public String getNotas() {
        return this.notas;
    }

    public Prestamo notas(String notas) {
        this.setNotas(notas);
        return this;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public Ejemplar getEjemplar() {
        return this.ejemplar;
    }

    public void setEjemplar(Ejemplar ejemplar) {
        this.ejemplar = ejemplar;
    }

    public Prestamo ejemplar(Ejemplar ejemplar) {
        this.setEjemplar(ejemplar);
        return this;
    }

    public User getUsuario() {
        return this.usuario;
    }

    public void setUsuario(User user) {
        this.usuario = user;
    }

    public Prestamo usuario(User user) {
        this.setUsuario(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Prestamo)) {
            return false;
        }
        return getId() != null && getId().equals(((Prestamo) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Prestamo{" +
            "id=" + getId() +
            ", prestadoEn='" + getPrestadoEn() + "'" +
            ", venceEn='" + getVenceEn() + "'" +
            ", devueltoEn='" + getDevueltoEn() + "'" +
            ", notas='" + getNotas() + "'" +
            "}";
    }
}
