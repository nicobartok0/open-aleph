package ar.edu.um.isa.openaleph.service.mapper;

import static ar.edu.um.isa.openaleph.domain.EjemplarAsserts.*;
import static ar.edu.um.isa.openaleph.domain.EjemplarTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EjemplarMapperTest {

    private EjemplarMapper ejemplarMapper;

    @BeforeEach
    void setUp() {
        ejemplarMapper = new EjemplarMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getEjemplarSample1();
        var actual = ejemplarMapper.toEntity(ejemplarMapper.toDto(expected));
        assertEjemplarAllPropertiesEquals(expected, actual);
    }
}
