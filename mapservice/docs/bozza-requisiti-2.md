# Analisi dei Requisiti

> Generato automaticamente il 2026-11-30 16:14 dalle issue con label `progetto-mapservice`.

## Indice delle decisioni / domande

| Ordine | Titolo | Stato | Issue |
| :--- | :--- | :--- | :--- |
| D1 | [mapservice] D1 - Quale grafico? | OPEN | [#47](https://github.com/anatali/isss27reference/issues/47) |
| D2 | [mapservice] D2 · Contenuto della risposta | OPEN | [#56](https://github.com/anatali/isss27reference/issues/56) |
| D3 | [mapservice] D3 - microservizio? | OPEN | [#48](https://github.com/anatali/isss27reference/issues/48) |
| D4 | [mapservice] D4 - Parametri fissi? | OPEN | [#49](https://github.com/anatali/isss27reference/issues/49) |
| D5 | [mapservice] D5 - visualizzazione | OPEN | [#51](https://github.com/anatali/isss27reference/issues/51) |
| D6 | [mapservice] D6 · Modo del grafico | OPEN | [#52](https://github.com/anatali/isss27reference/issues/52) |
| D7 | [mapservice] D7 · errori e tempi | OPEN | [#54](https://github.com/anatali/isss27reference/issues/54) |
| D8 | [mapservice] D8 · correttezza | OPEN | [#53](https://github.com/anatali/isss27reference/issues/53) |
| D9 | [mapservic] D9 · Vedere il grafico | OPEN | [#55](https://github.com/anatali/isss27reference/issues/55) |
| D10 | [mapservice] D10 · Quanto valor? | OPEN | [#57](https://github.com/anatali/isss27reference/issues/57) |
| - | mapservice - testo del committente | OPEN | [#46](https://github.com/anatali/isss27reference/issues/46) |

---

## Dettaglio domande e risposte

### [mapservice] D1 - Quale grafico? (#47)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/47

#### Testo della domanda
Progetto
Nome progetto (mapervice)
## Termine
«il grafico della funzione iterativa» x<sub>n+1</sub> = r &middot; x<sub>n</sub> &middot; (1 - x<sub>n</sub>)
## Interpretazioni
(a) serie xₙ in funzione di n (b) ragnatela
(c) biforcazione (d) parabola f(x)
## Domanda
Quale di questi grafici? (immagini allegate)
## Impatto
(c) richiede un calcolo per molti valori di r
## Collegamenti
Requisito: #46

#### Risposte / Commenti
> **anatali** (2026-11-28):
> **Assunzione di lavoro** (in attesa di risposta)
> Serie temporale xₙ in funzione di n: è la più semplice e la base per altre
>  
> Si chiude con la PR che aggiorna docs/requisiti.md (Closes https://github.com/anatali/isss27reference/issues/46), non con un commento.

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### [mapservice] D2 · Contenuto della risposta (#56)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/56

#### Testo della domanda
## Progetto
Nome progetto mapservice

## Termine

## Interpretazioni
- (a) valori nella risposta;
- (b) un riferimento da cui il client li scarica;
- (c) i valori insieme ai parametri della richiesta
## Domanda
Cosa riceve chi ha fatto la richiesta?
## Collegamenti
- Requisito #46

#### Risposte / Commenti
> **anatali** (2026-11-30):
> **Assunzione di lavoro** : Con D9 (b) è il client a disegnare il grafico, quindi gli servono i valori.

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### [mapservice] D3 - microservizio? (#48)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/48

#### Testo della domanda
Progetto
Nome progetto (mapervice)
## Termine
«Microservizio»: 
## Interpretazioni
(a) libreria  
(b) omponente di rete dispiegabile in modo indipendente
## Domanda
chi usa il microservizio: una persona con un browser,  un altro programma (servizio) o entrambi?
## Impatto
(a) riduce le possibiltà di utilizzo
## Collegamenti
Requisito: #46

#### Risposte / Commenti
> **anatali** (2026-11-28):
> Interpretazione (b) : microservizio usabile da altri programmi o da persone (via browser)
> 
> Si chiude con la PR che aggiorna docs/requisiti.md (Closes #46), non con un commento.

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### [mapservice] D4 - Parametri fissi? (#49)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/49

#### Testo della domanda
Progetto
Nome progetto (mapervice)
## Termine
Quali parametri?
## Interpretazioni
- (a) Parametri fissi (cablati nel servizio)
- (b) Parametri forniti a ogni richiesta
## Domanda
I parametri sono forniti a ogni richiesta?
## Impatto
Parametri fissi rendeono il servizio meno usabile
## Collegamenti
Requisito #46

#### Risposte / Commenti
> **anatali** (2026-11-28):
> I paramentri devono essere forniti a ogni richiesta

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### [mapservice] D5 - visualizzazione (#51)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/51

#### Testo della domanda
## Progetto
Nome progetto (mapervice)

## Termine
Visualizzazione: 
## Interpretazioni
- (a) sullo schermo della macchina che segue il servizio
- (b) sul dispositivo del client, mediante un browser
## Domanda
Dove si trova chi guarda il grafico?
## Impatto
## Collegamenti
- Requisito #46

```[cite: 1]
### Cosa cambia quando apri una nuova issue
* **Titolo precompilato (`[Progetto] Dn · `):** ti ricorda subito di sostituire `[Progetto]` e `Dn` (es. `[contentLab] D1 · Parametri forniti ad ogni richiesta`)[cite: 1].
* **Sezione `## Progetto` e `## Collegamenti`:** rendono chiaro a colpo d'occhio a quale sottocartella del repository si applica il requisito o la decisione presa[cite: 1].
* **Label:** oltre a `domanda-committente`, puoi selezionare nella barra laterale della issue anche l'eventuale label dedicata del singolo progetto (es. `proj:contentLab`)[cite: 1].

#### Risposte / Commenti
> **anatali** (2026-11-29):
> Adottiamo la interpreazione (b)

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### [mapservice] D6 · Modo del grafico (#52)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/52

#### Testo della domanda
## Progetto
Nome progetto : mapservice

## Termine
Modo del grafico
## Interpretazioni
- (a) Grafico a calcolo finito
- (b) Grafico costruito in modo incrementale e/o guidato con avvio/arresto
## Domanda
Il grafico deve aggiornarsi durante il calcolo?
## Impatto
Aggiornamento incrementale introduce complicazioni
## Collegamenti
- Requisito #46

#### Risposte / Commenti
> **anatali** (2026-11-29):
> Scelta (a). L'opzione (b) resta possibile

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### [mapservice] D7 · errori e tempi (#54)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/54

#### Testo della domanda
## Progetto
Nome progetto mapsercie

## Termine
errori e tempi
## Interpretazioni
- (a) nessuna garanzia
- (b) viene fornita sempre una sola risposta per richiesta, entro un tempo massimo
## Domanda
Cosa deve accadere se la rihiesta è errata o il micorservizio non riesce ad operare?
## Impatto
## Collegamenti
- Requisito #46

#### Risposte / Commenti
> **anatali** (2026-11-29):
> Si segue la interpretazione (b)

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### [mapservice] D8 · correttezza (#53)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/53

#### Testo della domanda
## Progetto
Nome progetto: mapservice

## Termine
correttezza
## Interpretazioni
- (a) valori identici a un riferimento
- (b) valori entro una tolleranze
- (c) riconscimento del regime (punto fisso, periodo, caos)
## Domanda
Come  verifica che il grafico è giusto?
## Impatto
## Collegamenti
- Requisito #46

#### Risposte / Commenti
> **anatali** (2026-11-29):
> Il committente non capisce bene la domanda. Occorre affrontare la analisi del problema e poi spiegare.
> 
> **Assunzione di lavoro** (in attesa di risposta)
> Al momento supponiamo si possbile fare il confronto con valori fissi

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### [mapservic] D9 · Vedere il grafico (#55)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/55

#### Testo della domanda
## Progetto
Nome progetto : mapservice

## Termine
Vedere il grafico
## Interpretazioni
- (a) la visualizzazione è fonrita dal servizio
- (b) il servizio genera solo i valori. Il grafico viene visualizzato dal 'client' che riceve i dati
## Domanda
Chi fornisce lo strumento per vedere il grafico?
## Collegamenti
- Requisito #46

#### Risposte / Commenti
> **anatali** (2026-11-29):
> Si sceglie (b)

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### [mapservice] D10 · Quanto valor? (#57)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/57

#### Testo della domanda
## Progetto
Nome progetto mapservice

## Termine
## Interpretazioni
- (a) N valori (non compare x0)
- (b) N+1 valori (punto di partenza visibile)
## Domanda
Quanti valori: N o N+1?
## Collegamenti
- Requisito #46

#### Risposte / Commenti
> **anatali** (2026-11-30):
> Vogliamo N+1 valori, con N <= NMAX,` con NMAX da definire

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### mapservice - testo del committente (#46)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/46

#### Testo della domanda
Realizzare un microservizio denominato 'mapservice' che calcoli e visualizzi il grafico della funzione iterativa nota come «mappa logistica».

### Domande al commitente

- #47 D1- Quale grafico?
- #48 D2 - Cosa si intende per microservizio?

#### Risposte / Commenti
> **anatali** (2026-11-28):
> Modalità di lavoro con il committente
> Committente: <nome o ruolo>
> Risponde via: GitHub (issue e PR)
> Frequenza: <…>

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---
