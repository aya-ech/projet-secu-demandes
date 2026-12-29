package ma.enset.demandes.web;

import jakarta.validation.Valid;
import ma.enset.demandes.dto.AuthDtos.*;
import ma.enset.demandes.model.Role;
import ma.enset.demandes.model.User;
import ma.enset.demandes.repo.UserRepository;
import ma.enset.demandes.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository users, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.users = users; this.encoder = encoder; this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (users.existsByUsername(req.username)) {
            return ResponseEntity.badRequest().body("Nom d'utilisateur deja pris");
        }
        User u = new User(req.username, encoder.encode(req.password), Role.USER);
        users.save(u);
        return ResponseEntity.ok("Utilisateur cree");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        User u = users.findByUsername(req.username).orElse(null);
        if (u == null || !encoder.matches(req.password, u.getPassword())) {
            return ResponseEntity.status(401).body("Identifiants invalides");
        }
        String token = jwtUtil.generate(u.getUsername(), u.getRole().name());
        return ResponseEntity.ok(new TokenResponse(token, u.getRole().name()));
    }
}
