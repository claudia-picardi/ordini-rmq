package unito.taass.siamofusion.ordini.rmq.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import unito.taass.siamofusion.ordini.rmq.entities.ElementoMenu;

@Repository
public interface ElementiMenuRepo extends JpaRepository<ElementoMenu, Integer> {
}
