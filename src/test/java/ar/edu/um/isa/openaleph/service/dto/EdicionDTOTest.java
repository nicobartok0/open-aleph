package ar.edu.um.isa.openaleph.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EdicionDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(EdicionDTO.class);
        EdicionDTO edicionDTO1 = new EdicionDTO();
        edicionDTO1.setId(1L);
        EdicionDTO edicionDTO2 = new EdicionDTO();
        assertThat(edicionDTO1).isNotEqualTo(edicionDTO2);
        edicionDTO2.setId(edicionDTO1.getId());
        assertThat(edicionDTO1).isEqualTo(edicionDTO2);
        edicionDTO2.setId(2L);
        assertThat(edicionDTO1).isNotEqualTo(edicionDTO2);
        edicionDTO1.setId(null);
        assertThat(edicionDTO1).isNotEqualTo(edicionDTO2);
    }
}
