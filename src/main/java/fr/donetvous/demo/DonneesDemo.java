package fr.donetvous.demo;

import java.util.List;
import java.util.Set;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import fr.donetvous.annonce.application.AnnonceService;
import fr.donetvous.annonce.domaine.Annonce;
import fr.donetvous.annonce.domaine.ContenuAnnonce;
import fr.donetvous.annonce.domaine.CriteresRecherche;
import fr.donetvous.annonce.domaine.Etat;
import fr.donetvous.annonce.domaine.ModeRemise;
import fr.donetvous.commun.securite.Acteur;
import fr.donetvous.commun.securite.Role;
import fr.donetvous.compte.application.CompteService;
import fr.donetvous.lot.application.LotService;
import fr.donetvous.messagerie.application.ConversationService;
import fr.donetvous.recherche.application.RechercheSauvegardeeService;

/**
 * Jeu de démonstration du profil dev uniquement (app.donnees-demo=true). Les comptes et les
 * annonces sont fictifs et présentés comme tels ; ils passent par les services, donc par les
 * mêmes règles métier que l'application.
 */
@Component
@Order(2)
@ConditionalOnProperty(name = "app.donnees-demo", havingValue = "true")
public class DonneesDemo implements ApplicationRunner {

    public static final String MOT_DE_PASSE = "demo-donetvous";

    private final CompteService comptes;
    private final AnnonceService annonces;
    private final LotService lots;
    private final RechercheSauvegardeeService recherches;
    private final ConversationService conversations;

    public DonneesDemo(CompteService comptes, AnnonceService annonces, LotService lots,
                       RechercheSauvegardeeService recherches, ConversationService conversations) {
        this.comptes = comptes;
        this.annonces = annonces;
        this.lots = lots;
        this.recherches = recherches;
        this.conversations = conversations;
    }

    @Override
    public void run(ApplicationArguments args) {
        Acteur alice = membre("alice@exemple.test", "Alice (démo)");
        Acteur bruno = membre("bruno@exemple.test", "Bruno (démo)");
        Acteur chloe = membre("chloe@exemple.test", "Chloé (démo)");

        recherches.creer(chloe, "Vélos dans le Puy-de-Dôme",
                CriteresRecherche.de(null, "63", null, null, List.of("velo")), true);

        Annonce velo = annonces.publier(alice, contenu("Vélo de ville", "Vélo 26 pouces, freins révisés.",
                Etat.BON, "63", "Clermont-Ferrand", ModeRemise.MAIN_PROPRE, "vélo", "sport"));
        Annonce casque = annonces.publier(alice, contenu("Casque de vélo", "Taille M, jamais tombé.",
                Etat.TRES_BON, "63", "Clermont-Ferrand", ModeRemise.ENVOI_POSSIBLE, "vélo", "sécurité"));
        Annonce antivol = annonces.publier(alice, contenu("Antivol en U", "Avec ses deux clés.",
                Etat.USAGE, "63", "Clermont-Ferrand", ModeRemise.ENVOI_POSSIBLE, "vélo"));
        annonces.publier(bruno, contenu("Étagère en pin", "80 x 180 cm, 5 tablettes. À démonter sur place.",
                Etat.BON, "69", "Lyon", ModeRemise.MAIN_PROPRE, "meuble", "rangement"));
        annonces.publier(bruno, contenu("Lot de romans policiers", "Une vingtaine de livres de poche.",
                Etat.USAGE, "69", "Villeurbanne", ModeRemise.ENVOI_POSSIBLE, "livres"));
        annonces.publier(chloe, contenu("Cafetière italienne", "6 tasses, joint changé.",
                Etat.TRES_BON, "75", "Paris", ModeRemise.ENVOI_POSSIBLE, "cuisine"));

        lots.creer(alice, "Équipement vélo complet", List.of(casque.getId(), antivol.getId()));
        conversations.contacterPourAnnonce(bruno, velo.getId(),
                "Bonjour, le vélo est-il toujours disponible ? Je peux passer samedi.");
    }

    private Acteur membre(String email, String nom) {
        return new Acteur(comptes.inscrire(new CompteService.Inscription(email, nom, MOT_DE_PASSE)).getId(), Role.MEMBRE);
    }

    private static ContenuAnnonce contenu(String titre, String description, Etat etat, String departement, String ville,
                                          ModeRemise mode, String... motsCles) {
        return new ContenuAnnonce(titre, description, etat, departement, ville, mode, Set.of(motsCles));
    }
}
