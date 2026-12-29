package ma.enset.demandes.web;

import jakarta.validation.Valid;
import ma.enset.demandes.dto.DemandeDtos.StatutRequest;
import ma.enset.demandes.model.Demande;
import ma.enset.demandes.model.User;
import ma.enset.demandes.repo.DemandeRepository;
import ma.enset.demandes.repo.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// CORRECTION V2 : controle d'acces au niveau des methodes (defense en profondeur).
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository users;
    private final DemandeRepository demandes;

    public AdminController(UserRepository users, DemandeRepository demandes) {
        this.users = users; this.demandes = demandes;
    }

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
