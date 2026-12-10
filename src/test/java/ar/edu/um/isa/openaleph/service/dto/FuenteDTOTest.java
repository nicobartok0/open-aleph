package ar.edu.um.isa.openaleph.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class FuenteDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(FuenteDTO.class);
        FuenteDTO fuenteDTO1 = new FuenteDTO();
        fuenteDTO1.setId(1L);
        FuenteDTO fuenteDTO2 = new FuenteDTO();
        assertThat(fuenteDTO1).isNotEqualTo(fuenteDTO2);
        fuenteDTO2.setId(fuenteDTO1.getId());
        assertThat(fuenteDTO1).isEqualTo(fuenteDTO2);
        fuenteDTO2.setId(2L);
        assertThat(fuenteDTO1).isNotEqualTo(fuenteDTO2);
        fuenteDTO1.setId(null);
        assertThat(fuenteDTO1).isNotEqualTo(fuenteDTO2);
    }
}
