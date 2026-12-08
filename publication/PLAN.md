# Plan de publication sur le GitLab de l'ISIMA (rendu le dimanche 20 décembre, 20 h)

Dépôt de rendu : https://gitlab.isima.fr/ayallili/technoweb.git

Deux dépôts, deux rôles :

- **le dépôt de travail (GitHub)** contient tout le projet **et** ce dossier `publication/` ;
- **le dépôt de rendu (ISIMA)** ne reçoit que le projet, partie par partie. Le dossier
  `publication/` n'y va jamais (le script refuse de le commiter).

Chaque partie est publiée par **son auteur**, sur **sa branche**, puis intégrée dans `main`.
Avant de publier, le script vérifie que la partie précédente (celle de l'autre) est sur `main`,
conforme à la référence, qu'elle compile et que les tests passent. Les commits portent la date
réelle du push et l'identité universitaire de celui qui publie.

## Mise en place (une fois chacun)

```bash
cd ~/IdeaProjects/ProjetWeb && git pull          # la référence doit être la même chez nous deux
./publication/publier-partie.sh initialiser https://gitlab.isima.fr/ayallili/technoweb.git
git -C ~/IdeaProjects/donetvous-gitlab config user.name  "Prénom Nom"
git -C ~/IdeaProjects/donetvous-gitlab config user.email prenom.nom@etu.uca.fr
```

Commandes :

```bash
./publication/publier-partie.sh etat       # où on en est, qui publie la suite
./publication/publier-partie.sh verifier   # vérifier le travail de l'autre (contenu, compilation, tests)
./publication/publier-partie.sh <numéro>   # publier SA partie
```

## Calendrier

| Date | Qui | Partie | Branche | Contenu |
|---|---|---|---|---|
| mar. 8 déc. | Ayoub | 1 | `ayoub/socle` | Build Maven, configuration, code commun, schéma de la base |
| mer. 9 déc. | Saad | 2 | `saad/securite-connexions` | Spring Security, limitation des tentatives de connexion |
| jeu. 10 déc. | Ayoub | 3 | `ayoub/comptes` | Inscription, connexion, profils, suspension |
| ven. 11 déc. | Ayoub | 4 | `ayoub/annonces` | Annonces, recherche, API HAL, ETag, premiers tests, `tester.sh` |
| sam. 12 déc. | Saad | 5 | `saad/interface` | Gabarits, feuille de style, pages compte et annonces, `lancer.sh` |
| dim. 13 déc. | — | — | — | Relecture croisée (`verifier`), préparation des explications |
| lun. 14 déc. | Ayoub | 6 | `ayoub/lots` | Lots, dissolution, verrou optimiste |
| mar. 15 déc. | Saad | 7 | `saad/pages-lots` | Pages des lots |
| mer. 16 déc. | Ayoub | 8 | `ayoub/favoris-recherches` | Favoris, recherches sauvegardées, notifications |
| mer. 16 déc. (soir) | Saad | 9 | `saad/pages-favoris-recherches` | Pages favoris, recherches, notifications |
| jeu. 17 déc. | Ayoub | 10 | `ayoub/messagerie-reservation` | Messagerie, réservations |
| ven. 18 déc. | Saad | 11 | `saad/accueil-messagerie` | Accueil, pages messagerie et réservations, tests des pages |
| ven. 18 déc. (soir) | Ayoub | 12 | `ayoub/administration` | Modération, journal, démonstration, tests d'architecture |
| sam. 19 déc. | Saad | 13 | `saad/documentation` | Pages d'administration, README, rapport Markdown, `compose.yaml` |
| sam. 19 déc. | Saad | 14 | `saad/rapport-latex` | Rapport LaTeX (PDF), avec la déclaration des outils utilisés |
| sam. 19 déc. | Ayoub | 15 | `ayoub/finalisation` | Relecture finale, `./tester.sh postgres` |
| dim. 20 déc., avant 18 h | Ayoub | — | — | Archive ZIP (avec `.git`) déposée sur l'ENT : 2 h de marge |

Les parties 14 et 15 sont du travail nouveau : on l'écrit d'abord dans le dépôt de travail, on
ajoute une partie dans `generer-parties.py`, on régénère `parties.txt`, on pousse sur GitHub,
puis l'auteur la publie avec `publier-partie.sh` comme les autres.

**Total : 15 pushes intégrés dans main, 8 pour Ayoub et 7 pour Saad.**

## Règles

- On ne publie jamais deux parties de suite sans que l'autre ait vérifié (`verifier`) la précédente.
- Si le script refuse (partie précédente absente, contenu différent, tests en échec), on ne force
  pas : on prévient l'autre et on corrige d'abord.
- Une seule personne pousse à la fois. Si le script dit « main a bougé », on relance la commande.
- Aucun message de commit ne mentionne d'outil d'assistance ; les outils sont déclarés dans le rapport.
- Archive finale : `git clone` du dépôt de l'ISIMA, puis ZIP du dossier entier (le sujet demande le `.git`).
