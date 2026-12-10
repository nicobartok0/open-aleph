package ar.edu.um.isa.openaleph.service.mapper;

import ar.edu.um.isa.openaleph.domain.Edicion;
import ar.edu.um.isa.openaleph.domain.Ejemplar;
import ar.edu.um.isa.openaleph.service.dto.EdicionDTO;
import ar.edu.um.isa.openaleph.service.dto.EjemplarDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Ejemplar} and its DTO {@link EjemplarDTO}.
 */
@Mapper(componentModel = "spring")
public interface EjemplarMapper extends EntityMapper<EjemplarDTO, Ejemplar> {
    @Mapping(target = "edicion", source = "edicion", qualifiedByName = "edicionId")
    EjemplarDTO toDto(Ejemplar s);

    @Named("edicionId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    EdicionDTO toDtoEdicionId(Edicion edicion);
}
