# Don & Vous — plateforme de dons d'objets

TP Web serveur (M2) — Spring Boot. Application autonome : serveur web et base embarqués,
PostgreSQL possible en production. Une interface HTML rendue côté serveur (Thymeleaf) et une
API hypermédia (HAL) sont servies **sur les mêmes URL**, par négociation de contenu.

Membres du binôme : *à compléter*.

## Prérequis

- **JDK 21 ou plus récent** (testé avec le JDK 25). Les scripts le trouvent seuls, sinon définir `JAVA_HOME`.
- **Accès Internet au premier lancement** : le wrapper Maven télécharge Maven et les dépendances.
- **Docker** seulement pour les tests sur PostgreSQL (facultatifs).

## Lancer l'application

```bash
./lancer.sh            # profil dev : H2 en mémoire + données de démonstration
```

Puis ouvrir <http://localhost:8080>. Comptes de démonstration (fictifs, profil dev uniquement) :

| Compte | Email | Mot de passe |
|---|---|---|
| Membre | `alice@exemple.test` (aussi `bruno@…`, `chloe@…`) | `demo-donetvous` |
| Administrateur | `admin@donetvous.test` | `admin-demo-2026` |

Production (PostgreSQL) :

```bash
DB_URL=jdbc:postgresql://localhost:5432/donetvous DB_USER=... DB_PASSWORD=... \
ADMIN_EMAIL=... ADMIN_MOT_DE_PASSE=... ./lancer.sh prod
```

## Lancer les tests

```bash
./tester.sh            # 120 tests sur H2, sans Docker
./tester.sh postgres   # + 23 tests sur un vrai PostgreSQL 17 (Testcontainers)
```

## Utiliser l'API (client en ligne de commande)

L'authentification est la même pour tous les clients (session) ; toute requête qui modifie des
données doit porter le jeton CSRF, à relire après la connexion.

```bash
B=http://localhost:8080; C=cookies.txt
jeton() { curl -s -c $C -b $C $B/csrf | sed -E 's/.*"token":"([^"]+)".*/\1/'; }

curl -s $B/                                   # racine hypermédia : liens vers le reste
curl -s -c $C -b $C -H "X-CSRF-TOKEN: $(jeton)" \
     -d 'email=alice@exemple.test&motDePasse=demo-donetvous' $B/connexion   # 204
curl -s -b $C "$B/annonces?departement=63&motCle=velo"                     # HAL paginé
curl -s -b $C -D - -o /dev/null $B/annonces/1 | grep -i etag               # ETag
curl -s -b $C -X PUT -H "X-CSRF-TOKEN: $(jeton)" -H 'If-Match: "0…"' \
     -H 'Content-Type: application/json' -d @annonce.json $B/annonces/1     # 200, 412 ou 428
```

## Organisation du code

Monolithe modulaire, un paquet par fonctionnalité, chacun découpé en `domaine` /
`application` / `web` :

| Module | Rôle |
|---|---|
| `commun` | sécurité, erreurs (problem+json), ETag et cache HTTP, configuration web |
| `compte` | inscription, connexion, profils, suspension (sessions fermées) |
| `annonce` | annonces, recherche (Specification), événement `AnnoncePubliee` |
| `lot` | lots, dissolution avec instantané, statut recopié sur les annonces |
| `favori` | favoris (opérations idempotentes) |
| `recherche` | recherches sauvegardées et notifications (écouteur synchrone) |
| `messagerie` | conversations sur une annonce ou un lot |
| `reservation` | réservation pour un bénéficiaire qui a pris contact |
| `administration` | modération (masquage, suspension) et journal |

Les règles d'architecture (pas de cycle entre modules, pas de repository dans les contrôleurs,
journal en ajout seul…) sont vérifiées par `ArchitectureTest`.

Le rapport (architecture, modèle de données, démarche, ressources, URL et méthodes) est dans
`docs/rapport.pdf`.
