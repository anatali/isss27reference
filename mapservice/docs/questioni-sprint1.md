# Questioni dell'analisi del problema — Sprint1

> Goal dello Sprint1: RF1–RF4 e RNF1 (`docs/requisiti.md`).
> Le questioni sono scritte in linguaggio **neutro**: non presuppongono una tecnologia.
> Ognuna indica il requisito da cui nasce e a chi spetta la risposta: al **committente** (diventa una issue D con il template) o al **gruppo** (si decide nell'analisi del problema, con una motivazione).

| Q | Requisito | Questione | Risponde |
| :--- | :--- | :--- | :--- |
| Q1 | RF1 | Come raggiunge il servizio un programma, e come una persona con un browser? Un solo punto di accesso per entrambi o due distinti? | gruppo (proposta), committente (conferma) |
| Q2 | RF1 | Possono arrivare richieste contemporanee da client diversi? Vanno servite in parallelo o una alla volta? C'è un limite al numero di client? | committente |
| Q3 | RF1 | Come conosce un client l'indirizzo del servizio: fisso, configurabile, scoperto a tempo di esecuzione? | gruppo |
| Q4 | RF2, D11 | Una richiesta malformata (testo non numerico, parametri mancanti) e una richiesta con parametri fuori intervallo devono produrre lo stesso esito di fallimento o cause distinte? | committente |
| Q5 | RF3, D10 | Quanto vale N_max? Dipende dal dominio (quanti passi servono per riconoscere un regime: vicino a r = 3 la convergenza è lentissima) e dal sistema (dimensione della risposta, T_max). | committente, su proposta del gruppo |
| Q6 | RF3, RF4 | Con quale precisione viaggiano i valori? Il client deve poter ricostruire esattamente i valori calcolati, o bastano le cifre utili per disegnare? | committente |
| Q7 | RF4, D2 | Una sola risposta contiene tutti gli N_max + 1 valori: esiste un limite alla dimensione di un messaggio, e che cosa accade se lo si supera? | gruppo |
| Q8 | RNF1, D7 | Un servizio non raggiungibile non può rispondere: «una risposta entro T_max» è un obbligo del servizio quando è attivo e, insieme, un obbligo del client di non attendere oltre T_max? | committente |
| Q9 | RNF1, D7 | Se calcolo e invio richiedono più di T_max, il servizio deve interrompersi e rispondere con un fallimento, o è il client a ignorare la risposta tardiva? | committente |
| Q10 | RNF1, D7 | «Una e una sola risposta»: se un client ripete la richiesta dopo un timeout può ricevere due risposte (la tardiva e la nuova). Come le distingue? | gruppo |

## Domande dello Sprint0 ancora aperte (milestone Sprint1)

| D | Issue | Stato | Che cosa manca |
| :--- | :--- | :--- | :--- |
| D1 | [#47](https://github.com/anatali/isss27reference/issues/47) | assunzione | conferma della serie temporale; l'analisi del dominio offre i grafici (b), (c) come strumenti per spiegare i regimi |
| D2 | [#56](https://github.com/anatali/isss27reference/issues/56) | assunzione | conferma di (a); legata a Q6, Q7 |
| D7 | [#54](https://github.com/anatali/isss27reference/issues/54) | decisa nel principio | valore di T_max; Q8–Q10 |
| D8 | [#53](https://github.com/anatali/isss27reference/issues/53) | assunzione | criterio di correttezza: da riproporre con gli scenari S3–S10 |
| D10 | [#57](https://github.com/anatali/isss27reference/issues/57) | decisa nel principio | valore di N_max; Q5 |
