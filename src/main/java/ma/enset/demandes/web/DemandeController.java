package ma.enset.demandes.web;

import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import ma.enset.demandes.dto.DemandeDtos.*;
import ma.enset.demandes.model.Demande;
import ma.enset.demandes.repo.DemandeRepository;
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

    // Liste des demandes de l'utilisateur connecte
    @GetMapping
    public List<Demande> mesDemandes(Authentication auth) {
        return demandes.findByOwner(auth.getName());
    }

    // Creation d'une demande
    @PostMapping
    public Demande creer(@Valid @RequestBody CreateRequest req, Authentication auth) {
        Demande d = new Demande();
        d.setObjet(req.objet);
        d.setDescription(req.description);
        d.setOwner(auth.getName());
        return demandes.save(d);
    }

    // VULNERABILITE (Broken Access Control - IDOR / BOLA) :
    // la demande est renvoyee a partir de son id SANS verifier le proprietaire.
    // Version securisee : verifier que auth.getName().equals(d.getOwner()), sinon 403.
    @GetMapping("/{id}")
    public ResponseEntity<Demande> consulter(@PathVariable Long id, Authentication auth) {
        Demande d = demandes.findById(id).orElse(null);
        if (d == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(d);
    }

    // VULNERABILITE (Injection SQL) :
    // la valeur 'objet' est concatenee directement dans une requete SQL native.
    // Exemple d'exploitation : ' OR '1'='1
    // Version securisee : requete parametree (JPA / parametre nomme).
    @GetMapping("/search")
    @SuppressWarnings("unchecked")
    public List<Object[]> rechercher(@RequestParam String objet, Authentication auth) {
        String sql = "SELECT id, objet, statut, owner FROM demandes WHERE owner = '"
                + auth.getName() + "' AND objet LIKE '%" + objet + "%'";
        return em.createNativeQuery(sql).getResultList();
    }
}
