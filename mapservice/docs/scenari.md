# Scenari di accettazione — mapservice

> **Sprint0**: S1 e S2, il contratto. **Sprint1, analisi**: S3–S10 dall'analisi del dominio.
> **Sprint1, progetto**: scenari adeguati alle risposte del committente (`docs/progetto-sprint1.md`):
> N ≤ 100 (Q5), valori arrotondati a **due decimali** (Q6), cause di fallimento distinte (Q4).
> D8: il committente vuole un caso, e un test, per ogni comportamento della mappa (`TestMapserviceProject.java`).
> Il servizio scrive i valori con due decimali (0.50); il payload viaggia come termine Prolog e il client riceve 0.5: i valori si confrontano come numeri.
>
> `<T>`: tempo oltre il quale il client non attende più (D7, Q8). Valore provvisorio: 5 s.

## Regimi

| Scenario | Regime | Richiesta (r, x0, N) | Risposta attesa |
| :--- | :--- | :--- | :--- |
| S1 | punto fisso superstabile | 2, 0.7, 8 | 9 valori; l'ultimo 0.50 |
| S3 | estinzione, 0 < r ≤ 1 | 0.5, 0.5, 20 | 21 valori non crescenti; l'ultimo 0.00 |
| S4 | punto fisso, 1 < r ≤ 3 | 2.8, 0.2, 100 | l'ultimo 0.64 (1 − 1/r) |
| S5 | periodo 2 | 3.2, 0.2, 100 | gli ultimi due: 0.51, 0.80 |
| S6 | periodo 4 | 3.5, 0.2, 100 | gli ultimi quattro: 0.50, 0.87, 0.38, 0.83 |
| S7 | periodo 3 nel caos | 3.83, 0.2, 100 | gli ultimi tre: 0.16, 0.50, 0.96 |

## Caos e casi limite

| Scenario | Caso | Richiesta (r, x0, N) | Risposta attesa |
| :--- | :--- | :--- | :--- |
| S8 | caos | 4, 0.2, 100 | tutti i valori in [0, 1]; i primi: 0.20, 0.64, 0.92, 0.29, 0.82, 0.59 (il confronto con un riferimento vale per i primi ~38 passi) |
| S9 | nessun passo | 2, 0.3, 0 | un solo valore: 0.30 |
| S10 | partenze degeneri | 3.7, 0 (o 1), 5 | l'ultimo 0.00 |
| S10 | partenza degenere | 4, 0.5, 3 | 0.50, 1.00, 0.00, 0.00 |

## Fallimenti (Q4)

| Scenario | Richiesta | Risposta attesa |
| :--- | :--- | :--- |
| S2 | -2, 0.7, 8 | `failed(wrongr)` |
| S11 | 2, 1.5, 8 | `failed(wrongx0)` |
| S11 | 2, 0.7, 101 | `failed(wrongn)` |
| S11 | abc, 0.7, 8 | `failed(malformed)` |

## Osservazione per il committente
Vicino a una biforcazione 100 passi possono non bastare: per r = 3 (punto fisso 2/3) i valori dopo 100 passi, a due decimali, sono ancora 0.64 e 0.69 alternati, e sembrano un periodo 2.
