package ar.edu.um.isa.openaleph.domain;

import static ar.edu.um.isa.openaleph.domain.EdicionTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.EjemplarTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.PrestamoTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EjemplarTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Ejemplar.class);
        Ejemplar ejemplar1 = getEjemplarSample1();
        Ejemplar ejemplar2 = new Ejemplar();
        assertThat(ejemplar1).isNotEqualTo(ejemplar2);

        ejemplar2.setId(ejemplar1.getId());
        assertThat(ejemplar1).isEqualTo(ejemplar2);

        ejemplar2 = getEjemplarSample2();
        assertThat(ejemplar1).isNotEqualTo(ejemplar2);
    }

    @Test
    void edicionTest() {
        Ejemplar ejemplar = getEjemplarRandomSampleGenerator();
        Edicion edicionBack = getEdicionRandomSampleGenerator();

        ejemplar.setEdicion(edicionBack);
        assertThat(ejemplar.getEdicion()).isEqualTo(edicionBack);

        ejemplar.edicion(null);
        assertThat(ejemplar.getEdicion()).isNull();
    }

    @Test
    void prestamoTest() {
        Ejemplar ejemplar = getEjemplarRandomSampleGenerator();
        Prestamo prestamoBack = getPrestamoRandomSampleGenerator();

        ejemplar.addPrestamo(prestamoBack);
        assertThat(ejemplar.getPrestamos()).containsOnly(prestamoBack);
        assertThat(prestamoBack.getEjemplar()).isEqualTo(ejemplar);

        ejemplar.removePrestamo(prestamoBack);
        assertThat(ejemplar.getPrestamos()).doesNotContain(prestamoBack);
        assertThat(prestamoBack.getEjemplar()).isNull();

        ejemplar.prestamos(new HashSet<>(Set.of(prestamoBack)));
        assertThat(ejemplar.getPrestamos()).containsOnly(prestamoBack);
        assertThat(prestamoBack.getEjemplar()).isEqualTo(ejemplar);

        ejemplar.setPrestamos(new HashSet<>());
        assertThat(ejemplar.getPrestamos()).doesNotContain(prestamoBack);
        assertThat(prestamoBack.getEjemplar()).isNull();
    }
}
