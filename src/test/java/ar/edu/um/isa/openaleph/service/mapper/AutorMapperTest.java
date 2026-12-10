package ar.edu.um.isa.openaleph.service.mapper;

import static ar.edu.um.isa.openaleph.domain.AutorAsserts.*;
import static ar.edu.um.isa.openaleph.domain.AutorTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AutorMapperTest {

    private AutorMapper autorMapper;

    @BeforeEach
    void setUp() {
        autorMapper = new AutorMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getAutorSample1();
        var actual = autorMapper.toEntity(autorMapper.toDto(expected));
        assertAutorAllPropertiesEquals(expected, actual);
    }
}
