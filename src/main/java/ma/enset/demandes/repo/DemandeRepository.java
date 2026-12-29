package ma.enset.demandes.repo;

import ma.enset.demandes.model.Demande;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DemandeRepository extends JpaRepository<Demande, Long> {
    List<Demande> findByOwner(String owner);
}
