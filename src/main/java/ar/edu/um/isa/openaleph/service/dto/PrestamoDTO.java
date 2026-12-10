package ar.edu.um.isa.openaleph.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link ar.edu.um.isa.openaleph.domain.Prestamo} entity.
 */
@Schema(
    description = "Un prestamo de un ejemplar a una persona. El estado del prestamo no\nse guarda: se deduce de `devueltoEn` y de `venceEn`. Guardarlo seria\npermitir que los dos digan cosas distintas."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PrestamoDTO implements Serializable {

    private Long id;

    @NotNull
    private Instant prestadoEn;

    @NotNull
    private Instant venceEn;

    @Schema(description = "Nulo mientras el prestamo esta vigente.")
    private Instant devueltoEn;

    @Size(max = 500)
    private String notas;

    @NotNull
    private EjemplarDTO ejemplar;

    @NotNull
    private UserDTO usuario;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getPrestadoEn() {
        return prestadoEn;
    }

    public void setPrestadoEn(Instant prestadoEn) {
        this.prestadoEn = prestadoEn;
    }

    public Instant getVenceEn() {
        return venceEn;
    }

    public void setVenceEn(Instant venceEn) {
        this.venceEn = venceEn;
    }

    public Instant getDevueltoEn() {
        return devueltoEn;
    }

    public void setDevueltoEn(Instant devueltoEn) {
        this.devueltoEn = devueltoEn;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public EjemplarDTO getEjemplar() {
        return ejemplar;
    }

    public void setEjemplar(EjemplarDTO ejemplar) {
        this.ejemplar = ejemplar;
    }

    public UserDTO getUsuario() {
        return usuario;
    }

    public void setUsuario(UserDTO usuario) {
        this.usuario = usuario;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PrestamoDTO)) {
            return false;
        }

        PrestamoDTO prestamoDTO = (PrestamoDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, prestamoDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PrestamoDTO{" +
            "id=" + getId() +
            ", prestadoEn='" + getPrestadoEn() + "'" +
            ", venceEn='" + getVenceEn() + "'" +
            ", devueltoEn='" + getDevueltoEn() + "'" +
            ", notas='" + getNotas() + "'" +
            ", ejemplar=" + getEjemplar() +
            ", usuario=" + getUsuario() +
            "}";
    }
}
