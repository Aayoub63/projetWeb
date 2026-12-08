#!/bin/sh
#
# git-integrer.sh — intègre sa branche dans main, l'un après l'autre.
#
# Usage :
#   ./publication/git-integrer.sh
#
# Étapes : rejeu de la branche sur le dernier main, tests, avance rapide de
# main jusqu'à la branche (historique linéaire, sans commit de fusion), push
# de main. Si l'autre membre a intégré pendant ce temps, Git refuse le push :
# relance simplement le script, qui rejouera ta branche sur son travail.
#
# Une seule personne intègre à la fois : prévenez-vous avant de lancer ce script.

set -eu
. "$(dirname -- "$0")/git-commun.sh"

exiger_identite
exiger_branche_de_travail
exiger_arbre_propre
activer_hooks
BRANCHE="$(branche_courante)"

rejouer_sur_main
lancer_tests

etape "Mise à jour de la branche $BRANCHE sur $DEPOT_DISTANT"
git push --force-with-lease -u "$DEPOT_DISTANT" "$BRANCHE"

etape "Avance rapide de $BRANCHE_PRINCIPALE jusqu'à $BRANCHE"
git switch "$BRANCHE_PRINCIPALE"
git merge --ff-only "$DEPOT_DISTANT/$BRANCHE_PRINCIPALE"
git merge --ff-only "$BRANCHE"

etape "Push de $BRANCHE_PRINCIPALE"
if ! git push "$DEPOT_DISTANT" "$BRANCHE_PRINCIPALE"; then
  git switch "$BRANCHE"
  erreur "main a avancé entre-temps (l'autre membre vient d'intégrer). Relance ./publication/git-integrer.sh."
fi

git switch "$BRANCHE"
echo ""
echo "$BRANCHE est intégrée dans $BRANCHE_PRINCIPALE. Pour la suite : ./publication/git-branche.sh prenom/nouveau-sujet"
