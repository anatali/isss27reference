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

Lo script è idempotente: le etichette esistenti vengono aggiornate,
la milestone e le issue già presenti (stesso titolo) non vengono duplicate.

## Etichette

| Etichetta | Significato |
|---|---|
| `domanda-committente` | domanda da porre al committente |
| `dominio` | dimensione della griglia, bordo, regole |
| `interazione` | comandi e loro semantica |
| `owner` | regola del gestore unico |
| `visualizzazione` | che cosa mostra la pagina, e quando |
| `dispiegamento` | dove e come si raggiunge il servizio |
