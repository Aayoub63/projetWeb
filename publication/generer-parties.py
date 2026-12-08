"""Génère parties.txt : le découpage du projet en parties, chacune attribuée à un membre du binôme.

Usage : python3 publication/generer-parties.py . > publication/parties.txt   (depuis la racine du dépôt)

Chaque fichier du projet (suivi par Git ou nouveau, hors fichiers ignorés) est attribué à la
PREMIÈRE règle qui le reconnaît ; le script échoue si un fichier n'est reconnu par aucune règle.
L'ordre d'affichage des parties est celui de la publication (ordre des dépendances).
"""
import fnmatch
import subprocess
import sys

J = "src/main/java/fr/donetvous/"
T = "src/test/java/fr/donetvous/"
R = "src/main/resources/"

# numéro : (auteur, branche). Le message du commit de la partie N est dans messages/NN.txt.
PARTIES = {
    1: ("ayoub", "ayoub/socle"),
    2: ("saad", "saad/securite-connexions"),
    3: ("ayoub", "ayoub/comptes"),
    4: ("ayoub", "ayoub/annonces"),
    5: ("saad", "saad/interface"),
    6: ("ayoub", "ayoub/lots"),
    7: ("saad", "saad/pages-lots"),
    8: ("ayoub", "ayoub/favoris-recherches"),
    9: ("saad", "saad/pages-favoris-recherches"),
    10: ("ayoub", "ayoub/messagerie-reservation"),
    11: ("saad", "saad/accueil-messagerie"),
    12: ("ayoub", "ayoub/administration"),
    13: ("saad", "saad/documentation"),
}

# Règles (motif, partie), de la plus précise à la plus générale.
REGLES = [
    # --- Sécurité des connexions (Saad)
    (J + "commun/securite/SecuriteConfig.java", 2),
    (J + "commun/securite/ReponsesSecurite.java", 2),
    (J + "commun/securite/FiltreLimiteConnexions.java", 2),
    (J + "commun/securite/LimiteurConnexions.java", 2),
    (J + "commun/securite/TentativeConnexion*.java", 2),
    (R + "db/migration/common/V4__*", 2),
    # --- Interface (Saad)
    (J + "compte/web/ComptePageController.java", 5),
    (J + "compte/web/BandeauCompte.java", 5),
    (J + "annonce/web/AnnoncePageController.java", 5),
    (R + "templates/fragments/*", 5),
    (R + "templates/error.html", 5),
    (R + "templates/erreur.html", 5),
    (R + "templates/compte/*", 5),
    (R + "templates/annonces/*", 5),
    (R + "static/*", 5),
    ("lancer.sh", 5),
    (T + "annonce/web/HttpAnnoncesTest.java", 5),
    (T + "annonce/web/FormulairesHtmlTest.java", 5),
    (J + "lot/web/LotPageController.java", 7),
    (J + "lot/web/LotFormulaire.java", 7),
    (R + "templates/lots/*", 7),
    (J + "favori/web/FavoriPageController.java", 9),
    (J + "recherche/web/RecherchePageController.java", 9),
    (J + "recherche/web/BandeauNotifications.java", 9),
    (R + "templates/favoris/*", 9),
    (R + "templates/recherches/*", 9),
    (J + "messagerie/web/MessageriePageController.java", 11),
    (J + "reservation/web/ReservationPageController.java", 11),
    (J + "accueil/*", 11),
    (R + "templates/messagerie/*", 11),
    (R + "templates/reservations/*", 11),
    (R + "templates/accueil.html", 11),
    (T + "accueil/*", 11),
    (T + "LimitesDeSaisieTest.java", 11),
    (T + "commun/securite/LimiteConnexionsTest.java", 11),
    (J + "administration/web/AdministrationPageController.java", 13),
    (R + "templates/admin/*", 13),
    (T + "annonce/web/PagesHtmlTest.java", 13),
    ("README.md", 13),
    ("docs/*", 13),
    ("compose.yaml", 13),
    # --- Métier et API (Ayoub), par module
    (J + "compte/*", 3),
    (R + "db/migration/common/V5__*", 3),
    (J + "annonce/*", 4),
    (T + "support/*", 4),
    ("tester.sh", 4),
    ("scripts/java.sh", 4),
    (T + "annonce/*", 4),
    (T + "persistance/*", 4),
    (T + "compte/*", 4),
    (J + "lot/*", 6),
    (T + "lot/*", 6),
    (J + "favori/*", 8),
    (J + "recherche/*", 8),
    (T + "favori/*", 8),
    (T + "recherche/*", 8),
    (J + "messagerie/*", 10),
    (J + "reservation/*", 10),
    (T + "reservation/*", 10),
    (J + "administration/*", 12),
    (J + "demo/*", 12),
    (T + "administration/*", 12),
    (T + "commun/securite/SecuriteTest.java", 12),
    (T + "ArchitectureTest.java", 12),
    # --- Socle (Ayoub)
    (J + "commun/*", 1),
    (J + "DonEtVousApplication.java", 1),
    (R + "db/migration/*", 1),
    (R + "application*.properties", 1),
    ("src/test/resources/*", 1),
    ("pom.xml", 1),
    ("mvnw", 1),
    ("mvnw.cmd", 1),
    (".mvn/*", 1),
    (".gitignore", 1),
    (".gitattributes", 1),
]

# Fichiers jamais publiés sur le GitLab de l'ISIMA : les outils de publication eux-mêmes (ils
# restent dans le dépôt de travail) et l'ancien PDF, qui sera remplacé par le rapport LaTeX.
EXCLUS = ["publication/*", "docs/rapport.pdf"]


def fichiers_du_projet(dossier):
    sortie = subprocess.run(["git", "-C", dossier, "ls-files", "--cached", "--others", "--exclude-standard"],
                            check=True, capture_output=True, text=True).stdout
    return sorted(f for f in sortie.splitlines() if f and not f.startswith("target/"))


def main():
    dossier = sys.argv[1]
    attribution = {n: [] for n in PARTIES}
    orphelins = []
    for fichier in fichiers_du_projet(dossier):
        if any(fnmatch.fnmatch(fichier, motif) for motif in EXCLUS):
            continue
        partie = next((n for motif, n in REGLES if fnmatch.fnmatch(fichier, motif)), None)
        if partie is None:
            orphelins.append(fichier)
        else:
            attribution[partie].append(fichier)
    if orphelins:
        sys.exit("Fichiers sans partie :\n  " + "\n  ".join(orphelins))

    print("# Découpage du projet en parties, dans l'ordre de publication.")
    print("# Ligne « @ auteur | branche », puis un fichier par ligne.")
    print("# Le message du commit de la partie N est dans messages/NN.txt.")
    print("# Fichiers exclus : " + ", ".join(EXCLUS))
    for numero, (auteur, branche) in PARTIES.items():
        print(f"\n@ {auteur} | {branche}")
        for fichier in attribution[numero]:
            print(fichier)


if __name__ == "__main__":
    main()
