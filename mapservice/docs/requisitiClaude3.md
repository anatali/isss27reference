# mapservice · Requisiti riformulati

> Ricavato il 2026-11-30 da `bozza-requisiti-3.md` (generato alle 16:40 dalle issue con label `progetto-mapservice` del repository [isss27reference](https://github.com/anatali/isss27reference)).
>
> **Nota sulla fonte.** In tutte le issue la sezione *Decisione / Assunzione consolidata* è ancora vuota (contiene solo il commento segnaposto). Le decisioni e le assunzioni riportate qui sono quindi **sintetizzate dalle risposte e dai commenti** di ciascuna issue, come il segnaposto stesso prevede. Vanno ricopiate, una volta approvate, nella sezione *Decisione / Assunzione consolidata* della issue corrispondente.
>
> **Rispetto alla versione precedente** (`bozza-requisiti-2.md`) non cambia nessuna decisione né assunzione: le modifiche alle issue sono di forma. In D2 e D10 è stata compilata la sezione *Termine*; da D5 è stato rimosso il testo estraneo; da D1 è stata tolta la sezione *Impatto*; dalla #46 è stato tolto l’elenco incompleto delle domande; nella modalità di lavoro è stata indicata la frequenza. Le segnalazioni in fondo sono aggiornate di conseguenza.

## Requisito originale

> Realizzare un microservizio denominato 'mapservice' che calcoli e visualizzi il grafico della funzione iterativa nota come «mappa logistica».

Fonte: [#46](https://github.com/anatali/isss27reference/issues/46).

## Requisito riformulato

Realizzare un microservizio **mapservice**, componente di rete dispiegabile in modo indipendente, utilizzabile sia da altri programmi sia da persone tramite browser (D3).

A ogni richiesta il client fornisce i parametri della mappa logistica x<sub>n+1</sub> = r · x<sub>n</sub> · (1 − x<sub>n</sub>), cioè r, x<sub>0</sub> e N, con N ≤ N<sub>max</sub> (D4, D10). Il servizio calcola la serie temporale x<sub>n</sub> in funzione di n (D1, assunzione) a calcolo finito, senza aggiornamenti durante il calcolo (D6).

Per ogni richiesta il servizio fornisce una e una sola risposta, entro un tempo massimo: un esito di successo oppure un esito di fallimento con la sua causa (D7). L’esito di successo contiene i valori della traiettoria (D2, assunzione): N+1 valori, da x<sub>0</sub> a x<sub>N</sub>, così che il punto di partenza sia visibile (D10). Il servizio genera i valori; il grafico è visualizzato dal client che li riceve, sul proprio dispositivo, mediante un browser (D5, D9).

Restano da definire il valore di N<sub>max</sub>, il tempo massimo di risposta e il criterio di correttezza dei valori (D8).

## Decisioni e assunzioni

| Id | Tema | Decisione o assunzione | Stato | Issue | Nella PR di `docs/requisiti.md` |
| :--- | :--- | :--- | :--- | :--- | :--- |
| D1 | Quale grafico | Serie temporale x<sub>n</sub> in funzione di n: la più semplice e la base per le altre | assunzione | [#47](https://github.com/anatali/isss27reference/issues/47) | `Refs #47` |
| D2 | Contenuto della risposta | I valori calcolati: con D9 (b) è il client a disegnare il grafico, quindi gli servono i valori | assunzione | [#56](https://github.com/anatali/isss27reference/issues/56) | `Refs #56` |
| D3 | Microservizio | (b) Componente di rete dispiegabile in modo indipendente, usabile da altri programmi e da persone via browser | decisa | [#48](https://github.com/anatali/isss27reference/issues/48) | `Closes #48` |
| D4 | Parametri | (b) I parametri sono forniti a ogni richiesta | decisa | [#49](https://github.com/anatali/isss27reference/issues/49) | `Closes #49` |
| D5 | Visualizzazione | (b) Sul dispositivo del client, mediante un browser | decisa | [#51](https://github.com/anatali/isss27reference/issues/51) | `Closes #51` |
| D6 | Modo del grafico | (a) Grafico a calcolo finito; l’aggiornamento incrementale (b) resta un’evoluzione possibile | decisa | [#52](https://github.com/anatali/isss27reference/issues/52) | `Closes #52` |
| D7 | Errori e tempi | (b) Una sola risposta per richiesta, entro un tempo massimo; il valore del tempo massimo non è ancora fissato | decisa | [#54](https://github.com/anatali/isss27reference/issues/54) | `Closes #54` |
| D8 | Correttezza | Confronto con valori fissi; il committente non ha compreso la domanda, da riproporre dopo l’analisi del problema | assunzione | [#53](https://github.com/anatali/isss27reference/issues/53) | `Refs #53` |
| D9 | Vedere il grafico | (b) Il servizio genera solo i valori; il grafico è visualizzato dal client che riceve i dati | decisa | [#55](https://github.com/anatali/isss27reference/issues/55) | `Closes #55` |
| D10 | Numero dei valori | (b) N+1 valori, da x<sub>0</sub> a x<sub>N</sub> (punto di partenza visibile), con N ≤ N<sub>max</sub>; N<sub>max</sub> da definire | decisa | [#57](https://github.com/anatali/isss27reference/issues/57) | `Closes #57` |

## Domande aperte

- **D2 · Contenuto della risposta.** L’assunzione dice che al client servono i valori, ma non indica quale interpretazione adotta: (a) i valori nella risposta, oppure (c) i valori insieme ai parametri della richiesta. Anche (b), un riferimento da cui scaricarli, li fornisce, ma con una seconda interazione. Conviene completare il commento indicando la lettera, per esempio «(a)». Finché il committente non conferma, il modello qak resta `done(TODO)`.
- **N<sub>max</sub> (D10).** Il committente ha fissato il principio (N ≤ N<sub>max</sub>), non il valore. Con D2 (a) la dimensione del messaggio cresce con N, quindi il valore dipende anche da quanto può essere grande una risposta: è una questione da portare nell’analisi del problema. Per tracciarla si può aprire una issue dedicata, oppure tenerla in D10 con `Refs` invece di `Closes`.
- **Tempo massimo (D7).** Deciso il principio, non il valore.
- **D8 · Correttezza.** L’assunzione «confronto con valori fissi» vale solo nelle prime iterazioni: per alcuni valori di r la mappa è caotica e i valori calcolati divergono da qualunque riferimento dopo alcune decine di passi. Va spiegato al committente dopo l’analisi del problema.

## Conseguenze della risposta su D10

- **Scenario S1 (slide 15).** La riga «il numero dei valori è <N o N+1> (D10)» diventa «riceve 9 valori» per N = 8.
- **Test di accettazione.** L’oracolo commentato in `t1` di `TestMapserviceContract.java` (9 valori, l’ultimo vicino a 0,5) ora è giustificato dai requisiti e si potrà attivare quando D2 sarà confermata.

## Segnalazioni

### Risolte rispetto alla versione precedente

- **Testo estraneo in D5 (#51):** rimosso.
- **Elenco incompleto delle domande nella #46:** rimosso. Il corpo della #46 contiene ora solo il testo del committente; l’elenco completo è l’indice generato da `estrai_domande.py`.
- **Sezione Termine di D2 (#56):** compilata con «Contenuto della risposta».

### Ancora aperte

1. **Commenti nel modello `src/mapservice_requisiti.qaktt`.** I commenti citano «D6» per errori e tempi (ora D7) e «D10» per la risposta sempre entro un tempo massimo; D10 indica ora il numero dei valori. Vanno aggiornati.
2. **«Closes #46» nei commenti di D1 e D3.** In D1 compare ora come URL completo (`Closes https://github.com/anatali/isss27reference/issues/46`), con lo stesso effetto. La parola chiave deve indicare la issue della domanda (`Refs #47` per D1, che è un’assunzione; `Closes #48` per D3), non la #46: al merge della PR chiuderebbe la issue del requisito.
3. **Sezione Termine di D10 (#57).** È compilata, ma come domanda e con un refuso: «N o N+1 vaòori?». Il termine è l’oggetto da chiarire, per esempio «numero dei valori restituiti»; la domanda è già nella sezione *Domanda*.
4. **D2 senza lettera.** L’assunzione non dice quale interpretazione adotta (vedi *Domande aperte*).
5. **Refusi.** Titolo di D10 «Quanto valor?» (per «Quanti valori?»); «[mapservic]» nel titolo di D9; «mapervice», «mapsercie» nel campo progetto; «omponente» in D3; titoli con «D1 -» e altri con «D2 ·»; un apice inverso isolato nella risposta a D10 («N <= NMAX,`»); «defnita» nella modalità di lavoro.
6. **Modalità di lavoro (#46).** La frequenza è indicata («non definita»), ma resta il segnaposto `<nome o ruolo>` per il committente.
