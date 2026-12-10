package ar.edu.um.isa.openaleph.service.mapper;

import ar.edu.um.isa.openaleph.domain.Fuente;
import ar.edu.um.isa.openaleph.service.dto.FuenteDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Fuente} and its DTO {@link FuenteDTO}.
 */
@Mapper(componentModel = "spring")
public interface FuenteMapper extends EntityMapper<FuenteDTO, Fuente> {}
