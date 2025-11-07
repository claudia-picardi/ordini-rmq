package unito.taass.siamofusion.ordini.rmq.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import unito.taass.siamofusion.ordini.rmq.entities.Ordine;

import java.util.Optional;

public interface OrdiniRepo extends JpaRepository<Ordine, Integer> {
    boolean existsByTavoloId(int id);
    boolean existsByTavoloIdAndStatoNot(int id, Ordine.Stato stato);
    Optional<Ordine> findByTavoloIdAndStatoNot(int id, Ordine.Stato stato);
    Optional<Ordine> findByTavoloId(int tavoloId);
}
