package ar.edu.um.isa.openaleph.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link ar.edu.um.isa.openaleph.domain.ResultadoDeConsulta} entity.
 */
@Schema(
    description = "Lo que respondio una fuente para una consulta, tal cual lo respondio.\n\nSe guarda en crudo (`tituloCrudo`, `autorCrudo`, `anioCrudo`) y\ndespues de la normalizacion se enlaza con la `obra` que le\ncorresponde. Guardar el crudo es lo que hace auditable la fusion."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ResultadoDeConsultaDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 120)
    @Schema(description = "Identificador del resultado dentro de la fuente.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String idRemoto;

    @NotNull
    @Size(max = 300)
    @Schema(description = "Titulo tal como lo devolvio la fuente.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tituloCrudo;

    @Size(max = 300)
    @Schema(description = "Autor tal como lo devolvio la fuente.")
    private String autorCrudo;

    private Integer anioCrudo;

    @DecimalMin(value = "0")
    @DecimalMax(value = "1")
    @Schema(description = "Puntaje de relevancia que asigno la fuente.")
    private Double puntaje;

    @NotNull
    private ConsultaDTO consulta;

    @NotNull
    private FuenteDTO fuente;

    private ObraDTO obra;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIdRemoto() {
        return idRemoto;
    }

    public void setIdRemoto(String idRemoto) {
        this.idRemoto = idRemoto;
    }

    public String getTituloCrudo() {
        return tituloCrudo;
    }

    public void setTituloCrudo(String tituloCrudo) {
        this.tituloCrudo = tituloCrudo;
    }

    public String getAutorCrudo() {
        return autorCrudo;
    }

    public void setAutorCrudo(String autorCrudo) {
        this.autorCrudo = autorCrudo;
    }

    public Integer getAnioCrudo() {
        return anioCrudo;
    }

    public void setAnioCrudo(Integer anioCrudo) {
        this.anioCrudo = anioCrudo;
    }

    public Double getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(Double puntaje) {
        this.puntaje = puntaje;
    }

    public ConsultaDTO getConsulta() {
        return consulta;
    }

    public void setConsulta(ConsultaDTO consulta) {
        this.consulta = consulta;
    }

    public FuenteDTO getFuente() {
        return fuente;
    }

    public void setFuente(FuenteDTO fuente) {
        this.fuente = fuente;
    }

    public ObraDTO getObra() {
        return obra;
    }

    public void setObra(ObraDTO obra) {
        this.obra = obra;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ResultadoDeConsultaDTO)) {
            return false;
        }

        ResultadoDeConsultaDTO resultadoDeConsultaDTO = (ResultadoDeConsultaDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, resultadoDeConsultaDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ResultadoDeConsultaDTO{" +
            "id=" + getId() +
            ", idRemoto='" + getIdRemoto() + "'" +
            ", tituloCrudo='" + getTituloCrudo() + "'" +
            ", autorCrudo='" + getAutorCrudo() + "'" +
            ", anioCrudo=" + getAnioCrudo() +
            ", puntaje=" + getPuntaje() +
            ", consulta=" + getConsulta() +
            ", fuente=" + getFuente() +
            ", obra=" + getObra() +
            "}";
    }
}
