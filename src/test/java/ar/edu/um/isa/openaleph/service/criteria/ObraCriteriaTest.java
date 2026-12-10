package ar.edu.um.isa.openaleph.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class ObraCriteriaTest {

    @Test
    void newObraCriteriaHasAllFiltersNullTest() {
        var obraCriteria = new ObraCriteria();
        assertThat(obraCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void obraCriteriaFluentMethodsCreatesFiltersTest() {
        var obraCriteria = new ObraCriteria();

        setAllFilters(obraCriteria);

        assertThat(obraCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void obraCriteriaCopyCreatesNullFilterTest() {
        var obraCriteria = new ObraCriteria();
        var copy = obraCriteria.copy();

        assertThat(obraCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(obraCriteria)
        );
    }

    @Test
    void obraCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var obraCriteria = new ObraCriteria();
        setAllFilters(obraCriteria);

        var copy = obraCriteria.copy();

        assertThat(obraCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(obraCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var obraCriteria = new ObraCriteria();

        assertThat(obraCriteria).hasToString("ObraCriteria{}");
    }

    private static void setAllFilters(ObraCriteria obraCriteria) {
        obraCriteria.id();
        obraCriteria.titulo();
        obraCriteria.tituloNormalizado();
        obraCriteria.anioOriginal();
        obraCriteria.sinopsis();
        obraCriteria.portadaUrl();
        obraCriteria.autorId();
        obraCriteria.edicionId();
        obraCriteria.resultadoId();
        obraCriteria.distinct();
    }

    private static Condition<ObraCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getTitulo()) &&
                condition.apply(criteria.getTituloNormalizado()) &&
                condition.apply(criteria.getAnioOriginal()) &&
                condition.apply(criteria.getSinopsis()) &&
                condition.apply(criteria.getPortadaUrl()) &&
                condition.apply(criteria.getAutorId()) &&
                condition.apply(criteria.getEdicionId()) &&
                condition.apply(criteria.getResultadoId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<ObraCriteria> copyFiltersAre(ObraCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getTitulo(), copy.getTitulo()) &&
                condition.apply(criteria.getTituloNormalizado(), copy.getTituloNormalizado()) &&
                condition.apply(criteria.getAnioOriginal(), copy.getAnioOriginal()) &&
                condition.apply(criteria.getSinopsis(), copy.getSinopsis()) &&
                condition.apply(criteria.getPortadaUrl(), copy.getPortadaUrl()) &&
                condition.apply(criteria.getAutorId(), copy.getAutorId()) &&
                condition.apply(criteria.getEdicionId(), copy.getEdicionId()) &&
                condition.apply(criteria.getResultadoId(), copy.getResultadoId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
