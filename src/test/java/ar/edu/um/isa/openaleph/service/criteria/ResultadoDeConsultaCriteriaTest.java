package ar.edu.um.isa.openaleph.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class ResultadoDeConsultaCriteriaTest {

    @Test
    void newResultadoDeConsultaCriteriaHasAllFiltersNullTest() {
        var resultadoDeConsultaCriteria = new ResultadoDeConsultaCriteria();
        assertThat(resultadoDeConsultaCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void resultadoDeConsultaCriteriaFluentMethodsCreatesFiltersTest() {
        var resultadoDeConsultaCriteria = new ResultadoDeConsultaCriteria();

        setAllFilters(resultadoDeConsultaCriteria);

        assertThat(resultadoDeConsultaCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void resultadoDeConsultaCriteriaCopyCreatesNullFilterTest() {
        var resultadoDeConsultaCriteria = new ResultadoDeConsultaCriteria();
        var copy = resultadoDeConsultaCriteria.copy();

        assertThat(resultadoDeConsultaCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(resultadoDeConsultaCriteria)
        );
    }

    @Test
    void resultadoDeConsultaCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var resultadoDeConsultaCriteria = new ResultadoDeConsultaCriteria();
        setAllFilters(resultadoDeConsultaCriteria);

        var copy = resultadoDeConsultaCriteria.copy();

        assertThat(resultadoDeConsultaCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(resultadoDeConsultaCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var resultadoDeConsultaCriteria = new ResultadoDeConsultaCriteria();

        assertThat(resultadoDeConsultaCriteria).hasToString("ResultadoDeConsultaCriteria{}");
    }

    private static void setAllFilters(ResultadoDeConsultaCriteria resultadoDeConsultaCriteria) {
        resultadoDeConsultaCriteria.id();
        resultadoDeConsultaCriteria.idRemoto();
        resultadoDeConsultaCriteria.tituloCrudo();
        resultadoDeConsultaCriteria.autorCrudo();
        resultadoDeConsultaCriteria.anioCrudo();
        resultadoDeConsultaCriteria.puntaje();
        resultadoDeConsultaCriteria.consultaId();
        resultadoDeConsultaCriteria.fuenteId();
        resultadoDeConsultaCriteria.obraId();
        resultadoDeConsultaCriteria.distinct();
    }

    private static Condition<ResultadoDeConsultaCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getIdRemoto()) &&
                condition.apply(criteria.getTituloCrudo()) &&
                condition.apply(criteria.getAutorCrudo()) &&
                condition.apply(criteria.getAnioCrudo()) &&
                condition.apply(criteria.getPuntaje()) &&
                condition.apply(criteria.getConsultaId()) &&
                condition.apply(criteria.getFuenteId()) &&
                condition.apply(criteria.getObraId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<ResultadoDeConsultaCriteria> copyFiltersAre(
        ResultadoDeConsultaCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getIdRemoto(), copy.getIdRemoto()) &&
                condition.apply(criteria.getTituloCrudo(), copy.getTituloCrudo()) &&
                condition.apply(criteria.getAutorCrudo(), copy.getAutorCrudo()) &&
                condition.apply(criteria.getAnioCrudo(), copy.getAnioCrudo()) &&
                condition.apply(criteria.getPuntaje(), copy.getPuntaje()) &&
                condition.apply(criteria.getConsultaId(), copy.getConsultaId()) &&
                condition.apply(criteria.getFuenteId(), copy.getFuenteId()) &&
                condition.apply(criteria.getObraId(), copy.getObraId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
