package fr.donetvous.lot.application;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.donetvous.annonce.application.ConsultationAnnonces;
import fr.donetvous.annonce.domaine.Annonce;
import fr.donetvous.annonce.domaine.Visibilite;
import fr.donetvous.commun.erreur.Erreurs;
import fr.donetvous.commun.http.Paginations;
import fr.donetvous.commun.securite.Acteur;
import fr.donetvous.compte.domaine.StatutCompte;
import fr.donetvous.lot.domaine.Lot;
import fr.donetvous.lot.domaine.LotRepository;
import fr.donetvous.lot.domaine.StatutLot;

@Service
@Transactional(readOnly = true)
public class ConsultationLots {

    private final LotRepository lots;
    private final ConsultationAnnonces annonces;
    private final LotPermissions permissions;

    public ConsultationLots(LotRepository lots, ConsultationAnnonces annonces, LotPermissions permissions) {
        this.lots = lots;
        this.annonces = annonces;
        this.permissions = permissions;
    }

    /** Lot visible par l'acteur, ou 404. */
    public Lot consulter(Acteur acteur, Long id) {
        Lot lot = trouver(id);
        if (!estVisible(acteur, lot)) {
            throw new Erreurs.Introuvable("Lot introuvable.");
        }
        return lot;
    }

    /** Vrai si l'acteur peut voir ce lot. */
    public boolean estVisible(Acteur acteur, Lot lot) {
        return permissions.peutConsulter(acteur, lot, annonces.duLot(lot.getId()));
    }

    /** Accès interne, sans contrôle de droits, pour les autres modules. */
    public Lot trouver(Long id) {
        return lots.findById(id).orElseThrow(() -> new Erreurs.Introuvable("Lot introuvable."));
    }

    /** Annonces d'un lot. */
    public List<Annonce> annoncesDe(Lot lot) {
        return annonces.duLot(lot.getId());
    }

    /** Annonces de chaque lot d'une page, chargées en une seule requête. */
    public Map<Long, List<Annonce>> annoncesDe(Page<Lot> page) {
        return annonces.parLot(page.map(Lot::getId).getContent());
    }

    /** Lots publics : en cours, donneur actif, aucune annonce masquée. */
    public Page<Lot> visibles(Pageable pageable) {
        return lots.visibles(EnumSet.of(StatutLot.DISPONIBLE, StatutLot.RESERVE), StatutCompte.ACTIF,
                Visibilite.MASQUEE, Paginations.sansTri(pageable));
    }

    /** Lots créés par l'acteur, les plus récents d'abord. */
    public Page<Lot> duDonneur(Acteur acteur, Pageable pageable) {
        return lots.findByDonneurIdOrderByDateCreationDesc(acteur.id(), Paginations.sansTri(pageable));
    }
}
