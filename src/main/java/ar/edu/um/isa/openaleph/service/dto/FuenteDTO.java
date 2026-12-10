package ar.edu.um.isa.openaleph.service.dto;

import ar.edu.um.isa.openaleph.domain.enumeration.TipoFuente;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link ar.edu.um.isa.openaleph.domain.Fuente} entity.
 */
@Schema(
    description = "Un catalogo que consulta el portal. Puede ser una API externa\n(Open Library, Apple Books, Internet Archive) o la propia biblioteca\nde Open Aleph, que tambien se modela como una fuente.\n\n`tipo` identifica el adaptador de codigo que sabe hablarle: agregar\nuna API nueva es agregar una fila aqui, no cambiar el esquema."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FuenteDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 60)
    @Schema(description = "Nombre visible de la fuente en la interfaz.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @NotNull
    @Schema(description = "Determina que adaptador se usa para consultarla. Uno por tipo.", requiredMode = Schema.RequiredMode.REQUIRED)
    private TipoFuente tipo;

    @Size(max = 500)
    @Schema(description = "URL base de la API. Nulo para la fuente propia (Open Aleph).")
    private String apiUrl;

    @NotNull
    @Schema(description = "Si la fuente participa de las consultas.", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean activa;

    @Min(value = 500)
    @Max(value = 30000)
    @Schema(description = "Milisegundos que se espera su respuesta antes de abandonar. Nulo si no aplica.")
    private Integer timeoutMs;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoFuente getTipo() {
        return tipo;
    }

    public void setTipo(TipoFuente tipo) {
        this.tipo = tipo;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public Integer getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(Integer timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FuenteDTO)) {
            return false;
        }

        FuenteDTO fuenteDTO = (FuenteDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, fuenteDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "FuenteDTO{" +
            "id=" + getId() +
            ", nombre='" + getNombre() + "'" +
            ", tipo='" + getTipo() + "'" +
            ", apiUrl='" + getApiUrl() + "'" +
            ", activa='" + getActiva() + "'" +
            ", timeoutMs=" + getTimeoutMs() +
            "}";
    }
}
