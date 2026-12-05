#!/usr/bin/env bash
# Riporta le opzioni spuntate (- [x]) nelle issue delle domande al committente
# di conwaylifeservice: nel testo della issue e nei commenti.
# Se una issue non ha opzioni spuntate, riporta il suo ultimo commento.
#
# Uso:  bash opzioni_scelte.sh                   (stampa a video)
#       bash opzioni_scelte.sh > risposte.md     (salva il resoconto)
#       REPO=owner/repo bash opzioni_scelte.sh
# Richiede solo gh (autenticato): il filtro --jq è incluso in gh.
set -euo pipefail

REPO="${REPO:-anatali/isss27reference}"
LABEL="${LABEL:-progetto-conwaylifeservice}"

# riga spuntata di una lista di controllo Markdown: "- [x] testo" o "* [X] testo"
SPUNTATA='test("^\\s*[-*] \\[[xX]\\]")'
PULISCI='sub("^\\s*[-*] \\[[xX]\\]\\s*"; "")'

echo "# Opzioni scelte · $LABEL"
echo
echo "Repository: \`$REPO\` · generato il $(date '+%Y-%m-%d %H:%M')"

# elenco delle issue con l'etichetta (aperte e chiuse), senza le pull request,
# ordinate per numero di domanda (D1, D2, ..., D16)
gh api --paginate \
    "repos/$REPO/issues?labels=$LABEL&state=all&per_page=100" \
    --jq '.[] | select(.pull_request | not)
          | "\(.number)\t\(.state)\t\(.title)"' |
awk -F'\t' '{ d = 9999
              if (match($3, /D[0-9]+/)) d = substr($3, RSTART+1, RLENGTH-1)
              print d "\t" $0 }' |
sort -n -k1,1 |
while IFS=$'\t' read -r _ num stato titolo; do
    echo
    echo "## $titolo"
    echo "_issue #${num} · ${stato}_"
    echo

    # opzioni spuntate nel testo della issue
    nel_testo=$(gh api "repos/$REPO/issues/$num" \
        --jq ".body // \"\" | gsub(\"\\r\"; \"\") | split(\"\\n\")[]
              | select($SPUNTATA) | $PULISCI")

    # opzioni spuntate nei commenti, con l'autore del commento
    nei_commenti=$(gh api --paginate "repos/$REPO/issues/$num/comments" \
        --jq ".[] | .user.login as \$u
              | .body // \"\" | gsub(\"\\r\"; \"\") | split(\"\\n\")[]
              | select($SPUNTATA) | \"\($PULISCI) (commento di \(\$u))\"")

    if [ -n "$nel_testo" ] || [ -n "$nei_commenti" ]; then
        [ -n "$nel_testo" ]    && printf '%s\n' "$nel_testo"    | sed 's/^/- /'
        [ -n "$nei_commenti" ] && printf '%s\n' "$nei_commenti" | sed 's/^/- /'
    else
        echo "_nessuna opzione spuntata_"
        ultimo=$(gh api --paginate "repos/$REPO/issues/$num/comments" \
            --jq 'last | select(. != null)
                  | "\(.user.login): \(.body | gsub("\r"; ""))"')
        if [ -n "$ultimo" ]; then
            echo
            echo "Ultimo commento:"
            echo
            printf '%s\n' "$ultimo" | sed 's/^/> /'
        fi
    fi
done
