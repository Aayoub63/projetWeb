#!/bin/sh
#
# git-envoyer.sh — commite son travail et pousse SA branche (jamais main).
#
# Usage :
#   ./publication/git-envoyer.sh "Message du commit"
#   ./publication/git-envoyer.sh                       pousse sans nouveau commit
#
# Étapes : commit de toutes les modifications, rejeu sur le dernier main,
# tests, puis push de la branche. L'autre membre voit ainsi ton travail sans
# qu'il touche à main.
#
# Variable : SAUTER_TESTS=1 pour pousser une étape intermédiaire sans tests.

set -eu
. "$(dirname -- "$0")/git-commun.sh"

MESSAGE="${1:-}"

exiger_identite
exiger_branche_de_travail
activer_hooks
BRANCHE="$(branche_courante)"

if [ -n "$(git status --porcelain)" ]; then
  [ -n "$MESSAGE" ] || erreur "il y a des modifications : donne un message de commit."
  etape "Commit sur $BRANCHE"
  git add -A
  git status --short
  git commit -m "$MESSAGE"
elif [ -n "$MESSAGE" ]; then
  echo "Aucune modification à commiter : le message est ignoré."
fi

rejouer_sur_main
lancer_tests

etape "Push de $BRANCHE"
# --force-with-lease : nécessaire après un rejeu, mais refuse d'écraser un push
# que tu n'aurais pas encore récupéré.
git push --force-with-lease -u "$DEPOT_DISTANT" "$BRANCHE"

echo ""
echo "Branche $BRANCHE poussée. Pour l'intégrer dans main : ./publication/git-integrer.sh"
