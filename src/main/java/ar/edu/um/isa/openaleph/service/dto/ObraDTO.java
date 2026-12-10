package ar.edu.um.isa.openaleph.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link ar.edu.um.isa.openaleph.domain.Obra} entity.
 */
@Schema(
    description = "Una obra, en el sentido en que la entiende el dominio: el libro que\nel usuario busca, no la edicion concreta ni el archivo digital.\n\nLa misma obra puede existir en varias fuentes con titulos distintos\n(\"Noches Blancas\" en Open Library, \"Las noches blancas\" en Internet\nArchive). Por eso existe `tituloNormalizado`: es la clave con la que\nel portal decide que dos resultados son la misma obra."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ObraDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 300)
    @Schema(description = "Titulo tal como lo publica la fuente.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titulo;

    @NotNull
    @Size(max = 300)
    @Schema(
        description = "Titulo normalizado: sin tildes, sin puntuacion y sin palabras vacias. Es la clave de fusion.",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String tituloNormalizado;

    @Min(value = -3000)
    @Max(value = 2200)
    @Schema(description = "Anio de la primera publicacion de la obra.")
    private Integer anioOriginal;

    @Size(max = 4000)
    @Schema(description = "Sinopsis o descripcion, si la fuente la ofrece.")
    private String sinopsis;

    @Size(max = 500)
    @Schema(description = "URL de la portada del libro.")
    private String portadaUrl;

    private Set<AutorDTO> autors = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTituloNormalizado() {
        return tituloNormalizado;
    }

    public void setTituloNormalizado(String tituloNormalizado) {
        this.tituloNormalizado = tituloNormalizado;
    }

    public Integer getAnioOriginal() {
        return anioOriginal;
    }

    public void setAnioOriginal(Integer anioOriginal) {
        this.anioOriginal = anioOriginal;
    }

    public String getSinopsis() {
        return sinopsis;
    }

    public void setSinopsis(String sinopsis) {
        this.sinopsis = sinopsis;
    }

    public String getPortadaUrl() {
        return portadaUrl;
    }

    public void setPortadaUrl(String portadaUrl) {
        this.portadaUrl = portadaUrl;
    }

    public Set<AutorDTO> getAutors() {
        return autors;
    }

    public void setAutors(Set<AutorDTO> autors) {
        this.autors = autors;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ObraDTO)) {
            return false;
        }

        ObraDTO obraDTO = (ObraDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, obraDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ObraDTO{" +
            "id=" + getId() +
            ", titulo='" + getTitulo() + "'" +
            ", tituloNormalizado='" + getTituloNormalizado() + "'" +
            ", anioOriginal=" + getAnioOriginal() +
            ", sinopsis='" + getSinopsis() + "'" +
            ", portadaUrl='" + getPortadaUrl() + "'" +
            ", autors=" + getAutors() +
            "}";
    }
}
