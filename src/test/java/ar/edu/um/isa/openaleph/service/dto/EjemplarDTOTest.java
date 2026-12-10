package ar.edu.um.isa.openaleph.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EjemplarDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(EjemplarDTO.class);
        EjemplarDTO ejemplarDTO1 = new EjemplarDTO();
        ejemplarDTO1.setId(1L);
        EjemplarDTO ejemplarDTO2 = new EjemplarDTO();
        assertThat(ejemplarDTO1).isNotEqualTo(ejemplarDTO2);
        ejemplarDTO2.setId(ejemplarDTO1.getId());
        assertThat(ejemplarDTO1).isEqualTo(ejemplarDTO2);
        ejemplarDTO2.setId(2L);
        assertThat(ejemplarDTO1).isNotEqualTo(ejemplarDTO2);
        ejemplarDTO1.setId(null);
        assertThat(ejemplarDTO1).isNotEqualTo(ejemplarDTO2);
    }
}
