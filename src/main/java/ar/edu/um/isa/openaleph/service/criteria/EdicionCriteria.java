package ar.edu.um.isa.openaleph.service.criteria;

import ar.edu.um.isa.openaleph.domain.enumeration.FormatoLectura;
import ar.edu.um.isa.openaleph.domain.enumeration.Idioma;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link ar.edu.um.isa.openaleph.domain.Edicion} entity. This class is used
 * in {@link ar.edu.um.isa.openaleph.web.rest.EdicionResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /edicions?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EdicionCriteria implements Serializable, Criteria {

    /**
     * Class for filtering Idioma
     */
    public static class IdiomaFilter extends Filter<Idioma> {

        public IdiomaFilter() {}

        public IdiomaFilter(IdiomaFilter filter) {
            super(filter);
        }

        @Override
        public IdiomaFilter copy() {
            return new IdiomaFilter(this);
        }
    }

    /**
     * Class for filtering FormatoLectura
     */
    public static class FormatoLecturaFilter extends Filter<FormatoLectura> {

        public FormatoLecturaFilter() {}

        public FormatoLecturaFilter(FormatoLecturaFilter filter) {
            super(filter);
        }

        @Override
        public FormatoLecturaFilter copy() {
            return new FormatoLecturaFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter isbn;

    private StringFilter editorial;

    private IntegerFilter anioEdicion;

    private IntegerFilter paginas;

    private IdiomaFilter idioma;

    private StringFilter idRemoto;

    private StringFilter enlaceLectura;

    private FormatoLecturaFilter formatoLectura;

    private LongFilter obraId;

    private LongFilter fuenteId;

    private LongFilter ejemplarId;

    private Boolean distinct;

    public EdicionCriteria() {}

    public EdicionCriteria(EdicionCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.isbn = other.optionalIsbn().map(StringFilter::copy).orElse(null);
        this.editorial = other.optionalEditorial().map(StringFilter::copy).orElse(null);
        this.anioEdicion = other.optionalAnioEdicion().map(IntegerFilter::copy).orElse(null);
        this.paginas = other.optionalPaginas().map(IntegerFilter::copy).orElse(null);
        this.idioma = other.optionalIdioma().map(IdiomaFilter::copy).orElse(null);
        this.idRemoto = other.optionalIdRemoto().map(StringFilter::copy).orElse(null);
        this.enlaceLectura = other.optionalEnlaceLectura().map(StringFilter::copy).orElse(null);
        this.formatoLectura = other.optionalFormatoLectura().map(FormatoLecturaFilter::copy).orElse(null);
        this.obraId = other.optionalObraId().map(LongFilter::copy).orElse(null);
        this.fuenteId = other.optionalFuenteId().map(LongFilter::copy).orElse(null);
        this.ejemplarId = other.optionalEjemplarId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public EdicionCriteria copy() {
        return new EdicionCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getIsbn() {
        return isbn;
    }

    public Optional<StringFilter> optionalIsbn() {
        return Optional.ofNullable(isbn);
    }

    public StringFilter isbn() {
        if (isbn == null) {
            setIsbn(new StringFilter());
        }
        return isbn;
    }

    public void setIsbn(StringFilter isbn) {
        this.isbn = isbn;
    }

    public StringFilter getEditorial() {
        return editorial;
    }

    public Optional<StringFilter> optionalEditorial() {
        return Optional.ofNullable(editorial);
    }

    public StringFilter editorial() {
        if (editorial == null) {
            setEditorial(new StringFilter());
        }
        return editorial;
    }

    public void setEditorial(StringFilter editorial) {
        this.editorial = editorial;
    }

    public IntegerFilter getAnioEdicion() {
        return anioEdicion;
    }

    public Optional<IntegerFilter> optionalAnioEdicion() {
        return Optional.ofNullable(anioEdicion);
    }

    public IntegerFilter anioEdicion() {
        if (anioEdicion == null) {
            setAnioEdicion(new IntegerFilter());
        }
        return anioEdicion;
    }

    public void setAnioEdicion(IntegerFilter anioEdicion) {
        this.anioEdicion = anioEdicion;
    }

    public IntegerFilter getPaginas() {
        return paginas;
    }

    public Optional<IntegerFilter> optionalPaginas() {
        return Optional.ofNullable(paginas);
    }

    public IntegerFilter paginas() {
        if (paginas == null) {
            setPaginas(new IntegerFilter());
        }
        return paginas;
    }

    public void setPaginas(IntegerFilter paginas) {
        this.paginas = paginas;
    }

    public IdiomaFilter getIdioma() {
        return idioma;
    }

    public Optional<IdiomaFilter> optionalIdioma() {
        return Optional.ofNullable(idioma);
    }

    public IdiomaFilter idioma() {
        if (idioma == null) {
            setIdioma(new IdiomaFilter());
        }
        return idioma;
    }

    public void setIdioma(IdiomaFilter idioma) {
        this.idioma = idioma;
    }

    public StringFilter getIdRemoto() {
        return idRemoto;
    }

    public Optional<StringFilter> optionalIdRemoto() {
        return Optional.ofNullable(idRemoto);
    }

    public StringFilter idRemoto() {
        if (idRemoto == null) {
            setIdRemoto(new StringFilter());
        }
        return idRemoto;
    }

    public void setIdRemoto(StringFilter idRemoto) {
        this.idRemoto = idRemoto;
    }

    public StringFilter getEnlaceLectura() {
        return enlaceLectura;
    }

    public Optional<StringFilter> optionalEnlaceLectura() {
        return Optional.ofNullable(enlaceLectura);
    }

    public StringFilter enlaceLectura() {
        if (enlaceLectura == null) {
            setEnlaceLectura(new StringFilter());
        }
        return enlaceLectura;
    }

    public void setEnlaceLectura(StringFilter enlaceLectura) {
        this.enlaceLectura = enlaceLectura;
    }

    public FormatoLecturaFilter getFormatoLectura() {
        return formatoLectura;
    }

    public Optional<FormatoLecturaFilter> optionalFormatoLectura() {
        return Optional.ofNullable(formatoLectura);
    }

    public FormatoLecturaFilter formatoLectura() {
        if (formatoLectura == null) {
            setFormatoLectura(new FormatoLecturaFilter());
        }
        return formatoLectura;
    }

    public void setFormatoLectura(FormatoLecturaFilter formatoLectura) {
        this.formatoLectura = formatoLectura;
    }

    public LongFilter getObraId() {
        return obraId;
    }

    public Optional<LongFilter> optionalObraId() {
        return Optional.ofNullable(obraId);
    }

    public LongFilter obraId() {
        if (obraId == null) {
            setObraId(new LongFilter());
        }
        return obraId;
    }

    public void setObraId(LongFilter obraId) {
        this.obraId = obraId;
    }

    public LongFilter getFuenteId() {
        return fuenteId;
    }

    public Optional<LongFilter> optionalFuenteId() {
        return Optional.ofNullable(fuenteId);
    }

    public LongFilter fuenteId() {
        if (fuenteId == null) {
            setFuenteId(new LongFilter());
        }
        return fuenteId;
    }

    public void setFuenteId(LongFilter fuenteId) {
        this.fuenteId = fuenteId;
    }

    public LongFilter getEjemplarId() {
        return ejemplarId;
    }

    public Optional<LongFilter> optionalEjemplarId() {
        return Optional.ofNullable(ejemplarId);
    }

    public LongFilter ejemplarId() {
        if (ejemplarId == null) {
            setEjemplarId(new LongFilter());
        }
        return ejemplarId;
    }

    public void setEjemplarId(LongFilter ejemplarId) {
        this.ejemplarId = ejemplarId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final EdicionCriteria that = (EdicionCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(isbn, that.isbn) &&
            Objects.equals(editorial, that.editorial) &&
            Objects.equals(anioEdicion, that.anioEdicion) &&
            Objects.equals(paginas, that.paginas) &&
            Objects.equals(idioma, that.idioma) &&
            Objects.equals(idRemoto, that.idRemoto) &&
            Objects.equals(enlaceLectura, that.enlaceLectura) &&
            Objects.equals(formatoLectura, that.formatoLectura) &&
            Objects.equals(obraId, that.obraId) &&
            Objects.equals(fuenteId, that.fuenteId) &&
            Objects.equals(ejemplarId, that.ejemplarId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            isbn,
            editorial,
            anioEdicion,
            paginas,
            idioma,
            idRemoto,
            enlaceLectura,
            formatoLectura,
            obraId,
            fuenteId,
            ejemplarId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EdicionCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalIsbn().map(f -> "isbn=" + f + ", ").orElse("") +
            optionalEditorial().map(f -> "editorial=" + f + ", ").orElse("") +
            optionalAnioEdicion().map(f -> "anioEdicion=" + f + ", ").orElse("") +
            optionalPaginas().map(f -> "paginas=" + f + ", ").orElse("") +
            optionalIdioma().map(f -> "idioma=" + f + ", ").orElse("") +
            optionalIdRemoto().map(f -> "idRemoto=" + f + ", ").orElse("") +
            optionalEnlaceLectura().map(f -> "enlaceLectura=" + f + ", ").orElse("") +
            optionalFormatoLectura().map(f -> "formatoLectura=" + f + ", ").orElse("") +
            optionalObraId().map(f -> "obraId=" + f + ", ").orElse("") +
            optionalFuenteId().map(f -> "fuenteId=" + f + ", ").orElse("") +
            optionalEjemplarId().map(f -> "ejemplarId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
