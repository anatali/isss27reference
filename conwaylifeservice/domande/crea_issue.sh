#!/usr/bin/env bash
# Crea etichette, milestone e issue per le domande al committente
# di conwaylifeservice (analisi dei requisiti).
# Uso:  bash crea_issue.sh          (repository predefinito)
#       REPO=owner/repo bash crea_issue.sh
set -euo pipefail

REPO="${REPO:-anatali/isss27reference}"
MILESTONE="Analisi dei requisiti · conwaylifeservice"
DIR="$(cd "$(dirname "$0")" && pwd)"

echo "Repository: $REPO"

# --- etichette (--force aggiorna quelle che esistono già)
gh label create progetto-conwaylifeservice --repo "$REPO" --force \
    --color 0052CC --description "Progetto conwaylifeservice"
gh label create domanda-committente --repo "$REPO" --force \
    --color 1D5B78 --description "Domanda da porre al committente"
gh label create dominio --repo "$REPO" --force \
    --color 2E6B4F --description "Griglia, bordo, regole"
gh label create interazione --repo "$REPO" --force \
    --color 6A4C93 --description "Comandi e loro semantica"
gh label create owner --repo "$REPO" --force \
    --color 8A3B12 --description "Regola del gestore unico"
gh label create visualizzazione --repo "$REPO" --force \
    --color 56636D --description "Che cosa mostra la pagina, e quando"
gh label create dispiegamento --repo "$REPO" --force \
    --color A3341F --description "Dove e come si raggiunge il servizio"

# --- milestone (creata solo se manca)
esiste=$(gh api "repos/$REPO/milestones?state=all&per_page=100" \
    --jq ".[] | select(.title == \"$MILESTONE\") | .number")
if [ -z "$esiste" ]; then
    gh api "repos/$REPO/milestones" \
        -f title="$MILESTONE" \
        -f description="Domande al committente su conwaylifeservice"
    echo "Milestone creata: $MILESTONE"
else
    echo "Milestone già presente: $MILESTONE"
fi

# --- issue (una per domanda)
# titolo: [progetto-conwaylifeservice] Di · ...
# una issue con il vecchio titolo "Di · ..." viene rinominata, non duplicata
PREFIX="[conwaylifeservice]"
LABELS_FISSE="progetto-conwaylifeservice,domanda-committente"
cerca() {   # $1 = titolo esatto; stampa il numero della issue, se esiste
    gh issue list --repo "$REPO" --state all --limit 200 \
        --json number,title \
        --jq ".[] | select(.title == \"$1\") | .number"
}
while IFS='|' read -r id tema titolo <&3; do
    # tollera file con fine riga Windows (CRLF)
    id="${id%$'\r'}"; tema="${tema%$'\r'}"; titolo="${titolo%$'\r'}"
    [ -z "$id" ] && continue
    vecchio="$id · $titolo"
    title="$PREFIX $id · $titolo"
    if [ -n "$(cerca "$title")" ]; then
        echo "già presente: $title"
        continue
    fi
    n=$(cerca "$vecchio")
    if [ -n "$n" ]; then
        gh issue edit "$n" --repo "$REPO" \
            --title "$title" \
            --add-label "$LABELS_FISSE,$tema"
        echo "rinominata #$n: $title"
        continue
    fi
    gh issue create --repo "$REPO" \
        --title "$title" \
        --label "$LABELS_FISSE,$tema" \
        --milestone "$MILESTONE" \
        --body-file "$DIR/$id.md"
done 3< "$DIR/domande.txt"
