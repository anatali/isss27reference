# Requisiti — mapservice

> Riformulazione del testo del committente ([#46](https://github.com/anatali/isss27reference/issues/46)) sulla base delle decisioni e delle assunzioni emerse nelle issue D1–D11, raccolte in `bozza-requisiti-5.md` (2026-12-01).
> Le sezioni *Decisione / Assunzione consolidata* delle issue sono ancora vuote: il contenuto è ricavato dai commenti e va confermato in revisione, nella pull request.

## 1. Obiettivo

Testo originale del committente:

> Realizzare un microservizio denominato 'mapservice' che calcoli e visualizzi il grafico della funzione iterativa nota come «mappa logistica».

Riformulato: realizzare un microservizio **`mapservice`** che, a ogni richiesta, calcoli i valori della mappa logistica

$$x_{n+1} = r \cdot x_n \cdot (1 - x_n)$$

e li restituisca a chi ha fatto la richiesta; il grafico è visualizzato dal client (RF5).

## 2. Requisiti funzionali

* **RF1 — Microservizio (D3, [#48](https://github.com/anatali/isss27reference/issues/48)).** Componente di rete dispiegabile in modo indipendente, utilizzabile sia da altri programmi sia da persone tramite browser.

* **RF2 — Parametri a ogni richiesta (D4, [#49](https://github.com/anatali/isss27reference/issues/49)).** I parametri del calcolo, cioè i parametri della formula ($r$, $x_0$) e il numero di passi $N$, sono forniti a ogni richiesta; nessun parametro è cablato nel servizio.

* **RF2a — Valori ammessi dei parametri (D11, [#58](https://github.com/anatali/isss27reference/issues/58)).** $0 < r \le 4$ e $x_0 \in [0, 1]$: in questi intervalli tutti i valori calcolati restano in $[0, 1]$. Una richiesta fuori intervallo riceve un esito di fallimento (RNF1).

* **RF3 — Numero dei valori (D10, [#57](https://github.com/anatali/isss27reference/issues/57)).** Il servizio restituisce **$N + 1$ valori**, da $x_0$ a $x_N$, così che il punto di partenza sia visibile; vale il vincolo $N \le N_{\max}$.

* **RF4 — Contenuto della risposta (D2, [#56](https://github.com/anatali/isss27reference/issues/56) — *assunzione*).** La risposta contiene direttamente i valori calcolati (interpretazione (a)).

* **RF5 — Visualizzazione lato client (D9, [#55](https://github.com/anatali/isss27reference/issues/55); D5, [#51](https://github.com/anatali/isss27reference/issues/51)).** Il servizio genera solo i valori; il grafico è visualizzato sul dispositivo del client, mediante un browser.

* **RF6 — Grafico a calcolo finito (D6, [#52](https://github.com/anatali/isss27reference/issues/52)).** I valori sono restituiti a calcolo completato; l'aggiornamento incrementale o guidato (avvio/arresto) resta un'evoluzione possibile.

* **RF7 — Tipo di grafico (D1, [#47](https://github.com/anatali/isss27reference/issues/47) — *assunzione*).** Serie temporale $x_n$ in funzione di $n$.

## 3. Requisiti non funzionali

* **RNF1 — Una sola risposta, entro un tempo massimo (D7, [#54](https://github.com/anatali/isss27reference/issues/54)).** A ogni richiesta, anche errata, il servizio fornisce una e una sola risposta entro un tempo massimo $T_{\max}$. Se il servizio non è raggiungibile non può rispondere: in quel caso il superamento di $T_{\max}$ è rilevato dal client.

* **RNF2 — Correttezza (D8, [#53](https://github.com/anatali/isss27reference/issues/53) — *assunzione*).** In prima battuta la correttezza si verifica per confronto con valori di riferimento fissi; il criterio definitivo sarà concordato con il committente dopo l'analisi del problema.

## 4. Decisioni e assunzioni

| ID | Issue | Stato | Decisione o assunzione | Nella PR |
| :--- | :--- | :--- | :--- | :--- |
| D1 | [#47](https://github.com/anatali/isss27reference/issues/47) | assunzione | Serie temporale $x_n$ in funzione di $n$ | `Refs #47` |
| D2 | [#56](https://github.com/anatali/isss27reference/issues/56) | assunzione | (a) I valori sono nella risposta | `Refs #56` |
| D3 | [#48](https://github.com/anatali/isss27reference/issues/48) | decisa | Componente di rete indipendente, per programmi e browser | `Closes #48` |
| D4 | [#49](https://github.com/anatali/isss27reference/issues/49) | decisa | Parametri forniti a ogni richiesta | `Closes #49` |
| D5 | [#51](https://github.com/anatali/isss27reference/issues/51) | decisa | Grafico sul dispositivo del client, via browser | `Closes #51` |
| D6 | [#52](https://github.com/anatali/isss27reference/issues/52) | decisa | Calcolo finito; incrementale possibile in futuro | `Closes #52` |
| D7 | [#54](https://github.com/anatali/isss27reference/issues/54) | decisa | Una sola risposta per richiesta, entro $T_{\max}$ | `Closes #54` |
| D8 | [#53](https://github.com/anatali/isss27reference/issues/53) | assunzione | Confronto con valori fissi | `Refs #53` |
| D9 | [#55](https://github.com/anatali/isss27reference/issues/55) | decisa | Il servizio genera i valori, il client visualizza | `Closes #55` |
| D10 | [#57](https://github.com/anatali/isss27reference/issues/57) | decisa | $N + 1$ valori, da $x_0$ a $x_N$, con $N \le N_{\max}$ | `Closes #57` |
| D11 | [#58](https://github.com/anatali/isss27reference/issues/58) | decisa | $0 < r \le 4$, $x_0 \in [0, 1]$; fuori intervallo, esito di fallimento | `Closes #58` |

Una pull request chiude una issue solo se la parola chiave la precede direttamente: `Closes #48, #49` chiuderebbe solo la #48. Per questo ogni issue ha la sua riga.

## 5. Punti aperti

* **$N_{\max}$ (D10).** È stato fissato il vincolo, non il valore. Con RF4 la dimensione della risposta cresce con $N$, quindi il valore dipende anche dalla dimensione massima di un messaggio: è un tema dell'analisi del problema. Se si vuole tenerlo aperto in D10, nella PR si usa `Refs #57` invece di `Closes #57`.
* **$T_{\max}$ (D7).** È stato deciso il principio, non il valore.
* **Criterio di correttezza (D8).** Il confronto con valori fissi regge solo nei primi passi. Per alcuni valori di $r$ la mappa è caotica: una differenza minima, come l'arrotondamento dell'ultima cifra, cresce a ogni iterazione, e dopo qualche decina di passi i valori non coincidono più con alcun riferimento. Alternative da proporre al committente: tolleranza (b) o riconoscimento del regime (c).
* **D2 è un'assunzione.** Se il committente conferma (a), D2 diventa decisa e nella PR si passa da `Refs #56` a `Closes #56`.
