package ar.edu.um.isa.openaleph.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link ar.edu.um.isa.openaleph.domain.Autor} entity.
 */
@Schema(
    description = "Quien escribio la obra. Se referencia por nombre normalizado para\npoder reconocer al mismo autor escrito de distintas formas\n(\"Dostoievski\" / \"Fiodor Dostoievski\" / \"Фёдор Достоевский\")."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AutorDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    @Schema(description = "Nombre tal como lo publica la fuente.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @NotNull
    @Size(max = 200)
    @Schema(description = "Nombre normalizado: es la clave de fusion de autores.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombreNormalizado;

    @Min(value = -3000)
    @Max(value = 2200)
    private Integer anioNacimiento;

    @Min(value = -3000)
    @Max(value = 2200)
    private Integer anioFallecimiento;

    private Set<ObraDTO> obras = new HashSet<>();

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

    public String getNombreNormalizado() {
        return nombreNormalizado;
    }

    public void setNombreNormalizado(String nombreNormalizado) {
        this.nombreNormalizado = nombreNormalizado;
    }

    public Integer getAnioNacimiento() {
        return anioNacimiento;
    }

    public void setAnioNacimiento(Integer anioNacimiento) {
        this.anioNacimiento = anioNacimiento;
    }

    public Integer getAnioFallecimiento() {
        return anioFallecimiento;
    }

    public void setAnioFallecimiento(Integer anioFallecimiento) {
        this.anioFallecimiento = anioFallecimiento;
    }

    public Set<ObraDTO> getObras() {
        return obras;
    }

    public void setObras(Set<ObraDTO> obras) {
        this.obras = obras;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AutorDTO)) {
            return false;
        }

        AutorDTO autorDTO = (AutorDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, autorDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AutorDTO{" +
            "id=" + getId() +
            ", nombre='" + getNombre() + "'" +
            ", nombreNormalizado='" + getNombreNormalizado() + "'" +
            ", anioNacimiento=" + getAnioNacimiento() +
            ", anioFallecimiento=" + getAnioFallecimiento() +
            ", obras=" + getObras() +
            "}";
    }
}
