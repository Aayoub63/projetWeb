#!/bin/sh
#
# git-commun.sh — fonctions partagées par les scripts git-*.sh (chargé avec « . »).
#
# Règles du binôme :
#   - personne ne travaille directement sur main ;
#   - chacun a ses branches, nommées prenom/sujet (ex. ayoub/loi-demeter) ;
#   - on intègre dans main l'un après l'autre, toujours après avoir rejoué
#     sa branche sur le dernier main et relancé les tests ;
#   - messages de commit normalisés par le hook partagé publication/hooks/commit-msg.

BRANCHE_PRINCIPALE="main"
DEPOT_DISTANT="origin"

# Se placer à la racine du dépôt, quel que soit le répertoire d'appel.
cd "$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"

erreur() {
  echo "Erreur : $*" >&2
  exit 1
}

etape() {
  printf '\n==> %s\n' "$*"
}

# Active le hook partagé (une commande, sans effet si c'est déjà fait).
activer_hooks() {
  if [ "$(git config core.hooksPath || true)" != "publication/hooks" ]; then
    git config core.hooksPath publication/hooks
    echo "Hook partagé activé (publication/hooks/commit-msg)."
  fi
  chmod +x publication/hooks/commit-msg 2>/dev/null || true
}

branche_courante() {
  git rev-parse --abbrev-ref HEAD
}

exiger_branche_de_travail() {
  courante="$(branche_courante)"
  if [ "$courante" = "$BRANCHE_PRINCIPALE" ] || [ "$courante" = "HEAD" ]; then
    erreur "tu es sur $courante. Crée d'abord ta branche : ./publication/git-branche.sh prenom/sujet"
  fi
}

exiger_arbre_propre() {
  if [ -n "$(git status --porcelain)" ]; then
    erreur "il reste des modifications non commitées. Lance d'abord ./publication/git-envoyer.sh \"message\"."
  fi
}

exiger_identite() {
  git config user.name >/dev/null || erreur "git config user.name n'est pas défini."
  git config user.email >/dev/null || erreur "git config user.email n'est pas défini."
}

# Rejoue la branche courante sur le dernier main distant.
rejouer_sur_main() {
  etape "Récupération de $DEPOT_DISTANT/$BRANCHE_PRINCIPALE"
  git fetch "$DEPOT_DISTANT" --prune
  etape "Rejeu de $(branche_courante) sur $DEPOT_DISTANT/$BRANCHE_PRINCIPALE"
  if ! git rebase "$DEPOT_DISTANT/$BRANCHE_PRINCIPALE"; then
    echo "" >&2
    echo "Conflit pendant le rejeu. Pour le résoudre :" >&2
    echo "  1. corrige les fichiers marqués (git status) ;" >&2
    echo "  2. git add <fichiers> puis git rebase --continue ;" >&2
    echo "  3. relance le script. Pour tout annuler : git rebase --abort" >&2
    exit 1
  fi
}

lancer_tests() {
  if [ "${SAUTER_TESTS:-0}" = "1" ]; then
    echo "Tests sautés (SAUTER_TESTS=1) : à éviter avant d'intégrer dans main."
    return 0
  fi
  etape "Tests (./tester.sh)"
  ./tester.sh || erreur "les tests échouent : rien n'est poussé."
}
