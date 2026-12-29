package ma.enset.demandes.model;

import jakarta.persistence.*;

@Entity
@Table(name = "demandes")
public class Demande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String objet;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private String statut = "EN_ATTENTE";

    // nom d'utilisateur du proprietaire de la demande
    @Column(nullable = false)
    private String owner;

    public Demande() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getObjet() { return objet; }
    public void setObjet(String objet) { this.objet = objet; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
}
