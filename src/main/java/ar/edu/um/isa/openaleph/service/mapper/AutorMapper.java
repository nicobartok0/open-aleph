package ar.edu.um.isa.openaleph.service.mapper;

import ar.edu.um.isa.openaleph.domain.Autor;
import ar.edu.um.isa.openaleph.domain.Obra;
import ar.edu.um.isa.openaleph.service.dto.AutorDTO;
import ar.edu.um.isa.openaleph.service.dto.ObraDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Autor} and its DTO {@link AutorDTO}.
 */
@Mapper(componentModel = "spring")
public interface AutorMapper extends EntityMapper<AutorDTO, Autor> {
    @Mapping(target = "obras", source = "obras", qualifiedByName = "obraIdSet")
    AutorDTO toDto(Autor s);

    @Mapping(target = "obras", ignore = true)
    @Mapping(target = "removeObra", ignore = true)
    Autor toEntity(AutorDTO autorDTO);

    @Named("obraId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ObraDTO toDtoObraId(Obra obra);

    @Named("obraIdSet")
    default Set<ObraDTO> toDtoObraIdSet(Set<Obra> obra) {
        return obra.stream().map(this::toDtoObraId).collect(Collectors.toSet());
    }
}
