# Publier sa partie sur le GitLab de l'ISIMA (consignes et prompt pour l'assistant)

Dépôt de rendu : https://gitlab.isima.fr/ayallili/technoweb.git. Le calendrier est dans
`PLAN.md`. Le projet y entre en **13 parties**, **une à la fois**, chacune par son auteur :

| Ayoub | 1, 3, 4, 6, 8, 10, 12 |
|---|---|
| **Saad** | **2, 5, 7, 9, 11, 13** |

Le script `publication/publier-partie.sh` fait tout : il vérifie la partie précédente,
copie les fichiers de la partie, compile, lance les tests, commite avec le message prévu
(`messages/NN.txt`) et pousse la branche puis `main`. Il finit par « Au tour de … ».
Le dossier `publication/` reste dans ce dépôt de travail ; il n'est jamais publié à l'ISIMA.

## Une seule fois, avant la première partie

```sh
cd ~/IdeaProjects/ProjetWeb          # le clone du dépôt de travail (GitHub)
git pull
./publication/publier-partie.sh initialiser https://gitlab.isima.fr/ayallili/technoweb.git
git -C ~/IdeaProjects/donetvous-gitlab config user.name  "Saad Belmouden"
git -C ~/IdeaProjects/donetvous-gitlab config user.email "prenom.nom@etu.uca.fr"
```

L'email est l'email universitaire (il doit finir par `uca.fr`), le nom doit contenir « Saad ».

## À chacune de tes parties

```sh
cd ~/IdeaProjects/ProjetWeb
git pull
./publication/publier-partie.sh etat         # la partie marquée SUIVANT doit être à toi
./publication/publier-partie.sh N            # N = numéro de ta partie
```

Le script :

- refuse si la partie précédente n'est pas encore poussée : attends l'autre ;
- refuse si ton dépôt de travail n'est pas à jour ou a des modifications : fais `git pull` ;
- vérifie le travail de l'autre déjà sur `main` (fichiers, compilation, tests) ;
- ne commite rien si un test échoue. Préviens Ayoub, ne corrige pas toi-même ;
- finit par « Partie N poussée » et « Au tour de … ».

Il ne fait jamais de `--force`.

## Si tu utilises Claude (ou un autre assistant)

Donne-lui ce prompt, en remplaçant N :

> Dans le dossier ~/IdeaProjects/ProjetWeb, lance seulement ces commandes, dans l'ordre, et
> montre-moi toute leur sortie : `git pull`, puis `./publication/publier-partie.sh etat`,
> puis `./publication/publier-partie.sh N`. Tu n'as le droit à aucune autre commande Git :
> pas de git commit, pas de git commit --amend, pas de git push, pas de rebase, pas de
> --force, pas de FORCER=1 ni de TESTS=0, aucun fichier modifié ou créé. N'ajoute aucune
> ligne Co-Authored-By ni aucune mention d'un assistant. Si une commande échoue, ou si la
> partie marquée SUIVANT n'est pas la partie N, arrête-toi et montre-moi le message.

C'est le script qui écrit le commit : un assistant qui ne commite pas lui-même n'apparaît
pas dans l'historique. Vérification après ta partie (doit afficher 0) :

```sh
git -C ~/IdeaProjects/donetvous-gitlab log origin/main --format=%B | grep -ciE 'claude|anthropic'
```

## Commits dans le dépôt de travail

Pour du travail nouveau (le rapport LaTeX par exemple), même style que dans le TP Kafka :
une ligne `type(portée): sujet` à l'infinitif, une ligne vide, puis un court paragraphe qui
dit ce qui change et pourquoi. Pas de ligne `Co-authored-by`.

```text
docs(rapport): ajouter le rapport LaTeX

Reprend l'architecture, le modèle de données et les choix du rapport
Markdown, et déclare les outils utilisés pendant le projet.
```
