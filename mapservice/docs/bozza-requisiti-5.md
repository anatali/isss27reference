# Analisi dei Requisiti

> Generato automaticamente il 2026-12-01 15:56 dalle issue con label `progetto-mapservice`.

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
| D10 | [mapservice] D10 · Numero valori | OPEN | [#57](https://github.com/anatali/isss27reference/issues/57) |
| D11 | [mapservice] D11 · r e  x0 | OPEN | [#58](https://github.com/anatali/isss27reference/issues/58) |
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
(a) serie xₙ in funzione di n 
(b) ragnatela
(c) biforcazione (d) parabola f(x)
## Domanda
Quale di questi grafici? (immagini allegate)
## Collegamenti
Requisito: #46

#### Risposte / Commenti
> **anatali** (2026-11-28):
> **Assunzione di lavoro** (in attesa di risposta)
> Serie temporale xₙ in funzione di n: è la più semplice e la base per altre
>  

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
Contenuto della risposta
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
> **Assunzione di lavoro** : si decide (a).  Questa assunzione è in relazione a #55.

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
> Si sceglie (b). Questa scelta è in relazione a #56

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### [mapservice] D10 · Numero valori (#57)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/57

#### Testo della domanda
## Progetto
Nome progetto mapservice

## Termine
Numero dei  valori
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

### [mapservice] D11 · r e  x0 (#58)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/58

#### Testo della domanda
## Progetto
Nome progetto : mapservice
## Termine
Valori dei parametri
## Interpretazioni
- (a) 0 < r <= 4 and x0 in [0,1] 
- (b) r > 4 ,  x0 qualsiasi
## Domanda
Quali valori di r e x0 sono ammessi?
## Collegamenti
- Requisito #46

#### Risposte / Commenti
> **anatali** (2026-12-01):
> Si impone (a) in quanto, nel caso (b) i valori escono da [0, 1] e divergono.
> Una richiesta fuori intervallo riceve un esito di fallimento.

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---

### mapservice - testo del committente (#46)
- **Stato:** OPEN
- **Link:** https://github.com/anatali/isss27reference/issues/46

#### Testo della domanda
Realizzare un microservizio denominato 'mapservice' che calcoli e visualizzi il grafico della funzione iterativa nota come «mappa logistica».

#### Risposte / Commenti
> **anatali** (2026-11-28):
> **Modalità di lavoro con il committente**
> 
> > Committente: dittaxyz
> > Risponde via: GitHub (issue e PR)
> > Frequenza: non defnita

#### Decisione / Assunzione consolidata
<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->

---
