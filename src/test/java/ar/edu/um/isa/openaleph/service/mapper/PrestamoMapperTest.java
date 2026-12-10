package ar.edu.um.isa.openaleph.service.mapper;

import static ar.edu.um.isa.openaleph.domain.PrestamoAsserts.*;
import static ar.edu.um.isa.openaleph.domain.PrestamoTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PrestamoMapperTest {

    private PrestamoMapper prestamoMapper;

    @BeforeEach
    void setUp() {
        prestamoMapper = new PrestamoMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getPrestamoSample1();
        var actual = prestamoMapper.toEntity(prestamoMapper.toDto(expected));
        assertPrestamoAllPropertiesEquals(expected, actual);
    }
}
