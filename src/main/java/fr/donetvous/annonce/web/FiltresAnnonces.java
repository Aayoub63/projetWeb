package fr.donetvous.annonce.web;

import java.util.List;
import java.util.Set;

import fr.donetvous.annonce.domaine.CriteresRecherche;
import fr.donetvous.annonce.domaine.Etat;
import fr.donetvous.annonce.domaine.ModeRemise;

/**
 * Paramètres de recherche de GET /annonces, identiques pour le HTML et l'API :
 * ?q=&departement=&etat=&modeRemise=&motCle=&motCle=&auteur=&disponibles=true
 */
public record FiltresAnnonces(String q, String departement, Etat etat, ModeRemise modeRemise,
                              List<String> motCle, Long auteur, Boolean disponibles) {

    /** Traduit les paramètres de l'URL en critères de recherche. */
    public CriteresRecherche criteres() {
        return new CriteresRecherche(q, departement, etat, modeRemise,
                motCle == null ? Set.of() : Set.copyOf(motCle), auteur, Boolean.TRUE.equals(disponibles));
    }

    /** Vrai si aucun filtre n'est renseigné. */
    public boolean estVide() {
        return criteres().estVide() && auteur == null;
    }
}
