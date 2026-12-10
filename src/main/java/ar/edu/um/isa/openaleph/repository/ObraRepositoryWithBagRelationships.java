package ar.edu.um.isa.openaleph.repository;

import ar.edu.um.isa.openaleph.domain.Obra;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;

public interface ObraRepositoryWithBagRelationships {
    Optional<Obra> fetchBagRelationships(Optional<Obra> obra);

    List<Obra> fetchBagRelationships(List<Obra> obras);

    Page<Obra> fetchBagRelationships(Page<Obra> obras);
}
