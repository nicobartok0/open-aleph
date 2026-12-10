package ar.edu.um.isa.openaleph.service.mapper;

import static ar.edu.um.isa.openaleph.domain.ConsultaAsserts.*;
import static ar.edu.um.isa.openaleph.domain.ConsultaTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConsultaMapperTest {

    private ConsultaMapper consultaMapper;

    @BeforeEach
    void setUp() {
        consultaMapper = new ConsultaMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getConsultaSample1();
        var actual = consultaMapper.toEntity(consultaMapper.toDto(expected));
        assertConsultaAllPropertiesEquals(expected, actual);
    }
}
