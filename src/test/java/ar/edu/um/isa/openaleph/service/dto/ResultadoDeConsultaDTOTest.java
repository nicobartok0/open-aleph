package ar.edu.um.isa.openaleph.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.um.isa.openaleph.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ResultadoDeConsultaDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ResultadoDeConsultaDTO.class);
        ResultadoDeConsultaDTO resultadoDeConsultaDTO1 = new ResultadoDeConsultaDTO();
        resultadoDeConsultaDTO1.setId(1L);
        ResultadoDeConsultaDTO resultadoDeConsultaDTO2 = new ResultadoDeConsultaDTO();
        assertThat(resultadoDeConsultaDTO1).isNotEqualTo(resultadoDeConsultaDTO2);
        resultadoDeConsultaDTO2.setId(resultadoDeConsultaDTO1.getId());
        assertThat(resultadoDeConsultaDTO1).isEqualTo(resultadoDeConsultaDTO2);
        resultadoDeConsultaDTO2.setId(2L);
        assertThat(resultadoDeConsultaDTO1).isNotEqualTo(resultadoDeConsultaDTO2);
        resultadoDeConsultaDTO1.setId(null);
        assertThat(resultadoDeConsultaDTO1).isNotEqualTo(resultadoDeConsultaDTO2);
    }
}
