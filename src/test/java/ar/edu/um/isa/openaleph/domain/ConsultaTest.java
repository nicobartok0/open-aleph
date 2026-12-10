package ar.edu.um.isa.openaleph.domain;

import static ar.edu.um.isa.openaleph.domain.ConsultaTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.ResultadoDeConsultaTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ConsultaTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Consulta.class);
        Consulta consulta1 = getConsultaSample1();
        Consulta consulta2 = new Consulta();
        assertThat(consulta1).isNotEqualTo(consulta2);

        consulta2.setId(consulta1.getId());
        assertThat(consulta1).isEqualTo(consulta2);

        consulta2 = getConsultaSample2();
        assertThat(consulta1).isNotEqualTo(consulta2);
    }

    @Test
    void resultadoTest() {
        Consulta consulta = getConsultaRandomSampleGenerator();
        ResultadoDeConsulta resultadoDeConsultaBack = getResultadoDeConsultaRandomSampleGenerator();

        consulta.addResultado(resultadoDeConsultaBack);
        assertThat(consulta.getResultados()).containsOnly(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getConsulta()).isEqualTo(consulta);

        consulta.removeResultado(resultadoDeConsultaBack);
        assertThat(consulta.getResultados()).doesNotContain(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getConsulta()).isNull();

        consulta.resultados(new HashSet<>(Set.of(resultadoDeConsultaBack)));
        assertThat(consulta.getResultados()).containsOnly(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getConsulta()).isEqualTo(consulta);

        consulta.setResultados(new HashSet<>());
        assertThat(consulta.getResultados()).doesNotContain(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getConsulta()).isNull();
    }
}
