package ar.edu.um.isa.openaleph.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class EjemplarCriteriaTest {

    @Test
    void newEjemplarCriteriaHasAllFiltersNullTest() {
        var ejemplarCriteria = new EjemplarCriteria();
        assertThat(ejemplarCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void ejemplarCriteriaFluentMethodsCreatesFiltersTest() {
        var ejemplarCriteria = new EjemplarCriteria();

        setAllFilters(ejemplarCriteria);

        assertThat(ejemplarCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void ejemplarCriteriaCopyCreatesNullFilterTest() {
        var ejemplarCriteria = new EjemplarCriteria();
        var copy = ejemplarCriteria.copy();

        assertThat(ejemplarCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(ejemplarCriteria)
        );
    }

    @Test
    void ejemplarCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var ejemplarCriteria = new EjemplarCriteria();
        setAllFilters(ejemplarCriteria);

        var copy = ejemplarCriteria.copy();

        assertThat(ejemplarCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(ejemplarCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var ejemplarCriteria = new EjemplarCriteria();

        assertThat(ejemplarCriteria).hasToString("EjemplarCriteria{}");
    }

    private static void setAllFilters(EjemplarCriteria ejemplarCriteria) {
        ejemplarCriteria.id();
        ejemplarCriteria.codigoBarras();
        ejemplarCriteria.estado();
        ejemplarCriteria.ubicacion();
        ejemplarCriteria.edicionId();
        ejemplarCriteria.prestamoId();
        ejemplarCriteria.distinct();
    }

    private static Condition<EjemplarCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCodigoBarras()) &&
                condition.apply(criteria.getEstado()) &&
                condition.apply(criteria.getUbicacion()) &&
                condition.apply(criteria.getEdicionId()) &&
                condition.apply(criteria.getPrestamoId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<EjemplarCriteria> copyFiltersAre(EjemplarCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getCodigoBarras(), copy.getCodigoBarras()) &&
                condition.apply(criteria.getEstado(), copy.getEstado()) &&
                condition.apply(criteria.getUbicacion(), copy.getUbicacion()) &&
                condition.apply(criteria.getEdicionId(), copy.getEdicionId()) &&
                condition.apply(criteria.getPrestamoId(), copy.getPrestamoId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
