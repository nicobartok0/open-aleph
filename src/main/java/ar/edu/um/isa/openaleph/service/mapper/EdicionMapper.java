package ar.edu.um.isa.openaleph.service.mapper;

import ar.edu.um.isa.openaleph.domain.Edicion;
import ar.edu.um.isa.openaleph.domain.Fuente;
import ar.edu.um.isa.openaleph.domain.Obra;
import ar.edu.um.isa.openaleph.service.dto.EdicionDTO;
import ar.edu.um.isa.openaleph.service.dto.FuenteDTO;
import ar.edu.um.isa.openaleph.service.dto.ObraDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Edicion} and its DTO {@link EdicionDTO}.
 */
@Mapper(componentModel = "spring")
public interface EdicionMapper extends EntityMapper<EdicionDTO, Edicion> {
    @Mapping(target = "obra", source = "obra", qualifiedByName = "obraTitulo")
    @Mapping(target = "fuente", source = "fuente", qualifiedByName = "fuenteNombre")
    EdicionDTO toDto(Edicion s);

    @Named("obraTitulo")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "titulo", source = "titulo")
    ObraDTO toDtoObraTitulo(Obra obra);

    @Named("fuenteNombre")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nombre", source = "nombre")
    FuenteDTO toDtoFuenteNombre(Fuente fuente);
}
