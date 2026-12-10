package ar.edu.um.isa.openaleph.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class EdicionCriteriaTest {

    @Test
    void newEdicionCriteriaHasAllFiltersNullTest() {
        var edicionCriteria = new EdicionCriteria();
        assertThat(edicionCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void edicionCriteriaFluentMethodsCreatesFiltersTest() {
        var edicionCriteria = new EdicionCriteria();

        setAllFilters(edicionCriteria);

        assertThat(edicionCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void edicionCriteriaCopyCreatesNullFilterTest() {
        var edicionCriteria = new EdicionCriteria();
        var copy = edicionCriteria.copy();

        assertThat(edicionCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(edicionCriteria)
        );
    }

    @Test
    void edicionCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var edicionCriteria = new EdicionCriteria();
        setAllFilters(edicionCriteria);

        var copy = edicionCriteria.copy();

        assertThat(edicionCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(edicionCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var edicionCriteria = new EdicionCriteria();

        assertThat(edicionCriteria).hasToString("EdicionCriteria{}");
    }

    private static void setAllFilters(EdicionCriteria edicionCriteria) {
        edicionCriteria.id();
        edicionCriteria.isbn();
        edicionCriteria.editorial();
        edicionCriteria.anioEdicion();
        edicionCriteria.paginas();
        edicionCriteria.idioma();
        edicionCriteria.idRemoto();
        edicionCriteria.enlaceLectura();
        edicionCriteria.formatoLectura();
        edicionCriteria.obraId();
        edicionCriteria.fuenteId();
        edicionCriteria.ejemplarId();
        edicionCriteria.distinct();
    }

    private static Condition<EdicionCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getIsbn()) &&
                condition.apply(criteria.getEditorial()) &&
                condition.apply(criteria.getAnioEdicion()) &&
                condition.apply(criteria.getPaginas()) &&
                condition.apply(criteria.getIdioma()) &&
                condition.apply(criteria.getIdRemoto()) &&
                condition.apply(criteria.getEnlaceLectura()) &&
                condition.apply(criteria.getFormatoLectura()) &&
                condition.apply(criteria.getObraId()) &&
                condition.apply(criteria.getFuenteId()) &&
                condition.apply(criteria.getEjemplarId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<EdicionCriteria> copyFiltersAre(EdicionCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getIsbn(), copy.getIsbn()) &&
                condition.apply(criteria.getEditorial(), copy.getEditorial()) &&
                condition.apply(criteria.getAnioEdicion(), copy.getAnioEdicion()) &&
                condition.apply(criteria.getPaginas(), copy.getPaginas()) &&
                condition.apply(criteria.getIdioma(), copy.getIdioma()) &&
                condition.apply(criteria.getIdRemoto(), copy.getIdRemoto()) &&
                condition.apply(criteria.getEnlaceLectura(), copy.getEnlaceLectura()) &&
                condition.apply(criteria.getFormatoLectura(), copy.getFormatoLectura()) &&
                condition.apply(criteria.getObraId(), copy.getObraId()) &&
                condition.apply(criteria.getFuenteId(), copy.getFuenteId()) &&
                condition.apply(criteria.getEjemplarId(), copy.getEjemplarId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
