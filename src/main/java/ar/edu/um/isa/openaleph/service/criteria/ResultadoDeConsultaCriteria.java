package ar.edu.um.isa.openaleph.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link ar.edu.um.isa.openaleph.domain.ResultadoDeConsulta} entity. This class is used
 * in {@link ar.edu.um.isa.openaleph.web.rest.ResultadoDeConsultaResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /resultado-de-consultas?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ResultadoDeConsultaCriteria implements Serializable, Criteria {

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter idRemoto;

    private StringFilter tituloCrudo;

    private StringFilter autorCrudo;

    private IntegerFilter anioCrudo;

    private DoubleFilter puntaje;

    private LongFilter consultaId;

    private LongFilter fuenteId;

    private LongFilter obraId;

    private Boolean distinct;

    public ResultadoDeConsultaCriteria() {}

    public ResultadoDeConsultaCriteria(ResultadoDeConsultaCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.idRemoto = other.optionalIdRemoto().map(StringFilter::copy).orElse(null);
        this.tituloCrudo = other.optionalTituloCrudo().map(StringFilter::copy).orElse(null);
        this.autorCrudo = other.optionalAutorCrudo().map(StringFilter::copy).orElse(null);
        this.anioCrudo = other.optionalAnioCrudo().map(IntegerFilter::copy).orElse(null);
        this.puntaje = other.optionalPuntaje().map(DoubleFilter::copy).orElse(null);
        this.consultaId = other.optionalConsultaId().map(LongFilter::copy).orElse(null);
        this.fuenteId = other.optionalFuenteId().map(LongFilter::copy).orElse(null);
        this.obraId = other.optionalObraId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ResultadoDeConsultaCriteria copy() {
        return new ResultadoDeConsultaCriteria(this);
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

    public StringFilter getTituloCrudo() {
        return tituloCrudo;
    }

    public Optional<StringFilter> optionalTituloCrudo() {
        return Optional.ofNullable(tituloCrudo);
    }

    public StringFilter tituloCrudo() {
        if (tituloCrudo == null) {
            setTituloCrudo(new StringFilter());
        }
        return tituloCrudo;
    }

    public void setTituloCrudo(StringFilter tituloCrudo) {
        this.tituloCrudo = tituloCrudo;
    }

    public StringFilter getAutorCrudo() {
        return autorCrudo;
    }

    public Optional<StringFilter> optionalAutorCrudo() {
        return Optional.ofNullable(autorCrudo);
    }

    public StringFilter autorCrudo() {
        if (autorCrudo == null) {
            setAutorCrudo(new StringFilter());
        }
        return autorCrudo;
    }

    public void setAutorCrudo(StringFilter autorCrudo) {
        this.autorCrudo = autorCrudo;
    }

    public IntegerFilter getAnioCrudo() {
        return anioCrudo;
    }

    public Optional<IntegerFilter> optionalAnioCrudo() {
        return Optional.ofNullable(anioCrudo);
    }

    public IntegerFilter anioCrudo() {
        if (anioCrudo == null) {
            setAnioCrudo(new IntegerFilter());
        }
        return anioCrudo;
    }

    public void setAnioCrudo(IntegerFilter anioCrudo) {
        this.anioCrudo = anioCrudo;
    }

    public DoubleFilter getPuntaje() {
        return puntaje;
    }

    public Optional<DoubleFilter> optionalPuntaje() {
        return Optional.ofNullable(puntaje);
    }

    public DoubleFilter puntaje() {
        if (puntaje == null) {
            setPuntaje(new DoubleFilter());
        }
        return puntaje;
    }

    public void setPuntaje(DoubleFilter puntaje) {
        this.puntaje = puntaje;
    }

    public LongFilter getConsultaId() {
        return consultaId;
    }

    public Optional<LongFilter> optionalConsultaId() {
        return Optional.ofNullable(consultaId);
    }

    public LongFilter consultaId() {
        if (consultaId == null) {
            setConsultaId(new LongFilter());
        }
        return consultaId;
    }

    public void setConsultaId(LongFilter consultaId) {
        this.consultaId = consultaId;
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
        final ResultadoDeConsultaCriteria that = (ResultadoDeConsultaCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(idRemoto, that.idRemoto) &&
            Objects.equals(tituloCrudo, that.tituloCrudo) &&
            Objects.equals(autorCrudo, that.autorCrudo) &&
            Objects.equals(anioCrudo, that.anioCrudo) &&
            Objects.equals(puntaje, that.puntaje) &&
            Objects.equals(consultaId, that.consultaId) &&
            Objects.equals(fuenteId, that.fuenteId) &&
            Objects.equals(obraId, that.obraId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, idRemoto, tituloCrudo, autorCrudo, anioCrudo, puntaje, consultaId, fuenteId, obraId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ResultadoDeConsultaCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalIdRemoto().map(f -> "idRemoto=" + f + ", ").orElse("") +
            optionalTituloCrudo().map(f -> "tituloCrudo=" + f + ", ").orElse("") +
            optionalAutorCrudo().map(f -> "autorCrudo=" + f + ", ").orElse("") +
            optionalAnioCrudo().map(f -> "anioCrudo=" + f + ", ").orElse("") +
            optionalPuntaje().map(f -> "puntaje=" + f + ", ").orElse("") +
            optionalConsultaId().map(f -> "consultaId=" + f + ", ").orElse("") +
            optionalFuenteId().map(f -> "fuenteId=" + f + ", ").orElse("") +
            optionalObraId().map(f -> "obraId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
