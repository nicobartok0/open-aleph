package ar.edu.um.isa.openaleph.service.mapper;

import ar.edu.um.isa.openaleph.domain.Consulta;
import ar.edu.um.isa.openaleph.domain.User;
import ar.edu.um.isa.openaleph.service.dto.ConsultaDTO;
import ar.edu.um.isa.openaleph.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Consulta} and its DTO {@link ConsultaDTO}.
 */
@Mapper(componentModel = "spring")
public interface ConsultaMapper extends EntityMapper<ConsultaDTO, Consulta> {
    @Mapping(target = "usuario", source = "usuario", qualifiedByName = "userLogin")
    ConsultaDTO toDto(Consulta s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
