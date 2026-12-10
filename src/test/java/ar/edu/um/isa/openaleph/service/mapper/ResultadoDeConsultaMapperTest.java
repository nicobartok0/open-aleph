package ar.edu.um.isa.openaleph.service.mapper;

import static ar.edu.um.isa.openaleph.domain.ResultadoDeConsultaAsserts.*;
import static ar.edu.um.isa.openaleph.domain.ResultadoDeConsultaTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ResultadoDeConsultaMapperTest {

    private ResultadoDeConsultaMapper resultadoDeConsultaMapper;

    @BeforeEach
    void setUp() {
        resultadoDeConsultaMapper = new ResultadoDeConsultaMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getResultadoDeConsultaSample1();
        var actual = resultadoDeConsultaMapper.toEntity(resultadoDeConsultaMapper.toDto(expected));
        assertResultadoDeConsultaAllPropertiesEquals(expected, actual);
    }
}
