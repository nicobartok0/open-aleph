package ar.edu.um.isa.openaleph.service.dto;

import ar.edu.um.isa.openaleph.domain.enumeration.FormatoLectura;
import ar.edu.um.isa.openaleph.domain.enumeration.Idioma;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link ar.edu.um.isa.openaleph.domain.Edicion} entity.
 */
@Schema(
    description = "Una forma concreta de existir una obra: una edicion de una editorial\nen un ano, disponible en una fuente y con una manera de leerla.\n\nLa `fuente` es obligatoria: toda edicion viene de alguna fuente, y la\nfuente Open Aleph es una mas."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EdicionDTO implements Serializable {

    private Long id;

    @Size(max = 20)
    @Schema(description = "ISBN de la edicion, si la fuente lo conoce.")
    private String isbn;

    @Size(max = 120)
    private String editorial;

    @Min(value = -3000)
    @Max(value = 2200)
    private Integer anioEdicion;

    @Min(value = 1)
    @Max(value = 20000)
    private Integer paginas;

    @NotNull
    private Idioma idioma;

    @Size(max = 120)
    @Schema(description = "La fuente de la que se obtuvo esta edicion.")
    private String idRemoto;

    @Size(max = 500)
    @Schema(description = "Donde se puede leer o descargar.")
    private String enlaceLectura;

    @Schema(description = "En que formato se puede leer.")
    private FormatoLectura formatoLectura;

    @NotNull
    private ObraDTO obra;

    @NotNull
    private FuenteDTO fuente;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public Integer getAnioEdicion() {
        return anioEdicion;
    }

    public void setAnioEdicion(Integer anioEdicion) {
        this.anioEdicion = anioEdicion;
    }

    public Integer getPaginas() {
        return paginas;
    }

    public void setPaginas(Integer paginas) {
        this.paginas = paginas;
    }

    public Idioma getIdioma() {
        return idioma;
    }

    public void setIdioma(Idioma idioma) {
        this.idioma = idioma;
    }

    public String getIdRemoto() {
        return idRemoto;
    }

    public void setIdRemoto(String idRemoto) {
        this.idRemoto = idRemoto;
    }

    public String getEnlaceLectura() {
        return enlaceLectura;
    }

    public void setEnlaceLectura(String enlaceLectura) {
        this.enlaceLectura = enlaceLectura;
    }

    public FormatoLectura getFormatoLectura() {
        return formatoLectura;
    }

    public void setFormatoLectura(FormatoLectura formatoLectura) {
        this.formatoLectura = formatoLectura;
    }

    public ObraDTO getObra() {
        return obra;
    }

    public void setObra(ObraDTO obra) {
        this.obra = obra;
    }

    public FuenteDTO getFuente() {
        return fuente;
    }

    public void setFuente(FuenteDTO fuente) {
        this.fuente = fuente;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EdicionDTO)) {
            return false;
        }

        EdicionDTO edicionDTO = (EdicionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, edicionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EdicionDTO{" +
            "id=" + getId() +
            ", isbn='" + getIsbn() + "'" +
            ", editorial='" + getEditorial() + "'" +
            ", anioEdicion=" + getAnioEdicion() +
            ", paginas=" + getPaginas() +
            ", idioma='" + getIdioma() + "'" +
            ", idRemoto='" + getIdRemoto() + "'" +
            ", enlaceLectura='" + getEnlaceLectura() + "'" +
            ", formatoLectura='" + getFormatoLectura() + "'" +
            ", obra=" + getObra() +
            ", fuente=" + getFuente() +
            "}";
    }
}
