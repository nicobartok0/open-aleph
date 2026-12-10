package ar.edu.um.isa.openaleph.domain;

import static ar.edu.um.isa.openaleph.domain.EjemplarTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.PrestamoTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PrestamoTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Prestamo.class);
        Prestamo prestamo1 = getPrestamoSample1();
        Prestamo prestamo2 = new Prestamo();
        assertThat(prestamo1).isNotEqualTo(prestamo2);

        prestamo2.setId(prestamo1.getId());
        assertThat(prestamo1).isEqualTo(prestamo2);

        prestamo2 = getPrestamoSample2();
        assertThat(prestamo1).isNotEqualTo(prestamo2);
    }

    @Test
    void ejemplarTest() {
        Prestamo prestamo = getPrestamoRandomSampleGenerator();
        Ejemplar ejemplarBack = getEjemplarRandomSampleGenerator();

        prestamo.setEjemplar(ejemplarBack);
        assertThat(prestamo.getEjemplar()).isEqualTo(ejemplarBack);

        prestamo.ejemplar(null);
        assertThat(prestamo.getEjemplar()).isNull();
    }
}
