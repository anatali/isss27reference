# Sprint1 · Progetto — risposte e decisioni

> Risposte del committente (D) e decisioni del gruppo (Q) che il modello di progetto
> `src/mapservice_project.qaktt` realizza. Ogni riga dice dove la decisione si vede.

| Questione | Risposta | Conseguenza nel progetto |
| :--- | :--- | :--- |
| D8 | il committente vuole vedere i valori dei diversi casi, con altrettanti test | un test di accettazione per scenario (S1–S11) in `TestMapserviceProject` |
| Q2 | richieste di client diversi servite in sequenza | coda dell'attore `mapservice`: una richiesta alla volta |
| Q4 | il fallimento indica il tipo | `failed(malformed \| wrongr \| wrongx0 \| wrongn)`; `service.Codec.check` |
| Q5 | N_max dipende dal dominio: 100 | `LogisticParams.N_MAX = 100`; scenari con N ≤ 100 |
| Q6 | valori arrotondati a due decimali | solo nella risposta (`Codec.toPayload`, `Locale.ROOT`); il calcolo resta in doppia precisione |
| Q7 | una sola risposta | un solo `replyTo` per richiesta (≤ 101 valori, circa 500 caratteri) |
| Q8 | se il client non riceve risposta entro T, passa ad altro | il tempo è responsabilità del client (`whenTime`, `@Test(timeout)`) |
| Q9 | il servizio non invia risposte tardive | calcolo delegato all'attore hidden `mapcalculator`; oltre TMAX: stato `toolate`, nessuna risposta |
| Q10 | una richiesta ripetuta è una richiesta nuova | richieste numerate (K); una risposta interna con numero diverso è ignorata |

## Q8, riformulata
La domanda chiedeva chi garantisce il limite di tempo. Un servizio fermo non può rispondere, quindi la
garanzia non può stare solo nel servizio. Risposta del committente: è il client a non attendere oltre T.

## Note di progetto
- **Coda e tempo.** Il servizio non conosce il momento in cui una richiesta è entrata nella sua coda:
  misura il tempo dal momento in cui la serve. Con N ≤ 100 il calcolo dura microsecondi; una richiesta
  che attende in coda può però superare T per il client, che la abbandona (Q8).
- **Niente `discardMsg On`.** Scartare i messaggi non attesi eliminerebbe anche le richieste dei client
  arrivate durante un calcolo, che devono restare in coda (Q2). Le risposte interne vecchie si riconoscono dal numero K.
- **Deployment.** `Dockerfile` e `docker-compose.yml`: il core business (calcolo e risposta) in un
  contenitore; nessuna visualizzazione (Sprint2). CoAP usa UDP: la porta 8333 va pubblicata anche in UDP.
