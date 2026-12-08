#!/bin/sh
#
# git-branche.sh — crée sa branche de travail à partir du dernier main.
#
# Usage :
#   ./publication/git-branche.sh prenom/sujet        ex. ./publication/git-branche.sh saad/interface-lots
#
# Les modifications non commitées en cours suivent dans la nouvelle branche.

set -eu
. "$(dirname -- "$0")/git-commun.sh"

NOM="${1:-}"
case "$NOM" in
  */*) ;;
  *) erreur "nom attendu sous la forme prenom/sujet (ex. ayoub/loi-demeter)." ;;
esac

exiger_identite
activer_hooks

etape "Récupération de $DEPOT_DISTANT/$BRANCHE_PRINCIPALE"
git fetch "$DEPOT_DISTANT" --prune

if git show-ref --verify --quiet "refs/heads/$NOM"; then
  etape "La branche $NOM existe déjà : on s'y place"
  git switch "$NOM"
else
  etape "Création de $NOM depuis $DEPOT_DISTANT/$BRANCHE_PRINCIPALE"
  git switch -c "$NOM" "$DEPOT_DISTANT/$BRANCHE_PRINCIPALE"
fi

echo ""
echo "Tu es sur $NOM. Quand tu as fini une étape : ./publication/git-envoyer.sh \"message\""
