package ar.edu.um.isa.openaleph.domain;

import static ar.edu.um.isa.openaleph.domain.EdicionTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.EjemplarTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.FuenteTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.ObraTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EdicionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Edicion.class);
        Edicion edicion1 = getEdicionSample1();
        Edicion edicion2 = new Edicion();
        assertThat(edicion1).isNotEqualTo(edicion2);

        edicion2.setId(edicion1.getId());
        assertThat(edicion1).isEqualTo(edicion2);

        edicion2 = getEdicionSample2();
        assertThat(edicion1).isNotEqualTo(edicion2);
    }

    @Test
    void obraTest() {
        Edicion edicion = getEdicionRandomSampleGenerator();
        Obra obraBack = getObraRandomSampleGenerator();

        edicion.setObra(obraBack);
        assertThat(edicion.getObra()).isEqualTo(obraBack);

        edicion.obra(null);
        assertThat(edicion.getObra()).isNull();
    }

    @Test
    void fuenteTest() {
        Edicion edicion = getEdicionRandomSampleGenerator();
        Fuente fuenteBack = getFuenteRandomSampleGenerator();

        edicion.setFuente(fuenteBack);
        assertThat(edicion.getFuente()).isEqualTo(fuenteBack);

        edicion.fuente(null);
        assertThat(edicion.getFuente()).isNull();
    }

    @Test
    void ejemplarTest() {
        Edicion edicion = getEdicionRandomSampleGenerator();
        Ejemplar ejemplarBack = getEjemplarRandomSampleGenerator();

        edicion.addEjemplar(ejemplarBack);
        assertThat(edicion.getEjemplars()).containsOnly(ejemplarBack);
        assertThat(ejemplarBack.getEdicion()).isEqualTo(edicion);

        edicion.removeEjemplar(ejemplarBack);
        assertThat(edicion.getEjemplars()).doesNotContain(ejemplarBack);
        assertThat(ejemplarBack.getEdicion()).isNull();

        edicion.ejemplars(new HashSet<>(Set.of(ejemplarBack)));
        assertThat(edicion.getEjemplars()).containsOnly(ejemplarBack);
        assertThat(ejemplarBack.getEdicion()).isEqualTo(edicion);

        edicion.setEjemplars(new HashSet<>());
        assertThat(edicion.getEjemplars()).doesNotContain(ejemplarBack);
        assertThat(ejemplarBack.getEdicion()).isNull();
    }
}
