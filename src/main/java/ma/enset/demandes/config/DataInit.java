package ma.enset.demandes.config;

import ma.enset.demandes.model.Demande;
import ma.enset.demandes.model.Role;
import ma.enset.demandes.model.User;
import ma.enset.demandes.repo.DemandeRepository;
import ma.enset.demandes.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInit implements CommandLineRunner {

    private final UserRepository users;
    private final DemandeRepository demandes;
    private final PasswordEncoder encoder;

    public DataInit(UserRepository users, DemandeRepository demandes, PasswordEncoder encoder) {
        this.users = users; this.demandes = demandes; this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;

        users.save(new User("admin", encoder.encode("admin123"), Role.ADMIN));
        users.save(new User("alice", encoder.encode("alice123"), Role.USER));
        users.save(new User("bob", encoder.encode("bob123"), Role.USER));

        Demande d1 = new Demande();
        d1.setObjet("Acces VPN"); d1.setDescription("Demande d'acces VPN"); d1.setOwner("alice");
        demandes.save(d1);

        Demande d2 = new Demande();
        d2.setObjet("Nouveau badge"); d2.setDescription("Badge perdu"); d2.setOwner("bob");
        demandes.save(d2);
    }
}
