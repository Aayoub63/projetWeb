#!/bin/sh
#
# publier-partie.sh — publie UNE partie du projet sur le dépôt GitLab de l'ISIMA, après avoir
# vérifié le travail déjà intégré dans main (celui de l'autre membre compris).
#
# La référence est ce dépôt de travail (GitHub), à jour et sans modification en cours. Le dossier
# publication/ (ce script, les scripts git-*.sh, le hook) n'est JAMAIS publié sur l'ISIMA.
#
# Usage :
#   ./publier-partie.sh initialiser <url>   une fois par membre : clone du dépôt GitLab
#   ./publier-partie.sh etat                parties déjà sur main, prochaine partie et son auteur
#   ./publier-partie.sh verifier            vérifie main : contenu conforme, compilation, tests
#   ./publier-partie.sh <numéro>            vérifie main, puis publie la partie <numéro>
#
# Publier la partie N :
#   1. récupère main sur GitLab et exige que les parties 1 à N-1 y soient déjà, dans l'ordre ;
#   2. vérifie main : mêmes fichiers et même contenu que la référence, compilation, tests ;
#   3. crée la branche de la partie (ex. ayoub/lots), y copie ses fichiers, compile, lance les
#      tests, puis commite avec TON identité Git (date réelle) et le message messages/NN.txt ;
#   4. pousse la branche, avance main jusqu'à elle (sans commit de fusion) et pousse main.
#
# Seul l'auteur prévu d'une partie peut la publier (vérifié sur « git config user.name »), avec
# son email universitaire (@…uca.fr). Le script refuse tout message qui mentionne un outil
# d'assistance : l'aide reçue est citée dans le rapport, pas dans l'historique.
#
# Variables :
#   DEPOT=<dossier>   clone local du dépôt GitLab (défaut ~/IdeaProjects/donetvous-gitlab)
#   TESTS=0           ne lance pas les tests (compilation seulement) : déconseillé
#   FORCER=1          publie même si ton nom ou ton email ne correspondent pas à ce qui est prévu

set -eu

ICI="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
PARTIES="$ICI/parties.txt"
SOURCE="$(CDPATH= cd -- "$ICI/.." && pwd)"
HOOKS="$ICI/hooks"
DEPOT="${DEPOT:-$HOME/IdeaProjects/donetvous-gitlab}"
TESTS="${TESTS:-1}"

erreur() { echo "Erreur : $*" >&2; exit 1; }
etape() { printf '\n==> %s\n' "$*"; }

[ -f "$PARTIES" ] || erreur "parties.txt introuvable dans $ICI."
[ -f "$SOURCE/pom.xml" ] || erreur "$SOURCE n'est pas la racine du projet."

if [ -z "${JAVA_HOME:-}" ]; then
  for candidat in /opt/homebrew/opt/openjdk@25 /opt/homebrew/opt/openjdk@21 /opt/homebrew/opt/openjdk /usr/lib/jvm/default-java; do
    if [ -x "$candidat/bin/java" ]; then JAVA_HOME="$candidat"; export JAVA_HOME; break; fi
  done
fi

NOMBRE="$(grep -c '^@ ' "$PARTIES")"
i=1
while [ "$i" -le "$NOMBRE" ]; do
  [ -f "$ICI/messages/$(printf '%02d' "$i").txt" ] || erreur "message de la partie $i absent (messages/$(printf '%02d' "$i").txt)."
  i=$((i + 1))
done

# Ligne d'en-tête de la partie n : « @ auteur | branche ». Message : messages/NN.txt.
entete() { grep '^@ ' "$PARTIES" | sed -n "${1}p"; }
champ() { entete "$1" | cut -d'|' -f"$2" | sed 's/^@ *//; s/^ *//; s/ *$//'; }
auteur() { champ "$1" 1; }
branche() { champ "$1" 2; }
fichier_message() { echo "$ICI/messages/$(printf '%02d' "$1").txt"; }
message() { head -1 "$(fichier_message "$1")"; }
prenom() { case "$(auteur "$1")" in ayoub) echo Ayoub ;; saad) echo Saad ;; *) auteur "$1" ;; esac; }

# Fichiers des parties 1 à n (n = 0 : aucun).
fichiers_jusqua() {
  awk -v n="$1" '/^@ /{p++; next} /^(#|$)/{next} p>=1 && p<=n' "$PARTIES" | sort
}
fichiers_de() {
  awk -v n="$1" '/^@ /{p++; next} /^(#|$)/{next} p==n' "$PARTIES"
}

# Le dépôt de travail doit être propre : on publie ce qui est commité, rien d'autre.
verifier_reference() {
  if [ -n "$(git -C "$SOURCE" status --porcelain)" ]; then
    [ "${FORCER:-0}" = "1" ] || erreur "le dépôt de travail ($SOURCE) a des modifications non commitées.
Fais d'abord « git pull » (ou commite) pour que la référence soit la même chez vous deux."
  fi
  echo "    référence : $(git -C "$SOURCE" log -1 --format='%h %s')"
}

# Nombre de parties déjà intégrées, dans l'ordre, sur origin/main.
parties_publiees() {
  if ! git rev-parse -q --verify origin/main >/dev/null; then echo 0; return; fi
  sujets="$(git log --reverse --format=%s origin/main)"
  k=0
  while [ "$k" -lt "$NOMBRE" ]; do
    suivant=$((k + 1))
    echo "$sujets" | grep -qxF "$(message "$suivant")" || break
    k=$suivant
  done
  echo "$k"
}

aller_dans_depot() {
  [ -d "$DEPOT/.git" ] || erreur "dépôt local absent. Lance d'abord : ./publier-partie.sh initialiser <url>"
  cd "$DEPOT"
  git fetch -q origin
}

verifier_main() {
  k="$1"
  etape "Vérification de main ($k partie(s) intégrée(s))"
  if [ "$k" -eq 0 ]; then echo "    main est vide : rien à vérifier."; return 0; fi
  git switch -q main 2>/dev/null || git switch -q -c main origin/main
  git merge -q --ff-only origin/main
  [ -z "$(git status --porcelain)" ] || erreur "le dépôt local a des modifications non commitées."

  attendus="$(fichiers_jusqua "$k")"
  presents="$(git ls-files | sort)"
  if [ "$attendus" != "$presents" ]; then
    printf '%s\n' "$attendus" > "$DEPOT/.git/attendus"; printf '%s\n' "$presents" > "$DEPOT/.git/presents"
    echo "Fichiers manquants sur main :" >&2
    comm -23 "$DEPOT/.git/attendus" "$DEPOT/.git/presents" | sed 's/^/  - /' >&2
    echo "Fichiers en trop sur main :" >&2
    comm -13 "$DEPOT/.git/attendus" "$DEPOT/.git/presents" | sed 's/^/  + /' >&2
    erreur "main ne correspond pas aux parties 1 à $k."
  fi
  # On compare ce que Git enregistrerait (fins de ligne normalisées selon .gitattributes),
  # pas les octets du fichier extrait : mvnw.cmd est par exemple extrait en CRLF.
  differents="$(echo "$attendus" | while IFS= read -r f; do
    [ "$(git hash-object --path="$f" "$SOURCE/$f")" = "$(git rev-parse "HEAD:$f")" ] || echo "$f"
  done)"
  [ -z "$differents" ] || erreur "contenu différent de la référence :
$differents"
  echo "    fichiers : conformes aux parties 1 à $k"

  ./mvnw -q -o -B test-compile >/dev/null 2>&1 || ./mvnw -q -B test-compile >/dev/null 2>&1 \
    || erreur "main ne compile pas."
  echo "    compilation : ok"
  if [ "$TESTS" = "1" ]; then
    ./mvnw -q -o -B test >/dev/null 2>&1 || ./mvnw -q -B test >/dev/null 2>&1 || erreur "les tests échouent sur main."
    echo "    tests : ok"
  fi
}

case "${1:-}" in
  initialiser)
    URL="${2:-}"
    [ -n "$URL" ] || erreur "donne l'URL du dépôt GitLab."
    [ ! -e "$DEPOT" ] || erreur "$DEPOT existe déjà."
    git clone -q "$URL" "$DEPOT"
    echo "Dépôt cloné dans $DEPOT."
    echo "Règle ton identité : git -C $DEPOT config user.name \"Prénom Nom\""
    echo "                     git -C $DEPOT config user.email prenom.nom@etu.uca.fr"
    ;;

  etat)
    aller_dans_depot
    k="$(parties_publiees)"
    echo "Parties intégrées dans main : $k / $NOMBRE"
    i=1
    while [ "$i" -le "$NOMBRE" ]; do
      if [ "$i" -le "$k" ]; then marque="fait  "; elif [ "$i" -eq $((k + 1)) ]; then marque="SUIVANT"; else marque="      "; fi
      printf '  %s %2d  %-6s %-32s %s\n' "$marque" "$i" "$(auteur "$i")" "$(branche "$i")" "$(message "$i")"
      i=$((i + 1))
    done
    ;;

  verifier)
    aller_dans_depot
    verifier_reference
    verifier_main "$(parties_publiees)"
    ;;

  ''|*[!0-9]*)
    erreur "argument attendu : initialiser <url> | etat | verifier | <numéro de partie>"
    ;;

  *)
    N="$1"
    [ "$N" -ge 1 ] && [ "$N" -le "$NOMBRE" ] || erreur "il y a $NOMBRE parties."
    aller_dans_depot
    k="$(parties_publiees)"
    [ "$N" -gt "$k" ] || erreur "la partie $N est déjà sur main."
    [ "$N" -eq $((k + 1)) ] || erreur "la partie $((k + 1)) ($(auteur $((k + 1))) : $(message $((k + 1)))) doit d'abord être intégrée."

    AUTEUR="$(auteur "$N")"
    MOI="$(git config user.name | tr '[:upper:]' '[:lower:]')"
    case "$MOI" in
      *"$AUTEUR"*) ;;
      *) [ "${FORCER:-0}" = "1" ] || erreur "la partie $N revient à $AUTEUR, et tu es « $(git config user.name) »." ;;
    esac
    case "$(git config user.email)" in
      *uca.fr) ;;
      *) [ "${FORCER:-0}" = "1" ] || erreur "email « $(git config user.email) » : utilise ton email universitaire (git config user.email prenom.nom@etu.uca.fr)." ;;
    esac

    etape "Référence"
    verifier_reference

    verifier_main "$k"

    BRANCHE="$(branche "$N")"
    etape "Partie $N : $(message "$N")"
    if [ "$k" -eq 0 ]; then git switch -q --orphan "$BRANCHE"; else git switch -q -c "$BRANCHE" main; fi
    fichiers_de "$N" > "$DEPOT/.git/fichiers-partie"
    rsync -a --files-from="$DEPOT/.git/fichiers-partie" "$SOURCE/" ./
    git add -A
    ! git diff --cached --name-only | grep -q '^publication/' || erreur "des outils de publication allaient être commités."
    ! grep -qiE 'claude|anthropic|co-authored-by|generated with' "$(fichier_message "$N")" \
      || erreur "le message messages/$(printf '%02d' "$N").txt mentionne un outil d'assistance."

    # On ne commite rien si la partie ne compile pas ou si un test échoue.
    ./mvnw -q -o -B test-compile >/dev/null 2>&1 || ./mvnw -q -B test-compile >/dev/null 2>&1 \
      || erreur "la partie $N ne compile pas : rien n'est commité. Préviens l'autre, ne corrige pas toi-même."
    echo "    compilation : ok"
    if [ "$TESTS" = "1" ]; then
      ./mvnw -q -o -B test >/dev/null 2>&1 || ./mvnw -q -B test >/dev/null 2>&1 \
        || erreur "des tests échouent avec la partie $N : rien n'est commité. Préviens l'autre, ne corrige pas toi-même."
      echo "    tests : ok"
    fi

    git config core.hooksPath "$HOOKS"
    git commit -q -F "$(fichier_message "$N")"
    echo "    commit : $(git log -1 --format='%h %an <%ae> %ad' --date=format:'%d/%m %H:%M')"

    etape "Push"
    git push -q -u origin "$BRANCHE"
    if [ "$k" -eq 0 ]; then git branch -q main "$BRANCHE"; git switch -q main; else git switch -q main; git merge -q --ff-only "$BRANCHE"; fi
    git push -q -u origin main || erreur "main a bougé entre-temps : relance la commande (jamais de --force)."
    echo "    $BRANCHE poussée et intégrée dans main."
    echo "Partie $N poussée : $(git log -1 --format='%h %s')."
    if [ "$N" -lt "$NOMBRE" ]; then
      echo "Au tour de $(prenom $((N + 1))) (partie $((N + 1)) : $(message $((N + 1))))."
    else
      echo "C'était la dernière partie."
    fi
    ;;
esac
