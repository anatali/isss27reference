# Domande al committente · conwaylifeservice

Analisi dei requisiti. Ogni domanda è un file Markdown (`D1.md` … `D16.md`)
con le sezioni Contesto, Domanda, Opzioni, Impatto.
`domande.txt` elenca, una per riga: identificatore | tema | titolo.

## Creare etichette, milestone e issue

Prerequisiti: `gh` installato e autenticato (`gh auth status`).

```bash
cd conwaylifeservice/domande
bash crea_issue.sh
```

Per un altro repository:

```bash
REPO=<OWNER>/<REPO> bash crea_issue.sh
```

Ogni issue ha titolo `[progetto-conwaylifeservice] Di · …` e le etichette
`progetto-conwaylifeservice`, `domanda-committente` e quella del tema.

Lo script si può rilanciare: le etichette esistenti vengono aggiornate,
la milestone e le issue già presenti (stesso titolo) non vengono duplicate;
una issue creata con il vecchio titolo `Di · …` viene rinominata e riceve
le etichette mancanti.

## Etichette

| Etichetta | Significato |
|---|---|
| `progetto-conwaylifeservice` | issue del progetto conwaylifeservice (su tutte) |
| `domanda-committente` | domanda da porre al committente |
| `dominio` | dimensione della griglia, bordo, regole |
| `interazione` | comandi e loro semantica |
| `owner` | regola del gestore unico |
| `visualizzazione` | che cosa mostra la pagina, e quando |
| `dispiegamento` | dove e come si raggiunge il servizio |
