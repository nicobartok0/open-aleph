package ar.edu.um.isa.openaleph.domain;

import static ar.edu.um.isa.openaleph.domain.AutorTestSamples.*;
import static ar.edu.um.isa.openaleph.domain.ObraTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AutorTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Autor.class);
        Autor autor1 = getAutorSample1();
        Autor autor2 = new Autor();
        assertThat(autor1).isNotEqualTo(autor2);

        autor2.setId(autor1.getId());
        assertThat(autor1).isEqualTo(autor2);

        autor2 = getAutorSample2();
        assertThat(autor1).isNotEqualTo(autor2);
    }

    @Test
    void obraTest() {
        Autor autor = getAutorRandomSampleGenerator();
        Obra obraBack = getObraRandomSampleGenerator();

        autor.addObra(obraBack);
        assertThat(autor.getObras()).containsOnly(obraBack);
        assertThat(obraBack.getAutors()).containsOnly(autor);

        autor.removeObra(obraBack);
        assertThat(autor.getObras()).doesNotContain(obraBack);
        assertThat(obraBack.getAutors()).doesNotContain(autor);

        autor.obras(new HashSet<>(Set.of(obraBack)));
        assertThat(autor.getObras()).containsOnly(obraBack);
        assertThat(obraBack.getAutors()).containsOnly(autor);

        autor.setObras(new HashSet<>());
        assertThat(autor.getObras()).doesNotContain(obraBack);
        assertThat(obraBack.getAutors()).doesNotContain(autor);
    }
}
