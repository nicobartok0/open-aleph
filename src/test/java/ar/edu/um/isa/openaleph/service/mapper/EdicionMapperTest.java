package ar.edu.um.isa.openaleph.service.mapper;

import static ar.edu.um.isa.openaleph.domain.EdicionAsserts.*;
import static ar.edu.um.isa.openaleph.domain.EdicionTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EdicionMapperTest {

    private EdicionMapper edicionMapper;

    @BeforeEach
    void setUp() {
        edicionMapper = new EdicionMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getEdicionSample1();
        var actual = edicionMapper.toEntity(edicionMapper.toDto(expected));
        assertEdicionAllPropertiesEquals(expected, actual);
    }
}
