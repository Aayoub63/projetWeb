package fr.donetvous.annonce.web;

import java.util.List;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import fr.donetvous.annonce.domaine.ContenuAnnonce;
import fr.donetvous.annonce.domaine.Etat;
import fr.donetvous.annonce.domaine.ModeRemise;

/** Corps JSON de création ou de remplacement d'une annonce. Seuls ces champs sont modifiables. */
public record AnnonceRequete(
        @NotBlank @Size(max = 100) String titre,
        @NotBlank @Size(max = 4000) String description,
        @NotNull Etat etat,
        @NotBlank @Size(max = 3) String departement,
        @Size(max = 80) String ville,
        @NotNull ModeRemise modeRemise,
        @Size(max = 10) List<@NotNull @Size(max = 30) String> motsCles) {

    /** Contenu de la requête, prêt à être transmis au service. */
    public ContenuAnnonce contenu() {
        return new ContenuAnnonce(titre, description, etat, departement, ville, modeRemise,
                motsCles == null ? Set.of() : Set.copyOf(motsCles));
    }
}
