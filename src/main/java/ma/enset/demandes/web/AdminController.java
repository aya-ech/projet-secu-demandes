package ma.enset.demandes.web;

import jakarta.validation.Valid;
import ma.enset.demandes.dto.DemandeDtos.StatutRequest;
import ma.enset.demandes.model.Demande;
import ma.enset.demandes.model.User;
import ma.enset.demandes.repo.DemandeRepository;
import ma.enset.demandes.repo.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository users;
    private final DemandeRepository demandes;

    public AdminController(UserRepository users, DemandeRepository demandes) {
        this.users = users; this.demandes = demandes;
    }

    // VULNERABILITE (Broken Access Control - escalade verticale) :
    // aucune verification du role ADMIN ici ni dans SecurityConfig (version vulnerable).
    // Version securisee : @PreAuthorize("hasRole('ADMIN')").
    @GetMapping("/users")
    public List<User> tousLesUtilisateurs() {
        return users.findAll();
    }

    @GetMapping("/demandes")
    public List<Demande> toutesLesDemandes() {
        return demandes.findAll();
    }

    @PatchMapping("/demandes/{id}")
    public ResponseEntity<Demande> changerStatut(@PathVariable Long id,
                                                 @Valid @RequestBody StatutRequest req) {
        Demande d = demandes.findById(id).orElse(null);
        if (d == null) return ResponseEntity.notFound().build();
        d.setStatut(req.statut);
        return ResponseEntity.ok(demandes.save(d));
    }
}
