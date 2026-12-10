package ar.edu.um.isa.openaleph.domain;

import ar.edu.um.isa.openaleph.domain.enumeration.FormatoLectura;
import ar.edu.um.isa.openaleph.domain.enumeration.Idioma;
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
 * Una forma concreta de existir una obra: una edicion de una editorial
 * en un ano, disponible en una fuente y con una manera de leerla.
 *
 * La `fuente` es obligatoria: toda edicion viene de alguna fuente, y la
 * fuente Open Aleph es una mas.
 */
@Entity
@Table(name = "edicion")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Edicion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /**
     * ISBN de la edicion, si la fuente lo conoce.
     */
    @Size(max = 20)
    @Column(name = "isbn", length = 20)
    private String isbn;

    @Size(max = 120)
    @Column(name = "editorial", length = 120)
    private String editorial;

    @Min(value = -3000)
    @Max(value = 2200)
    @Column(name = "anio_edicion")
    private Integer anioEdicion;

    @Min(value = 1)
    @Max(value = 20000)
    @Column(name = "paginas")
    private Integer paginas;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "idioma", nullable = false)
    private Idioma idioma;

    /**
     * La fuente de la que se obtuvo esta edicion.
     */
    @Size(max = 120)
    @Column(name = "id_remoto", length = 120)
    private String idRemoto;

    /**
     * Donde se puede leer o descargar.
     */
    @Size(max = 500)
    @Column(name = "enlace_lectura", length = 500)
    private String enlaceLectura;

    /**
     * En que formato se puede leer.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "formato_lectura")
    private FormatoLectura formatoLectura;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "autors", "edicions", "resultados" }, allowSetters = true)
    private Obra obra;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "edicions", "resultados" }, allowSetters = true)
    private Fuente fuente;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "edicion")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "edicion", "prestamos" }, allowSetters = true)
    private Set<Ejemplar> ejemplars = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Edicion id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIsbn() {
        return this.isbn;
    }

    public Edicion isbn(String isbn) {
        this.setIsbn(isbn);
        return this;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getEditorial() {
        return this.editorial;
    }

    public Edicion editorial(String editorial) {
        this.setEditorial(editorial);
        return this;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public Integer getAnioEdicion() {
        return this.anioEdicion;
    }

    public Edicion anioEdicion(Integer anioEdicion) {
        this.setAnioEdicion(anioEdicion);
        return this;
    }

    public void setAnioEdicion(Integer anioEdicion) {
        this.anioEdicion = anioEdicion;
    }

    public Integer getPaginas() {
        return this.paginas;
    }

    public Edicion paginas(Integer paginas) {
        this.setPaginas(paginas);
        return this;
    }

    public void setPaginas(Integer paginas) {
        this.paginas = paginas;
    }

    public Idioma getIdioma() {
        return this.idioma;
    }

    public Edicion idioma(Idioma idioma) {
        this.setIdioma(idioma);
        return this;
    }

    public void setIdioma(Idioma idioma) {
        this.idioma = idioma;
    }

    public String getIdRemoto() {
        return this.idRemoto;
    }

    public Edicion idRemoto(String idRemoto) {
        this.setIdRemoto(idRemoto);
        return this;
    }

    public void setIdRemoto(String idRemoto) {
        this.idRemoto = idRemoto;
    }

    public String getEnlaceLectura() {
        return this.enlaceLectura;
    }

    public Edicion enlaceLectura(String enlaceLectura) {
        this.setEnlaceLectura(enlaceLectura);
        return this;
    }

    public void setEnlaceLectura(String enlaceLectura) {
        this.enlaceLectura = enlaceLectura;
    }

    public FormatoLectura getFormatoLectura() {
        return this.formatoLectura;
    }

    public Edicion formatoLectura(FormatoLectura formatoLectura) {
        this.setFormatoLectura(formatoLectura);
        return this;
    }

    public void setFormatoLectura(FormatoLectura formatoLectura) {
        this.formatoLectura = formatoLectura;
    }

    public Obra getObra() {
        return this.obra;
    }

    public void setObra(Obra obra) {
        this.obra = obra;
    }

    public Edicion obra(Obra obra) {
        this.setObra(obra);
        return this;
    }

    public Fuente getFuente() {
        return this.fuente;
    }

    public void setFuente(Fuente fuente) {
        this.fuente = fuente;
    }

    public Edicion fuente(Fuente fuente) {
        this.setFuente(fuente);
        return this;
    }

    public Set<Ejemplar> getEjemplars() {
        return this.ejemplars;
    }

    public void setEjemplars(Set<Ejemplar> ejemplars) {
        if (this.ejemplars != null) {
            this.ejemplars.forEach(i -> i.setEdicion(null));
        }
        if (ejemplars != null) {
            ejemplars.forEach(i -> i.setEdicion(this));
        }
        this.ejemplars = ejemplars;
    }

    public Edicion ejemplars(Set<Ejemplar> ejemplars) {
        this.setEjemplars(ejemplars);
        return this;
    }

    public Edicion addEjemplar(Ejemplar ejemplar) {
        this.ejemplars.add(ejemplar);
        ejemplar.setEdicion(this);
        return this;
    }

    public Edicion removeEjemplar(Ejemplar ejemplar) {
        this.ejemplars.remove(ejemplar);
        ejemplar.setEdicion(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Edicion)) {
            return false;
        }
        return getId() != null && getId().equals(((Edicion) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Edicion{" +
            "id=" + getId() +
            ", isbn='" + getIsbn() + "'" +
            ", editorial='" + getEditorial() + "'" +
            ", anioEdicion=" + getAnioEdicion() +
            ", paginas=" + getPaginas() +
            ", idioma='" + getIdioma() + "'" +
            ", idRemoto='" + getIdRemoto() + "'" +
            ", enlaceLectura='" + getEnlaceLectura() + "'" +
            ", formatoLectura='" + getFormatoLectura() + "'" +
            "}";
    }
}
