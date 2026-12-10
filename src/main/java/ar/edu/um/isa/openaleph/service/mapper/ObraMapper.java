package ar.edu.um.isa.openaleph.service.mapper;

import ar.edu.um.isa.openaleph.domain.Autor;
import ar.edu.um.isa.openaleph.domain.Obra;
import ar.edu.um.isa.openaleph.service.dto.AutorDTO;
import ar.edu.um.isa.openaleph.service.dto.ObraDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Obra} and its DTO {@link ObraDTO}.
 */
@Mapper(componentModel = "spring")
public interface ObraMapper extends EntityMapper<ObraDTO, Obra> {
    @Mapping(target = "autors", source = "autors", qualifiedByName = "autorNombreSet")
    ObraDTO toDto(Obra s);

    @Mapping(target = "removeAutor", ignore = true)
    Obra toEntity(ObraDTO obraDTO);

    @Named("autorNombre")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nombre", source = "nombre")
    AutorDTO toDtoAutorNombre(Autor autor);

    @Named("autorNombreSet")
    default Set<AutorDTO> toDtoAutorNombreSet(Set<Autor> autor) {
        return autor.stream().map(this::toDtoAutorNombre).collect(Collectors.toSet());
    }
}
