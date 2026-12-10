package ar.edu.um.isa.openaleph.service.dto;

import ar.edu.um.isa.openaleph.domain.enumeration.EstadoEjemplar;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link ar.edu.um.isa.openaleph.domain.Ejemplar} entity.
 */
@Schema(description = "Un ejemplar fisico de la biblioteca propia de Open Aleph.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EjemplarDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 40)
    @Schema(description = "Codigo de barras del ejemplar fisico.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String codigoBarras;

    @NotNull
    private EstadoEjemplar estado;

    @NotNull
    @Size(max = 80)
    @Schema(description = "Estanteria o deposito donde esta el ejemplar.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String ubicacion;

    @NotNull
    private EdicionDTO edicion;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public EstadoEjemplar getEstado() {
        return estado;
    }

    public void setEstado(EstadoEjemplar estado) {
        this.estado = estado;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public EdicionDTO getEdicion() {
        return edicion;
    }

    public void setEdicion(EdicionDTO edicion) {
        this.edicion = edicion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EjemplarDTO)) {
            return false;
        }

        EjemplarDTO ejemplarDTO = (EjemplarDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, ejemplarDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EjemplarDTO{" +
            "id=" + getId() +
            ", codigoBarras='" + getCodigoBarras() + "'" +
            ", estado='" + getEstado() + "'" +
            ", ubicacion='" + getUbicacion() + "'" +
            ", edicion=" + getEdicion() +
            "}";
    }
}
