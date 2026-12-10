package ar.edu.um.isa.openaleph.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link ar.edu.um.isa.openaleph.domain.Consulta} entity. This class is used
 * in {@link ar.edu.um.isa.openaleph.web.rest.ConsultaResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /consultas?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ConsultaCriteria implements Serializable, Criteria {

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter termino;

    private InstantFilter ejecutadaEn;

    private IntegerFilter duracionMs;

    private IntegerFilter cantidadTotal;

    private IntegerFilter cantidadFusionada;

    private BooleanFilter exito;

    private LongFilter usuarioId;

    private LongFilter resultadoId;

    private Boolean distinct;

    public ConsultaCriteria() {}

    public ConsultaCriteria(ConsultaCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.termino = other.optionalTermino().map(StringFilter::copy).orElse(null);
        this.ejecutadaEn = other.optionalEjecutadaEn().map(InstantFilter::copy).orElse(null);
        this.duracionMs = other.optionalDuracionMs().map(IntegerFilter::copy).orElse(null);
        this.cantidadTotal = other.optionalCantidadTotal().map(IntegerFilter::copy).orElse(null);
        this.cantidadFusionada = other.optionalCantidadFusionada().map(IntegerFilter::copy).orElse(null);
        this.exito = other.optionalExito().map(BooleanFilter::copy).orElse(null);
        this.usuarioId = other.optionalUsuarioId().map(LongFilter::copy).orElse(null);
        this.resultadoId = other.optionalResultadoId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ConsultaCriteria copy() {
        return new ConsultaCriteria(this);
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

    public StringFilter getTermino() {
        return termino;
    }

    public Optional<StringFilter> optionalTermino() {
        return Optional.ofNullable(termino);
    }

    public StringFilter termino() {
        if (termino == null) {
            setTermino(new StringFilter());
        }
        return termino;
    }

    public void setTermino(StringFilter termino) {
        this.termino = termino;
    }

    public InstantFilter getEjecutadaEn() {
        return ejecutadaEn;
    }

    public Optional<InstantFilter> optionalEjecutadaEn() {
        return Optional.ofNullable(ejecutadaEn);
    }

    public InstantFilter ejecutadaEn() {
        if (ejecutadaEn == null) {
            setEjecutadaEn(new InstantFilter());
        }
        return ejecutadaEn;
    }

    public void setEjecutadaEn(InstantFilter ejecutadaEn) {
        this.ejecutadaEn = ejecutadaEn;
    }

    public IntegerFilter getDuracionMs() {
        return duracionMs;
    }

    public Optional<IntegerFilter> optionalDuracionMs() {
        return Optional.ofNullable(duracionMs);
    }

    public IntegerFilter duracionMs() {
        if (duracionMs == null) {
            setDuracionMs(new IntegerFilter());
        }
        return duracionMs;
    }

    public void setDuracionMs(IntegerFilter duracionMs) {
        this.duracionMs = duracionMs;
    }

    public IntegerFilter getCantidadTotal() {
        return cantidadTotal;
    }

    public Optional<IntegerFilter> optionalCantidadTotal() {
        return Optional.ofNullable(cantidadTotal);
    }

    public IntegerFilter cantidadTotal() {
        if (cantidadTotal == null) {
            setCantidadTotal(new IntegerFilter());
        }
        return cantidadTotal;
    }

    public void setCantidadTotal(IntegerFilter cantidadTotal) {
        this.cantidadTotal = cantidadTotal;
    }

    public IntegerFilter getCantidadFusionada() {
        return cantidadFusionada;
    }

    public Optional<IntegerFilter> optionalCantidadFusionada() {
        return Optional.ofNullable(cantidadFusionada);
    }

    public IntegerFilter cantidadFusionada() {
        if (cantidadFusionada == null) {
            setCantidadFusionada(new IntegerFilter());
        }
        return cantidadFusionada;
    }

    public void setCantidadFusionada(IntegerFilter cantidadFusionada) {
        this.cantidadFusionada = cantidadFusionada;
    }

    public BooleanFilter getExito() {
        return exito;
    }

    public Optional<BooleanFilter> optionalExito() {
        return Optional.ofNullable(exito);
    }

    public BooleanFilter exito() {
        if (exito == null) {
            setExito(new BooleanFilter());
        }
        return exito;
    }

    public void setExito(BooleanFilter exito) {
        this.exito = exito;
    }

    public LongFilter getUsuarioId() {
        return usuarioId;
    }

    public Optional<LongFilter> optionalUsuarioId() {
        return Optional.ofNullable(usuarioId);
    }

    public LongFilter usuarioId() {
        if (usuarioId == null) {
            setUsuarioId(new LongFilter());
        }
        return usuarioId;
    }

    public void setUsuarioId(LongFilter usuarioId) {
        this.usuarioId = usuarioId;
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
        final ConsultaCriteria that = (ConsultaCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(termino, that.termino) &&
            Objects.equals(ejecutadaEn, that.ejecutadaEn) &&
            Objects.equals(duracionMs, that.duracionMs) &&
            Objects.equals(cantidadTotal, that.cantidadTotal) &&
            Objects.equals(cantidadFusionada, that.cantidadFusionada) &&
            Objects.equals(exito, that.exito) &&
            Objects.equals(usuarioId, that.usuarioId) &&
            Objects.equals(resultadoId, that.resultadoId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            termino,
            ejecutadaEn,
            duracionMs,
            cantidadTotal,
            cantidadFusionada,
            exito,
            usuarioId,
            resultadoId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ConsultaCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTermino().map(f -> "termino=" + f + ", ").orElse("") +
            optionalEjecutadaEn().map(f -> "ejecutadaEn=" + f + ", ").orElse("") +
            optionalDuracionMs().map(f -> "duracionMs=" + f + ", ").orElse("") +
            optionalCantidadTotal().map(f -> "cantidadTotal=" + f + ", ").orElse("") +
            optionalCantidadFusionada().map(f -> "cantidadFusionada=" + f + ", ").orElse("") +
            optionalExito().map(f -> "exito=" + f + ", ").orElse("") +
            optionalUsuarioId().map(f -> "usuarioId=" + f + ", ").orElse("") +
            optionalResultadoId().map(f -> "resultadoId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
