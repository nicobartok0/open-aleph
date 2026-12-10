package ar.edu.um.isa.openaleph.domain;

import static ar.edu.um.isa.openaleph.domain.EdicionTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.FuenteTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.ResultadoDeConsultaTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FuenteTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Fuente.class);
        Fuente fuente1 = getFuenteSample1();
        Fuente fuente2 = new Fuente();
        assertThat(fuente1).isNotEqualTo(fuente2);

        fuente2.setId(fuente1.getId());
        assertThat(fuente1).isEqualTo(fuente2);

        fuente2 = getFuenteSample2();
        assertThat(fuente1).isNotEqualTo(fuente2);
    }

    @Test
    void edicionTest() {
        Fuente fuente = getFuenteRandomSampleGenerator();
        Edicion edicionBack = getEdicionRandomSampleGenerator();

        fuente.addEdicion(edicionBack);
        assertThat(fuente.getEdicions()).containsOnly(edicionBack);
        assertThat(edicionBack.getFuente()).isEqualTo(fuente);

        fuente.removeEdicion(edicionBack);
        assertThat(fuente.getEdicions()).doesNotContain(edicionBack);
        assertThat(edicionBack.getFuente()).isNull();

        fuente.edicions(new HashSet<>(Set.of(edicionBack)));
        assertThat(fuente.getEdicions()).containsOnly(edicionBack);
        assertThat(edicionBack.getFuente()).isEqualTo(fuente);

        fuente.setEdicions(new HashSet<>());
        assertThat(fuente.getEdicions()).doesNotContain(edicionBack);
        assertThat(edicionBack.getFuente()).isNull();
    }

    @Test
    void resultadoTest() {
        Fuente fuente = getFuenteRandomSampleGenerator();
        ResultadoDeConsulta resultadoDeConsultaBack = getResultadoDeConsultaRandomSampleGenerator();

        fuente.addResultado(resultadoDeConsultaBack);
        assertThat(fuente.getResultados()).containsOnly(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getFuente()).isEqualTo(fuente);

        fuente.removeResultado(resultadoDeConsultaBack);
        assertThat(fuente.getResultados()).doesNotContain(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getFuente()).isNull();

        fuente.resultados(new HashSet<>(Set.of(resultadoDeConsultaBack)));
        assertThat(fuente.getResultados()).containsOnly(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getFuente()).isEqualTo(fuente);

        fuente.setResultados(new HashSet<>());
        assertThat(fuente.getResultados()).doesNotContain(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getFuente()).isNull();
    }
}
