package ma.enset.demandes.web;

import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import ma.enset.demandes.dto.DemandeDtos.*;
import ma.enset.demandes.model.Demande;
import ma.enset.demandes.repo.DemandeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demandes")
public class DemandeController {

    private final DemandeRepository demandes;
    private final EntityManager em;

    public DemandeController(DemandeRepository demandes, EntityManager em) {
        this.demandes = demandes; this.em = em;
    }

    @GetMapping
    public List<Demande> mesDemandes(Authentication auth) {
        return demandes.findByOwner(auth.getName());
    }

    @PostMapping
    public Demande creer(@Valid @RequestBody CreateRequest req, Authentication auth) {
        Demande d = new Demande();
        d.setObjet(req.objet);
        d.setDescription(req.description);
        d.setOwner(auth.getName());
        return demandes.save(d);
    }

    // CORRECTION V1 (IDOR) : on verifie que l'utilisateur connecte est le proprietaire.
    @GetMapping("/{id}")
    public ResponseEntity<Demande> consulter(@PathVariable Long id, Authentication auth) {
        Demande d = demandes.findById(id).orElse(null);
        if (d == null) return ResponseEntity.notFound().build();
        if (!d.getOwner().equals(auth.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(d);
    }

    // CORRECTION V3 (Injection SQL) : requete parametree, la valeur n'est plus concatenee.
    @GetMapping("/search")
    @SuppressWarnings("unchecked")
    public List<Object[]> rechercher(@RequestParam String objet, Authentication auth) {
        String sql = "SELECT id, objet, statut, owner FROM demandes "
                + "WHERE owner = :owner AND objet LIKE :motif";
        return em.createNativeQuery(sql)
                .setParameter("owner", auth.getName())
                .setParameter("motif", "%" + objet + "%")
                .getResultList();
    }
}
