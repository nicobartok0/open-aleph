package ar.edu.um.isa.openaleph.service.mapper;

import ar.edu.um.isa.openaleph.domain.Consulta;
import ar.edu.um.isa.openaleph.domain.Fuente;
import ar.edu.um.isa.openaleph.domain.Obra;
import ar.edu.um.isa.openaleph.domain.ResultadoDeConsulta;
import ar.edu.um.isa.openaleph.service.dto.ConsultaDTO;
import ar.edu.um.isa.openaleph.service.dto.FuenteDTO;
import ar.edu.um.isa.openaleph.service.dto.ObraDTO;
import ar.edu.um.isa.openaleph.service.dto.ResultadoDeConsultaDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ResultadoDeConsulta} and its DTO {@link ResultadoDeConsultaDTO}.
 */
@Mapper(componentModel = "spring")
public interface ResultadoDeConsultaMapper extends EntityMapper<ResultadoDeConsultaDTO, ResultadoDeConsulta> {
    @Mapping(target = "consulta", source = "consulta", qualifiedByName = "consultaTermino")
    @Mapping(target = "fuente", source = "fuente", qualifiedByName = "fuenteNombre")
    @Mapping(target = "obra", source = "obra", qualifiedByName = "obraTitulo")
    ResultadoDeConsultaDTO toDto(ResultadoDeConsulta s);

    @Named("consultaTermino")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "termino", source = "termino")
    ConsultaDTO toDtoConsultaTermino(Consulta consulta);

    @Named("fuenteNombre")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nombre", source = "nombre")
    FuenteDTO toDtoFuenteNombre(Fuente fuente);

    @Named("obraTitulo")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "titulo", source = "titulo")
    ObraDTO toDtoObraTitulo(Obra obra);
}
