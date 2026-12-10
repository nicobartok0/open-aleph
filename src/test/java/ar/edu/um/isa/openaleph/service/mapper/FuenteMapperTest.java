package ar.edu.um.isa.openaleph.service.mapper;

import static ar.edu.um.isa.openaleph.domain.FuenteAsserts.*;
import static ar.edu.um.isa.openaleph.domain.FuenteTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FuenteMapperTest {

    private FuenteMapper fuenteMapper;

    @BeforeEach
    void setUp() {
        fuenteMapper = new FuenteMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getFuenteSample1();
        var actual = fuenteMapper.toEntity(fuenteMapper.toDto(expected));
        assertFuenteAllPropertiesEquals(expected, actual);
    }
}
