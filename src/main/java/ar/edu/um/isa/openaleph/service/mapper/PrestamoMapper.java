package ar.edu.um.isa.openaleph.service.mapper;

import ar.edu.um.isa.openaleph.domain.Ejemplar;
import ar.edu.um.isa.openaleph.domain.Prestamo;
import ar.edu.um.isa.openaleph.domain.User;
import ar.edu.um.isa.openaleph.service.dto.EjemplarDTO;
import ar.edu.um.isa.openaleph.service.dto.PrestamoDTO;
import ar.edu.um.isa.openaleph.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Prestamo} and its DTO {@link PrestamoDTO}.
 */
@Mapper(componentModel = "spring")
public interface PrestamoMapper extends EntityMapper<PrestamoDTO, Prestamo> {
    @Mapping(target = "ejemplar", source = "ejemplar", qualifiedByName = "ejemplarCodigoBarras")
    @Mapping(target = "usuario", source = "usuario", qualifiedByName = "userLogin")
    PrestamoDTO toDto(Prestamo s);

    @Named("ejemplarCodigoBarras")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "codigoBarras", source = "codigoBarras")
    EjemplarDTO toDtoEjemplarCodigoBarras(Ejemplar ejemplar);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
