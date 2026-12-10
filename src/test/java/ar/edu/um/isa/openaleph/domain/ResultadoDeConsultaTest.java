package ar.edu.um.isa.openaleph.domain;

import static ar.edu.um.isa.openaleph.domain.ConsultaTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.FuenteTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.ObraTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.ResultadoDeConsultaTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ResultadoDeConsultaTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ResultadoDeConsulta.class);
        ResultadoDeConsulta resultadoDeConsulta1 = getResultadoDeConsultaSample1();
        ResultadoDeConsulta resultadoDeConsulta2 = new ResultadoDeConsulta();
        assertThat(resultadoDeConsulta1).isNotEqualTo(resultadoDeConsulta2);

        resultadoDeConsulta2.setId(resultadoDeConsulta1.getId());
        assertThat(resultadoDeConsulta1).isEqualTo(resultadoDeConsulta2);

        resultadoDeConsulta2 = getResultadoDeConsultaSample2();
        assertThat(resultadoDeConsulta1).isNotEqualTo(resultadoDeConsulta2);
    }

    @Test
    void consultaTest() {
        ResultadoDeConsulta resultadoDeConsulta = getResultadoDeConsultaRandomSampleGenerator();
        Consulta consultaBack = getConsultaRandomSampleGenerator();

        resultadoDeConsulta.setConsulta(consultaBack);
        assertThat(resultadoDeConsulta.getConsulta()).isEqualTo(consultaBack);

        resultadoDeConsulta.consulta(null);
        assertThat(resultadoDeConsulta.getConsulta()).isNull();
    }

    @Test
    void fuenteTest() {
        ResultadoDeConsulta resultadoDeConsulta = getResultadoDeConsultaRandomSampleGenerator();
        Fuente fuenteBack = getFuenteRandomSampleGenerator();

        resultadoDeConsulta.setFuente(fuenteBack);
        assertThat(resultadoDeConsulta.getFuente()).isEqualTo(fuenteBack);

        resultadoDeConsulta.fuente(null);
        assertThat(resultadoDeConsulta.getFuente()).isNull();
    }

    @Test
    void obraTest() {
        ResultadoDeConsulta resultadoDeConsulta = getResultadoDeConsultaRandomSampleGenerator();
        Obra obraBack = getObraRandomSampleGenerator();

        resultadoDeConsulta.setObra(obraBack);
        assertThat(resultadoDeConsulta.getObra()).isEqualTo(obraBack);

        resultadoDeConsulta.obra(null);
        assertThat(resultadoDeConsulta.getObra()).isNull();
    }
}
