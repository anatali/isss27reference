# Questioni della visualizzazione — Sprint2

> Goal dello Sprint2: RF5, RF6, RF7 (`docs/requisiti.md`); vincolano la pagina anche RF3 (x0 visibile) e RNF1 (il client non attende oltre T_max, Q8).
> Il modello qak dello Sprint1 (`src/mapservice_project.qak`) **non cambia**: la pagina `src/main/resources/qakpages/mapservicegui.html` è un client, servito dal Context sulla porta 8333.
> Le questioni sono scritte in linguaggio neutro. Quelle che spettano al committente diventano issue D con il template; quelle del gruppo si decidono qui, con una motivazione.

| Q | Da | Questione | Risponde | Proposta | Nella pagina |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Q11 | RF5, Q1 | La pagina arriva al browser dallo stesso punto di accesso del servizio o da un server distinto? | gruppo | stesso punto (porta 8333): un contenitore, una porta | servita da QakHttp (`qakpages`) |
| Q12 | RF7, RF2a | Scala verticale fissa, [0, 1], o adattata ai valori ricevuti? | committente | fissa: i regimi si confrontano | `drawgraph(..., { ymin: 0, ymax: 1 })` |
| Q13 | RF7 | I valori x_n sono punti isolati: li si unisce con una linea, li si mostra come punti, o entrambe le cose? | committente | punti e linea sottile | `drawgraph` (punti se ≤ 60) |
| Q14 | Q4 | Un fallimento si mostra con la causa tecnica o con un messaggio per una persona? | committente | messaggio e causa | `explainCause` |
| Q15 | D9 | Il disegno può usare librerie scaricate da Internet, o la pagina deve funzionare senza? | committente | senza: canvas HTML5 | nessuna dipendenza esterna |
| Q16 | RNF1, Q8 | Quanto attende la pagina, e che cosa mostra se la risposta non arriva? | committente | T_max; «nessuna risposta entro T_max» | timer in `send()` |
| Q17 | Q2 | Si può inviare una nuova richiesta mentre la precedente attende la risposta? | gruppo | no: «Invia» disabilitato in attesa | `setState` |
| Q18 | RF2a, Q4 | La pagina controlla i parametri prima di inviarli, o lascia ogni controllo al servizio? | gruppo | al servizio, unica autorità sulle regole (D10, D11) | solo conversione della virgola |
| Q19 | Q2 | Con più browser aperti, ciascuno vede solo le risposte alle proprie richieste? | gruppo | sì (la reply torna sulla stessa WebSocket): da verificare con due browser | — |

## Domande dello Sprint0 ancora aperte (milestone Sprint2)

| D | Issue | Stato | Che cosa manca |
| :--- | :--- | :--- | :--- |
| D1 | [#47](https://github.com/anatali/isss27reference/issues/47) | assunzione | conferma della serie temporale, guardando la pagina |

## Correzioni alla pagina (prima versione)

Il test con l'oracolo del dominio (r = 3.2, x0 = 0.7, N = 100: periodo 2 con valori 0.7995 e 0.5130) ha mostrato 99 punti invece di 101, da n = 2.

| Difetto | Effetto | Correzione |
| :--- | :--- | :--- |
| split del contenuto di `done([...])` senza togliere le parentesi quadre | persi x0 e xN | `parseValues` |
| ascisse `i + 1` | asse spostato di 1 | ascisse n = 0 … N |
| `data.includes("logisticdone")` | un'osservazione può essere presa per una risposta | decisione su `msg.id` (`parseMsg`) |
| `if (!match) a; b;` senza graffe | eccezione con un messaggio non riconosciuto | `parseMsg` restituisce `null` |
| fallimento mostrato con `setStatus(..., true)` | errore in verde | `setStatus(..., false)` |
| nessun timer; «Invia» sempre attivo | attesa senza limite | automa `disconnected / ready / waiting` (Q16, Q17) |
| commento iniziale su firstprj27, porta 8120 | la pagina si descrive male | commento riscritto |
| `DEFAULTS.x0 = "0,7"` | incoerente con il campo | `"0.7"` |

La versione originale è in `_to_delete/mapservicegui_orig.html`.

## Prove delle funzioni pure

Le funzioni `parseNumberText`, `prologNumber`, `buildRequest`, `parseMsg`, `parseValues`, `parseCause`, `explainCause` non usano DOM né rete: si provano nella console del browser o con Node.

| Chiamata | Risultato atteso |
| :--- | :--- |
| `parseValues("done([0.7,0.8])")` | `[0.7, 0.8]` |
| `parseCause("failed(wrongr)")` | `"wrongr"` |
| `prologNumber(1e-7)` | `"0.0000001"` |
| `parseNumberText("0,7")` | `0.7` |
| `parseNumberText("abc")` | `null` (il servizio risponde `failed(malformed)`) |
