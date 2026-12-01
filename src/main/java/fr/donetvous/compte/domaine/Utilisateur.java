package fr.donetvous.compte.domaine;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import fr.donetvous.commun.erreur.Erreurs;
import fr.donetvous.commun.securite.Role;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    private String nomAffiche;

    private String motDePasseHash;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Enumerated(EnumType.STRING)
    private StatutCompte statut;

    private Instant dateInscription;

    @Version
    private long version;

    protected Utilisateur() {
    }

    private Utilisateur(String email, String nomAffiche, String motDePasseHash, Role role, Instant maintenant) {
        this.email = email;
        this.nomAffiche = nomAffiche;
        this.motDePasseHash = motDePasseHash;
        this.role = role;
        this.statut = StatutCompte.ACTIF;
        this.dateInscription = maintenant;
    }

    /** Nouveau compte membre, actif. */
    public static Utilisateur membre(String email, String nomAffiche, String motDePasseHash, Instant maintenant) {
        return new Utilisateur(email, nomAffiche, motDePasseHash, Role.MEMBRE, maintenant);
    }

    /** Nouveau compte administrateur, actif. */
    public static Utilisateur administrateur(String email, String nomAffiche, String motDePasseHash, Instant maintenant) {
        return new Utilisateur(email, nomAffiche, motDePasseHash, Role.ADMIN, maintenant);
    }

    /** Suspend le compte. Impossible pour un administrateur ou un compte déjà suspendu (409). */
    public void suspendre() {
        if (role == Role.ADMIN) {
            throw new Erreurs.Conflit("Un compte administrateur ne peut pas être suspendu.");
        }
        if (statut == StatutCompte.SUSPENDU) {
            throw new Erreurs.Conflit("Ce compte est déjà suspendu.");
        }
        statut = StatutCompte.SUSPENDU;
    }

    /** Réactive le compte (409 s'il est déjà actif). */
    public void reactiver() {
        if (statut == StatutCompte.ACTIF) {
            throw new Erreurs.Conflit("Ce compte est déjà actif.");
        }
        statut = StatutCompte.ACTIF;
    }

    /** Vrai si le compte n'est pas suspendu. */
    public boolean estActif() {
        return statut == StatutCompte.ACTIF;
    }

    /** Vrai si le compte est un compte membre. */
    public boolean estMembre() {
        return role == Role.MEMBRE;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getNomAffiche() {
        return nomAffiche;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public Role getRole() {
        return role;
    }

    public StatutCompte getStatut() {
        return statut;
    }

    public Instant getDateInscription() {
        return dateInscription;
    }

    public long getVersion() {
        return version;
    }
}
