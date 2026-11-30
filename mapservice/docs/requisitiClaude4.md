# mapservice · Requisiti riformulati

> Ricavato il 2026-11-30 da `bozza-requisiti-4.md` (generato alle 16:52 dalle issue con label `progetto-mapservice` del repository [isss27reference](https://github.com/anatali/isss27reference)).
>
> **Nota sulla fonte.** In tutte le issue la sezione *Decisione / Assunzione consolidata* è ancora vuota (contiene solo il commento segnaposto). Le decisioni e le assunzioni riportate qui sono quindi **sintetizzate dalle risposte e dai commenti** di ciascuna issue, come il segnaposto stesso prevede. Vanno ricopiate, una volta approvate, nella sezione *Decisione / Assunzione consolidata* della issue corrispondente.
>
> **Rispetto alla versione precedente** (`bozza-requisiti-3.md`) cambia una sola assunzione: D2 indica ora l’interpretazione adottata, (a) i valori nella risposta. Le altre modifiche sono di forma: tolto `Closes` dal commento di D1, corretto il titolo di D10, compilata la sezione *Termine* di D10, indicato il committente nella #46.

## Requisito originale

> Realizzare un microservizio denominato 'mapservice' che calcoli e visualizzi il grafico della funzione iterativa nota come «mappa logistica».

Fonte: [#46](https://github.com/anatali/isss27reference/issues/46).

## Requisito riformulato

Realizzare un microservizio **mapservice**, componente di rete dispiegabile in modo indipendente, utilizzabile sia da altri programmi sia da persone tramite browser (D3).

A ogni richiesta il client fornisce i parametri della mappa logistica x<sub>n+1</sub> = r · x<sub>n</sub> · (1 − x<sub>n</sub>), cioè r, x<sub>0</sub> e N, con N ≤ N<sub>max</sub> (D4, D10). Il servizio calcola la serie temporale x<sub>n</sub> in funzione di n (D1, assunzione) a calcolo finito, senza aggiornamenti durante il calcolo (D6).

Per ogni richiesta il servizio fornisce una e una sola risposta, entro un tempo massimo: un esito di successo oppure un esito di fallimento con la sua causa (D7). L’esito di successo contiene direttamente, nella risposta stessa, i valori della traiettoria (D2 (a), assunzione): N+1 valori, da x<sub>0</sub> a x<sub>N</sub>, così che il punto di partenza sia visibile (D10). Il servizio genera i valori; il grafico è visualizzato dal client che li riceve, sul proprio dispositivo, mediante un browser (D5, D9).

Restano da definire il valore di N<sub>max</sub>, il tempo massimo di risposta e il criterio di correttezza dei valori (D8).

## Decisioni e assunzioni

| Id | Tema | Decisione o assunzione | Stato | Issue | Nella PR di `docs/requisiti.md` |
| :--- | :--- | :--- | :--- | :--- | :--- |
| D1 | Quale grafico | Serie temporale x<sub>n</sub> in funzione di n: la più semplice e la base per le altre | assunzione | [#47](https://github.com/anatali/isss27reference/issues/47) | `Refs #47` |
| D2 | Contenuto della risposta | (a) I valori calcolati, nella risposta: con D9 (b) è il client a disegnare il grafico, quindi gli servono i valori | assunzione | [#56](https://github.com/anatali/isss27reference/issues/56) | `Refs #56` |
| D3 | Microservizio | (b) Componente di rete dispiegabile in modo indipendente, usabile da altri programmi e da persone via browser | decisa | [#48](https://github.com/anatali/isss27reference/issues/48) | `Closes #48` |
| D4 | Parametri | (b) I parametri sono forniti a ogni richiesta | decisa | [#49](https://github.com/anatali/isss27reference/issues/49) | `Closes #49` |
| D5 | Visualizzazione | (b) Sul dispositivo del client, mediante un browser | decisa | [#51](https://github.com/anatali/isss27reference/issues/51) | `Closes #51` |
| D6 | Modo del grafico | (a) Grafico a calcolo finito; l’aggiornamento incrementale (b) resta un’evoluzione possibile | decisa | [#52](https://github.com/anatali/isss27reference/issues/52) | `Closes #52` |
| D7 | Errori e tempi | (b) Una sola risposta per richiesta, entro un tempo massimo; il valore del tempo massimo non è ancora fissato | decisa | [#54](https://github.com/anatali/isss27reference/issues/54) | `Closes #54` |
| D8 | Correttezza | Confronto con valori fissi; il committente non ha compreso la domanda, da riproporre dopo l’analisi del problema | assunzione | [#53](https://github.com/anatali/isss27reference/issues/53) | `Refs #53` |
| D9 | Vedere il grafico | (b) Il servizio genera solo i valori; il grafico è visualizzato dal client che riceve i dati | decisa | [#55](https://github.com/anatali/isss27reference/issues/55) | `Closes #55` |
| D10 | Numero dei valori | (b) N+1 valori, da x<sub>0</sub> a x<sub>N</sub> (punto di partenza visibile), con N ≤ N<sub>max</sub>; N<sub>max</sub> da definire | decisa | [#57](https://github.com/anatali/isss27reference/issues/57) | `Closes #57` |

## Domande aperte

- **D2 · Contenuto della risposta.** L’interpretazione è ora esplicita, (a), ma il commento la presenta come «Assunzione di lavoro: si decide (a)»: le due espressioni dicono cose diverse. Se il committente ha risposto, conviene scrivere «Decisione: (a)» e passare a `Closes #56`; altrimenti «Assunzione di lavoro (in attesa di risposta): (a)», come in D1 e D8. Nel secondo caso il modello qak può restare `done(TODO)`, oppure precisare il payload sotto assunzione, con un commento che rinvia a D2.
- **N<sub>max</sub> (D10).** Il committente ha fissato il principio (N ≤ N<sub>max</sub>), non il valore. Con D2 (a) la dimensione del messaggio cresce con N, quindi il valore dipende anche da quanto può essere grande una risposta: è una questione da portare nell’analisi del problema. Per tracciarla si può aprire una issue dedicata, oppure tenerla in D10 con `Refs` invece di `Closes`.
- **Tempo massimo (D7).** Deciso il principio, non il valore.
- **D8 · Correttezza.** L’assunzione «confronto con valori fissi» vale solo nelle prime iterazioni: per alcuni valori di r la mappa è caotica e i valori calcolati divergono da qualunque riferimento dopo alcune decine di passi. Va spiegato al committente dopo l’analisi del problema.

## Conseguenze della risposta su D10

- **Scenario S1 (slide 15).** La riga «il numero dei valori è <N o N+1> (D10)» diventa «riceve 9 valori» per N = 8.
- **Test di accettazione.** L’oracolo commentato in `t1` di `TestMapserviceContract.java` (9 valori, l’ultimo vicino a 0,5) ora è giustificato dai requisiti e si può attivare: D2 (a) dice che i valori arrivano nella risposta. Finché D2 resta un’assunzione, il test verifica un’assunzione, non un requisito confermato.

## Segnalazioni

### Risolte rispetto alla versione precedente

- **`Closes` nel commento di D1 (#47):** rimosso. D1 è un’assunzione, quindi nella PR va `Refs #47`.
- **D2 senza lettera:** il commento indica ora (a).
- **Titolo di D10 (#57):** ora «Numero valori».
- **Committente nella #46:** indicato («dittaxyz»).

### Ancora aperte

1. **«Closes #46» nel commento di D3 (#48).** Al merge della PR chiuderebbe la issue del requisito invece di quella della domanda: va tolto, oppure sostituito da `Closes #48`.
2. **D2: «Assunzione di lavoro: si decide (a)».** Va scelta una delle due forme (vedi *Domande aperte*).
3. **Termine di D10 (#57).** Ora è un termine, ma con un refuso e uno spazio doppio: «Numero dei  vaòori».
4. **Commenti nel modello `src/mapservice_requisiti.qaktt`.** Non visibili nella bozza, che contiene solo le issue: se non sono stati aggiornati, citano ancora «D6» per errori e tempi (ora D7) e «D10» per la risposta entro un tempo massimo (D10 indica ora il numero dei valori).
5. **Refusi.** «[mapservic]» nel titolo di D9; «mapervice», «mapsercie» nel campo progetto; «omponente» in D3; titoli con «D1 -» e altri con «D2 ·»; un apice inverso isolato nella risposta a D10 («N <= NMAX,`»); «defnita» nella modalità di lavoro.
