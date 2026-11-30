# mapservice · Requisiti riformulati

> Ricavato il 2026-11-30 da `bozza-requisiti-1.md`, generato dalle issue con label `progetto-mapservice` del repository [isss27reference](https://github.com/anatali/isss27reference).
>
> **Nota sulla fonte.** In tutte le issue la sezione *Decisione / Assunzione consolidata* è ancora vuota (contiene solo il commento segnaposto). Le decisioni e le assunzioni riportate qui sono quindi **sintetizzate dalle risposte e dai commenti** di ciascuna issue, come il segnaposto stesso prevede. Vanno ricopiate, una volta approvate, nella sezione *Decisione / Assunzione consolidata* della issue corrispondente.

## Requisito originale

> Realizzare un microservizio denominato 'mapservice' che calcoli e visualizzi il grafico della funzione iterativa nota come «mappa logistica».

Fonte: [#46](https://github.com/anatali/isss27reference/issues/46).

## Requisito riformulato

Realizzare un microservizio **mapservice**, componente di rete dispiegabile in modo indipendente, utilizzabile sia da altri programmi sia da persone tramite browser (D3).

A ogni richiesta il client fornisce i parametri della mappa logistica x<sub>n+1</sub> = r · x<sub>n</sub> · (1 − x<sub>n</sub>), cioè r, x<sub>0</sub> e N (D4). Il servizio calcola la serie temporale x<sub>n</sub> in funzione di n (D1, assunzione) a calcolo finito, senza aggiornamenti durante il calcolo (D6).

Per ogni richiesta il servizio fornisce una e una sola risposta, entro un tempo massimo: un esito di successo oppure un esito di fallimento con la sua causa (D7). Il servizio genera i valori; il grafico è visualizzato dal client che li riceve, sul proprio dispositivo, mediante un browser (D5, D9).

Restano da definire il contenuto della risposta di successo (D2) e il criterio di correttezza dei valori (D8).

## Decisioni e assunzioni

| Id | Tema | Decisione o assunzione | Stato | Issue | Nella PR di `docs/requisiti.md` |
| :--- | :--- | :--- | :--- | :--- | :--- |
| D1 | Quale grafico | Serie temporale x<sub>n</sub> in funzione di n: la più semplice e la base per le altre | assunzione | [#47](https://github.com/anatali/isss27reference/issues/47) | `Refs #47` |
| D2 | Contenuto della risposta | — (nessuna risposta; interpretazioni non compilate) | aperta | [#56](https://github.com/anatali/isss27reference/issues/56) | `Refs #56` |
| D3 | Microservizio | (b) Componente di rete dispiegabile in modo indipendente, usabile da altri programmi e da persone via browser | decisa | [#48](https://github.com/anatali/isss27reference/issues/48) | `Closes #48` |
| D4 | Parametri | (b) I parametri sono forniti a ogni richiesta | decisa | [#49](https://github.com/anatali/isss27reference/issues/49) | `Closes #49` |
| D5 | Visualizzazione | (b) Sul dispositivo del client, mediante un browser | decisa | [#51](https://github.com/anatali/isss27reference/issues/51) | `Closes #51` |
| D6 | Modo del grafico | (a) Grafico a calcolo finito; l’aggiornamento incrementale (b) resta un’evoluzione possibile | decisa | [#52](https://github.com/anatali/isss27reference/issues/52) | `Closes #52` |
| D7 | Errori e tempi | (b) Una sola risposta per richiesta, entro un tempo massimo; il valore del tempo massimo non è ancora fissato | decisa | [#54](https://github.com/anatali/isss27reference/issues/54) | `Closes #54` |
| D8 | Correttezza | Confronto con valori fissi; il committente non ha compreso la domanda, da riproporre dopo l’analisi del problema | assunzione | [#53](https://github.com/anatali/isss27reference/issues/53) | `Refs #53` |
| D9 | Vedere il grafico | (b) Il servizio genera solo i valori; il grafico è visualizzato dal client che riceve i dati | decisa | [#55](https://github.com/anatali/isss27reference/issues/55) | `Closes #55` |

## Domande aperte

- **D2 · Contenuto della risposta.** La issue non ha interpretazioni né risposte. D9 suggerisce che l’esito di successo contenga i valori calcolati (o un modo per ottenerli): conviene compilare le interpretazioni partendo da qui.
- **D8 · Correttezza.** L’assunzione «confronto con valori fissi» vale solo nelle prime iterazioni: per alcuni valori di r la mappa è caotica e i valori calcolati divergono da qualunque riferimento dopo alcune decine di passi. Va spiegato al committente dopo l’analisi del problema.
- **Tempo massimo (D7).** Deciso il principio, non il valore.

## Segnalazioni

1. **D9 smentisce un’assunzione del modello.** Nelle slide 20–21 `viewer` è `hidden` nell’ipotesi che lo strumento di presentazione sia fornito dal sistema. Con D9 (b) la presentazione sta dal lato del client: `viewer` non è un attore interno, e il modello va rivisto.
2. **«Closes #46» nei commenti di D1 e D3.** La parola chiave deve indicare la issue della domanda (`Closes #48` per D3), non la #46: al merge della PR chiuderebbe la issue del requisito.
3. **Numerazione diversa da quella delle slide.** Nelle issue D6 è il modo del grafico, D7 errori e tempi, D8 la correttezza, D9 chi fornisce lo strumento. Nelle slide e nei commenti del modello qak (`// D6, S2`) D6 indica errori e tempi. Conviene allineare le slide alla numerazione delle issue.
4. **Testo estraneo nella issue D5 (#51).** Il corpo contiene un frammento di istruzioni sul template («Cosa cambia quando apri una nuova issue…», con marcatori `[cite: 1]`), da rimuovere.
5. **Refusi nei titoli e nei corpi.** «[mapservic]» nel titolo di D9; «mapervice», «mapsercie» nel campo progetto; titoli con «D1 -» e altri con «D2 ·». Nella #46 l’elenco delle domande indica «#48 D2 - Cosa si intende per microservizio?», mentre la #48 è D3.
6. **Modalità di lavoro (#46).** Il commento ha ancora i segnaposto `<nome o ruolo>` e `<…>`.
