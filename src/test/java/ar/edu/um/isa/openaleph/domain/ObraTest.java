package ar.edu.um.isa.openaleph.domain;

import static ar.edu.um.isa.openaleph.domain.AutorTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.EdicionTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.ObraTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.ResultadoDeConsultaTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ObraTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Obra.class);
        Obra obra1 = getObraSample1();
        Obra obra2 = new Obra();
        assertThat(obra1).isNotEqualTo(obra2);

        obra2.setId(obra1.getId());
        assertThat(obra1).isEqualTo(obra2);

        obra2 = getObraSample2();
        assertThat(obra1).isNotEqualTo(obra2);
    }

    @Test
    void autorTest() {
        Obra obra = getObraRandomSampleGenerator();
        Autor autorBack = getAutorRandomSampleGenerator();

        obra.addAutor(autorBack);
        assertThat(obra.getAutors()).containsOnly(autorBack);

        obra.removeAutor(autorBack);
        assertThat(obra.getAutors()).doesNotContain(autorBack);

        obra.autors(new HashSet<>(Set.of(autorBack)));
        assertThat(obra.getAutors()).containsOnly(autorBack);

        obra.setAutors(new HashSet<>());
        assertThat(obra.getAutors()).doesNotContain(autorBack);
    }

    @Test
    void edicionTest() {
        Obra obra = getObraRandomSampleGenerator();
        Edicion edicionBack = getEdicionRandomSampleGenerator();

        obra.addEdicion(edicionBack);
        assertThat(obra.getEdicions()).containsOnly(edicionBack);
        assertThat(edicionBack.getObra()).isEqualTo(obra);

        obra.removeEdicion(edicionBack);
        assertThat(obra.getEdicions()).doesNotContain(edicionBack);
        assertThat(edicionBack.getObra()).isNull();

        obra.edicions(new HashSet<>(Set.of(edicionBack)));
        assertThat(obra.getEdicions()).containsOnly(edicionBack);
        assertThat(edicionBack.getObra()).isEqualTo(obra);

        obra.setEdicions(new HashSet<>());
        assertThat(obra.getEdicions()).doesNotContain(edicionBack);
        assertThat(edicionBack.getObra()).isNull();
    }

    @Test
    void resultadoTest() {
        Obra obra = getObraRandomSampleGenerator();
        ResultadoDeConsulta resultadoDeConsultaBack = getResultadoDeConsultaRandomSampleGenerator();

        obra.addResultado(resultadoDeConsultaBack);
        assertThat(obra.getResultados()).containsOnly(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getObra()).isEqualTo(obra);

        obra.removeResultado(resultadoDeConsultaBack);
        assertThat(obra.getResultados()).doesNotContain(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getObra()).isNull();

        obra.resultados(new HashSet<>(Set.of(resultadoDeConsultaBack)));
        assertThat(obra.getResultados()).containsOnly(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getObra()).isEqualTo(obra);

        obra.setResultados(new HashSet<>());
        assertThat(obra.getResultados()).doesNotContain(resultadoDeConsultaBack);
        assertThat(resultadoDeConsultaBack.getObra()).isNull();
    }
}
