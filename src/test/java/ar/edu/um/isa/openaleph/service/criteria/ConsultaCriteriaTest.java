package ar.edu.um.isa.openaleph.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class ConsultaCriteriaTest {

    @Test
    void newConsultaCriteriaHasAllFiltersNullTest() {
        var consultaCriteria = new ConsultaCriteria();
        assertThat(consultaCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void consultaCriteriaFluentMethodsCreatesFiltersTest() {
        var consultaCriteria = new ConsultaCriteria();

        setAllFilters(consultaCriteria);

        assertThat(consultaCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void consultaCriteriaCopyCreatesNullFilterTest() {
        var consultaCriteria = new ConsultaCriteria();
        var copy = consultaCriteria.copy();

        assertThat(consultaCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(consultaCriteria)
        );
    }

    @Test
    void consultaCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var consultaCriteria = new ConsultaCriteria();
        setAllFilters(consultaCriteria);

        var copy = consultaCriteria.copy();

        assertThat(consultaCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(consultaCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var consultaCriteria = new ConsultaCriteria();

        assertThat(consultaCriteria).hasToString("ConsultaCriteria{}");
    }

    private static void setAllFilters(ConsultaCriteria consultaCriteria) {
        consultaCriteria.id();
        consultaCriteria.termino();
        consultaCriteria.ejecutadaEn();
        consultaCriteria.duracionMs();
        consultaCriteria.cantidadTotal();
        consultaCriteria.cantidadFusionada();
        consultaCriteria.exito();
        consultaCriteria.usuarioId();
        consultaCriteria.resultadoId();
        consultaCriteria.distinct();
    }

    private static Condition<ConsultaCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getTermino()) &&
                condition.apply(criteria.getEjecutadaEn()) &&
                condition.apply(criteria.getDuracionMs()) &&
                condition.apply(criteria.getCantidadTotal()) &&
                condition.apply(criteria.getCantidadFusionada()) &&
                condition.apply(criteria.getExito()) &&
                condition.apply(criteria.getUsuarioId()) &&
                condition.apply(criteria.getResultadoId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<ConsultaCriteria> copyFiltersAre(ConsultaCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getTermino(), copy.getTermino()) &&
                condition.apply(criteria.getEjecutadaEn(), copy.getEjecutadaEn()) &&
                condition.apply(criteria.getDuracionMs(), copy.getDuracionMs()) &&
                condition.apply(criteria.getCantidadTotal(), copy.getCantidadTotal()) &&
                condition.apply(criteria.getCantidadFusionada(), copy.getCantidadFusionada()) &&
                condition.apply(criteria.getExito(), copy.getExito()) &&
                condition.apply(criteria.getUsuarioId(), copy.getUsuarioId()) &&
                condition.apply(criteria.getResultadoId(), copy.getResultadoId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
