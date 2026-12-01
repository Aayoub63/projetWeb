package fr.donetvous.recherche.domaine;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import fr.donetvous.annonce.domaine.CriteresRecherche;
import fr.donetvous.annonce.domaine.Departement;
import fr.donetvous.annonce.domaine.Etat;
import fr.donetvous.annonce.domaine.ModeRemise;
import fr.donetvous.commun.erreur.Erreurs;
import fr.donetvous.compte.domaine.Utilisateur;

@Entity
@Table(name = "recherche_sauvegardee")
public class RechercheSauvegardee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "proprietaire_id")
    private Utilisateur proprietaire;

    private String nom;

    private String texte;

    @ManyToOne
    @JoinColumn(name = "departement_code")
    private Departement departement;

    @Enumerated(EnumType.STRING)
    private Etat etat;

    @Enumerated(EnumType.STRING)
    private ModeRemise modeRemise;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recherche_mot_cle", joinColumns = @JoinColumn(name = "recherche_id"))
    @Column(name = "mot_cle")
    private Set<String> motsCles = new LinkedHashSet<>();

    private boolean notificationsActives;

    private Instant dateCreation;

    @Version
    private long version;

    protected RechercheSauvegardee() {
    }

    /** Nouvelle recherche sauvegardée (422 si elle n'a aucun critère). */
    public static RechercheSauvegardee creer(Utilisateur proprietaire, String nom, CriteresRecherche criteres,
                                             Departement departement, boolean notificationsActives, Instant maintenant) {
        RechercheSauvegardee recherche = new RechercheSauvegardee();
        recherche.proprietaire = proprietaire;
        recherche.dateCreation = maintenant;
        recherche.redefinir(nom, criteres, departement, notificationsActives);
        return recherche;
    }

    /** Remplace le nom, les critères et le choix des notifications. */
    public void redefinir(String nouveauNom, CriteresRecherche criteres, Departement nouveauDepartement, boolean alertes) {
        if (criteres.estVide()) {
            throw new Erreurs.Invalide("Une recherche sauvegardée doit avoir au moins un critère.");
        }
        nom = nouveauNom.trim();
        texte = criteres.texte();
        departement = nouveauDepartement;
        etat = criteres.etat();
        modeRemise = criteres.modeRemise();
        motsCles.clear();
        motsCles.addAll(criteres.motsCles());
        notificationsActives = alertes;
    }

    /** Active ou désactive les notifications. */
    public void changerNotifications(boolean actives) {
        notificationsActives = actives;
    }

    /** Critères de la recherche, sous la même forme que ceux de la recherche d'annonces. */
    public CriteresRecherche criteres() {
        return new CriteresRecherche(texte, departement == null ? null : departement.getCode(), etat, modeRemise,
                motsCles, null, false);
    }

    public Long getId() {
        return id;
    }

    public Utilisateur getProprietaire() {
        return proprietaire;
    }

    public String getNom() {
        return nom;
    }

    public boolean isNotificationsActives() {
        return notificationsActives;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }

    public long getVersion() {
        return version;
    }
}
