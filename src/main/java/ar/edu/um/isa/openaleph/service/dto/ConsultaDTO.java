package ar.edu.um.isa.openaleph.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link ar.edu.um.isa.openaleph.domain.Consulta} entity.
 */
@Schema(
    description = "Una busqueda hecha en el portal. Se guarda entera para poder medir\nel comportamiento del buscador y para auditar que se consulto a cada\nfuente y con que resultado."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ConsultaDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    @Schema(description = "Texto que busco el usuario.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String termino;

    @NotNull
    private Instant ejecutadaEn;

    @Min(value = 0)
    @Max(value = 600000)
    @Schema(description = "Cuanto tardo la consulta completa.")
    private Integer duracionMs;

    @Min(value = 0)
    @Schema(description = "Resultados crudos que devolvieron todas las fuentes juntas.")
    private Integer cantidadTotal;

    @Min(value = 0)
    @Schema(description = "Resultados despues de fusionar las obras repetidas.")
    private Integer cantidadFusionada;

    @NotNull
    @Schema(
        description = "False si alguna fuente fallo. La busqueda igual devuelve resultados parciales.",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Boolean exito;

    private UserDTO usuario;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTermino() {
        return termino;
    }

    public void setTermino(String termino) {
        this.termino = termino;
    }

    public Instant getEjecutadaEn() {
        return ejecutadaEn;
    }

    public void setEjecutadaEn(Instant ejecutadaEn) {
        this.ejecutadaEn = ejecutadaEn;
    }

    public Integer getDuracionMs() {
        return duracionMs;
    }

    public void setDuracionMs(Integer duracionMs) {
        this.duracionMs = duracionMs;
    }

    public Integer getCantidadTotal() {
        return cantidadTotal;
    }

    public void setCantidadTotal(Integer cantidadTotal) {
        this.cantidadTotal = cantidadTotal;
    }

    public Integer getCantidadFusionada() {
        return cantidadFusionada;
    }

    public void setCantidadFusionada(Integer cantidadFusionada) {
        this.cantidadFusionada = cantidadFusionada;
    }

    public Boolean getExito() {
        return exito;
    }

    public void setExito(Boolean exito) {
        this.exito = exito;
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
        if (!(o instanceof ConsultaDTO)) {
            return false;
        }

        ConsultaDTO consultaDTO = (ConsultaDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, consultaDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ConsultaDTO{" +
            "id=" + getId() +
            ", termino='" + getTermino() + "'" +
            ", ejecutadaEn='" + getEjecutadaEn() + "'" +
            ", duracionMs=" + getDuracionMs() +
            ", cantidadTotal=" + getCantidadTotal() +
            ", cantidadFusionada=" + getCantidadFusionada() +
            ", exito='" + getExito() + "'" +
            ", usuario=" + getUsuario() +
            "}";
    }
}
