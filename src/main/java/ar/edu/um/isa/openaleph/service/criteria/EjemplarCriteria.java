package ar.edu.um.isa.openaleph.service.criteria;

import ar.edu.um.isa.openaleph.domain.enumeration.EstadoEjemplar;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link ar.edu.um.isa.openaleph.domain.Ejemplar} entity. This class is used
 * in {@link ar.edu.um.isa.openaleph.web.rest.EjemplarResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /ejemplars?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EjemplarCriteria implements Serializable, Criteria {

    /**
     * Class for filtering EstadoEjemplar
     */
    public static class EstadoEjemplarFilter extends Filter<EstadoEjemplar> {

        public EstadoEjemplarFilter() {}

        public EstadoEjemplarFilter(EstadoEjemplarFilter filter) {
            super(filter);
        }

        @Override
        public EstadoEjemplarFilter copy() {
            return new EstadoEjemplarFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter codigoBarras;

    private EstadoEjemplarFilter estado;

    private StringFilter ubicacion;

    private LongFilter edicionId;

    private LongFilter prestamoId;

    private Boolean distinct;

    public EjemplarCriteria() {}

    public EjemplarCriteria(EjemplarCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.codigoBarras = other.optionalCodigoBarras().map(StringFilter::copy).orElse(null);
        this.estado = other.optionalEstado().map(EstadoEjemplarFilter::copy).orElse(null);
        this.ubicacion = other.optionalUbicacion().map(StringFilter::copy).orElse(null);
        this.edicionId = other.optionalEdicionId().map(LongFilter::copy).orElse(null);
        this.prestamoId = other.optionalPrestamoId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public EjemplarCriteria copy() {
        return new EjemplarCriteria(this);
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

    public StringFilter getCodigoBarras() {
        return codigoBarras;
    }

    public Optional<StringFilter> optionalCodigoBarras() {
        return Optional.ofNullable(codigoBarras);
    }

    public StringFilter codigoBarras() {
        if (codigoBarras == null) {
            setCodigoBarras(new StringFilter());
        }
        return codigoBarras;
    }

    public void setCodigoBarras(StringFilter codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public EstadoEjemplarFilter getEstado() {
        return estado;
    }

    public Optional<EstadoEjemplarFilter> optionalEstado() {
        return Optional.ofNullable(estado);
    }

    public EstadoEjemplarFilter estado() {
        if (estado == null) {
            setEstado(new EstadoEjemplarFilter());
        }
        return estado;
    }

    public void setEstado(EstadoEjemplarFilter estado) {
        this.estado = estado;
    }

    public StringFilter getUbicacion() {
        return ubicacion;
    }

    public Optional<StringFilter> optionalUbicacion() {
        return Optional.ofNullable(ubicacion);
    }

    public StringFilter ubicacion() {
        if (ubicacion == null) {
            setUbicacion(new StringFilter());
        }
        return ubicacion;
    }

    public void setUbicacion(StringFilter ubicacion) {
        this.ubicacion = ubicacion;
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

    public LongFilter getPrestamoId() {
        return prestamoId;
    }

    public Optional<LongFilter> optionalPrestamoId() {
        return Optional.ofNullable(prestamoId);
    }

    public LongFilter prestamoId() {
        if (prestamoId == null) {
            setPrestamoId(new LongFilter());
        }
        return prestamoId;
    }

    public void setPrestamoId(LongFilter prestamoId) {
        this.prestamoId = prestamoId;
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
        final EjemplarCriteria that = (EjemplarCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(codigoBarras, that.codigoBarras) &&
            Objects.equals(estado, that.estado) &&
            Objects.equals(ubicacion, that.ubicacion) &&
            Objects.equals(edicionId, that.edicionId) &&
            Objects.equals(prestamoId, that.prestamoId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, codigoBarras, estado, ubicacion, edicionId, prestamoId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EjemplarCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalCodigoBarras().map(f -> "codigoBarras=" + f + ", ").orElse("") +
            optionalEstado().map(f -> "estado=" + f + ", ").orElse("") +
            optionalUbicacion().map(f -> "ubicacion=" + f + ", ").orElse("") +
            optionalEdicionId().map(f -> "edicionId=" + f + ", ").orElse("") +
            optionalPrestamoId().map(f -> "prestamoId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
