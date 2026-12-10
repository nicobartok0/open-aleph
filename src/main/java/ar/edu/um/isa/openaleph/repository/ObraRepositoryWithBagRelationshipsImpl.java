package ar.edu.um.isa.openaleph.repository;

import ar.edu.um.isa.openaleph.domain.Obra;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class ObraRepositoryWithBagRelationshipsImpl implements ObraRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String OBRAS_PARAMETER = "obras";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Obra> fetchBagRelationships(Optional<Obra> obra) {
        return obra.map(this::fetchAutors);
    }

    @Override
    public Page<Obra> fetchBagRelationships(Page<Obra> obras) {
        return new PageImpl<>(fetchBagRelationships(obras.getContent()), obras.getPageable(), obras.getTotalElements());
    }

    @Override
    public List<Obra> fetchBagRelationships(List<Obra> obras) {
        return Optional.of(obras).map(this::fetchAutors).orElse(List.of());
    }

    Obra fetchAutors(Obra result) {
        return entityManager
            .createQuery("select obra from Obra obra left join fetch obra.autors where obra.id = :id", Obra.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Obra> fetchAutors(List<Obra> obras) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, obras.size()).forEach(index -> order.put(obras.get(index).getId(), index));
        List<Obra> result = entityManager
            .createQuery("select obra from Obra obra left join fetch obra.autors where obra in :obras", Obra.class)
            .setParameter(OBRAS_PARAMETER, obras)
            .getResultList();
        result.sort((o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
