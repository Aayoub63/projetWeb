#!/bin/sh
#
# git-etat.sh — où en est-on ? Branche courante, retard ou avance sur main,
# branches du binôme et derniers commits de main.
#
# Usage :
#   ./publication/git-etat.sh

set -eu
. "$(dirname -- "$0")/git-commun.sh"

git fetch "$DEPOT_DISTANT" --prune --quiet

BRANCHE="$(branche_courante)"
echo "Identité     : $(git config user.name || echo '?') <$(git config user.email || echo '?')>"
echo "Branche      : $BRANCHE"
echo "Hook partagé : $( [ "$(git config core.hooksPath || true)" = "publication/hooks" ] && echo actif || echo 'inactif (lancé par les autres scripts)')"

if [ "$BRANCHE" != "$BRANCHE_PRINCIPALE" ]; then
  RETARD="$(git rev-list --count "HEAD..$DEPOT_DISTANT/$BRANCHE_PRINCIPALE")"
  AVANCE="$(git rev-list --count "$DEPOT_DISTANT/$BRANCHE_PRINCIPALE..HEAD")"
  echo "Par rapport à main : $AVANCE commit(s) à intégrer, $RETARD commit(s) de main à récupérer"
fi

printf '\nModifications non commitées :\n'
git status --short | sed 's/^/  /'
[ -n "$(git status --porcelain)" ] || echo "  aucune"

printf '\nBranches du binôme sur %s :\n' "$DEPOT_DISTANT"
git for-each-ref --sort=-committerdate \
  --format='%(refname)|  %(refname:short)  (%(committerdate:relative), %(authorname))' "refs/remotes/$DEPOT_DISTANT" \
  | grep -v "^refs/remotes/$DEPOT_DISTANT/HEAD|" | cut -d'|' -f2- || true

printf '\nDerniers commits de main :\n'
git log --oneline -5 "$DEPOT_DISTANT/$BRANCHE_PRINCIPALE" | sed 's/^/  /'
