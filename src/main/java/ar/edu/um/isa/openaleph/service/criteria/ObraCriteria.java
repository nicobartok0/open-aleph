package ar.edu.um.isa.openaleph.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link ar.edu.um.isa.openaleph.domain.Obra} entity. This class is used
 * in {@link ar.edu.um.isa.openaleph.web.rest.ObraResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /obras?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ObraCriteria implements Serializable, Criteria {

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter titulo;

    private StringFilter tituloNormalizado;

    private IntegerFilter anioOriginal;

    private StringFilter sinopsis;

    private StringFilter portadaUrl;

    private LongFilter autorId;

    private LongFilter edicionId;

    private LongFilter resultadoId;

    private Boolean distinct;

    public ObraCriteria() {}

    public ObraCriteria(ObraCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.titulo = other.optionalTitulo().map(StringFilter::copy).orElse(null);
        this.tituloNormalizado = other.optionalTituloNormalizado().map(StringFilter::copy).orElse(null);
        this.anioOriginal = other.optionalAnioOriginal().map(IntegerFilter::copy).orElse(null);
        this.sinopsis = other.optionalSinopsis().map(StringFilter::copy).orElse(null);
        this.portadaUrl = other.optionalPortadaUrl().map(StringFilter::copy).orElse(null);
        this.autorId = other.optionalAutorId().map(LongFilter::copy).orElse(null);
        this.edicionId = other.optionalEdicionId().map(LongFilter::copy).orElse(null);
        this.resultadoId = other.optionalResultadoId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ObraCriteria copy() {
        return new ObraCriteria(this);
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

    public StringFilter getTitulo() {
        return titulo;
    }

    public Optional<StringFilter> optionalTitulo() {
        return Optional.ofNullable(titulo);
    }

    public StringFilter titulo() {
        if (titulo == null) {
            setTitulo(new StringFilter());
        }
        return titulo;
    }

    public void setTitulo(StringFilter titulo) {
        this.titulo = titulo;
    }

    public StringFilter getTituloNormalizado() {
        return tituloNormalizado;
    }

    public Optional<StringFilter> optionalTituloNormalizado() {
        return Optional.ofNullable(tituloNormalizado);
    }

    public StringFilter tituloNormalizado() {
        if (tituloNormalizado == null) {
            setTituloNormalizado(new StringFilter());
        }
        return tituloNormalizado;
    }

    public void setTituloNormalizado(StringFilter tituloNormalizado) {
        this.tituloNormalizado = tituloNormalizado;
    }

    public IntegerFilter getAnioOriginal() {
        return anioOriginal;
    }

    public Optional<IntegerFilter> optionalAnioOriginal() {
        return Optional.ofNullable(anioOriginal);
    }

    public IntegerFilter anioOriginal() {
        if (anioOriginal == null) {
            setAnioOriginal(new IntegerFilter());
        }
        return anioOriginal;
    }

    public void setAnioOriginal(IntegerFilter anioOriginal) {
        this.anioOriginal = anioOriginal;
    }

    public StringFilter getSinopsis() {
        return sinopsis;
    }

    public Optional<StringFilter> optionalSinopsis() {
        return Optional.ofNullable(sinopsis);
    }

    public StringFilter sinopsis() {
        if (sinopsis == null) {
            setSinopsis(new StringFilter());
        }
        return sinopsis;
    }

    public void setSinopsis(StringFilter sinopsis) {
        this.sinopsis = sinopsis;
    }

    public StringFilter getPortadaUrl() {
        return portadaUrl;
    }

    public Optional<StringFilter> optionalPortadaUrl() {
        return Optional.ofNullable(portadaUrl);
    }

    public StringFilter portadaUrl() {
        if (portadaUrl == null) {
            setPortadaUrl(new StringFilter());
        }
        return portadaUrl;
    }

    public void setPortadaUrl(StringFilter portadaUrl) {
        this.portadaUrl = portadaUrl;
    }

    public LongFilter getAutorId() {
        return autorId;
    }

    public Optional<LongFilter> optionalAutorId() {
        return Optional.ofNullable(autorId);
    }

    public LongFilter autorId() {
        if (autorId == null) {
            setAutorId(new LongFilter());
        }
        return autorId;
    }

    public void setAutorId(LongFilter autorId) {
        this.autorId = autorId;
    }

    public LongFilter getEdicionId() {
        return edicionId;
    }

    public Optional<LongFilter> optionalEdicionId() {
        return Optional.ofNullable(edicionId);
    }

    public LongFilter edicionId() {
        if (edicionId == null) {
            setEdicionId(new LongFilter());
        }
        return edicionId;
    }

    public void setEdicionId(LongFilter edicionId) {
        this.edicionId = edicionId;
    }

    public LongFilter getResultadoId() {
        return resultadoId;
    }

    public Optional<LongFilter> optionalResultadoId() {
        return Optional.ofNullable(resultadoId);
    }

    public LongFilter resultadoId() {
        if (resultadoId == null) {
            setResultadoId(new LongFilter());
        }
        return resultadoId;
    }

    public void setResultadoId(LongFilter resultadoId) {
        this.resultadoId = resultadoId;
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
        final ObraCriteria that = (ObraCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(titulo, that.titulo) &&
            Objects.equals(tituloNormalizado, that.tituloNormalizado) &&
            Objects.equals(anioOriginal, that.anioOriginal) &&
            Objects.equals(sinopsis, that.sinopsis) &&
            Objects.equals(portadaUrl, that.portadaUrl) &&
            Objects.equals(autorId, that.autorId) &&
            Objects.equals(edicionId, that.edicionId) &&
            Objects.equals(resultadoId, that.resultadoId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, titulo, tituloNormalizado, anioOriginal, sinopsis, portadaUrl, autorId, edicionId, resultadoId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ObraCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTitulo().map(f -> "titulo=" + f + ", ").orElse("") +
            optionalTituloNormalizado().map(f -> "tituloNormalizado=" + f + ", ").orElse("") +
            optionalAnioOriginal().map(f -> "anioOriginal=" + f + ", ").orElse("") +
            optionalSinopsis().map(f -> "sinopsis=" + f + ", ").orElse("") +
            optionalPortadaUrl().map(f -> "portadaUrl=" + f + ", ").orElse("") +
            optionalAutorId().map(f -> "autorId=" + f + ", ").orElse("") +
            optionalEdicionId().map(f -> "edicionId=" + f + ", ").orElse("") +
            optionalResultadoId().map(f -> "resultadoId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
