# Requisiti — mapservice

> Documento riformulato a partire dal testo iniziale del committente ([#46](https://github.com/anatali/isss27reference/issues/46)) e dalle decisioni / assunzioni emerse nelle issue `D1`–`D10` (`bozza-requisiti-4.md`).

## 1. Obiettivo e perimetro del sistema

Realizzare un microservizio denominato **`mapservice`** che calcoli e visualizzi il grafico della funzione iterativa nota come **mappa logistica** ($x_{n+1} = r \cdot x_n \cdot (1 - x_n)$).

## 2. Requisiti funzionali riformulati

* **RF1 — Architettura a microservizio (rif. [#48](https://github.com/anatali/isss27reference/issues/48), D3):** Il sistema deve essere realizzato come componente di rete dispiegabile in modo indipendente, utilizzabile sia da altri programmi/servizi sia da utenti umani tramite browser.

* **RF2 — Parametri per richiesta (rif. [#49](https://github.com/anatali/isss27reference/issues/49), D4):** I parametri necessari al calcolo devono essere forniti esplicitamente a ogni singola richiesta, evitando parametri fissi cablati nel servizio.

* **RF3 — Generazione dei valori e numero di campioni (rif. [#57](https://github.com/anatali/isss27reference/issues/57), D10 e [#55](https://github.com/anatali/isss27reference/issues/55), D9):** Il microservizio genera la sequenza dei valori calcolati. A fronte di un parametro $N$, il servizio restituisce **$N + 1$ valori** (includendo quindi il punto iniziale $x_0$), con il vincolo $N \le N_{\max}$ (valore di $N_{\max}$ ancora da definire).

* **RF4 — Contenuto della risposta (rif. [#56](https://github.com/anatali/isss27reference/issues/56), D2 — *Assunzione di lavoro*):** La risposta restituita dal servizio contiene direttamente i valori calcolati.

* **RF5 — Visualizzazione lato client (rif. [#55](https://github.com/anatali/isss27reference/issues/55), D9 e [#51](https://github.com/anatali/isss27reference/issues/51), D5):** Il microservizio non esegue rendering grafico locale; la visualizzazione del grafico avviene sul dispositivo del client (tramite browser) a partire dai valori ricevuti.

* **RF6 — Modalità di calcolo del grafico (rif. [#52](https://github.com/anatali/isss27reference/issues/52), D6):** Il grafico viene costruito a calcolo completato (opzione principale); resta aperta per sviluppi futuri la possibilità di aggiornamento incrementale o guidato (avvio/arresto).

* **RF7 — Tipologia di grafico (rif. [#47](https://github.com/anatali/isss27reference/issues/47), D1 — *Assunzione di lavoro in attesa di risposta*):** Il grafico di riferimento è la serie temporale di $x_n$ in funzione di $n$.

## 3. Requisiti non funzionali e vincoli

* **RNF1 — Gestione errori e tempi di risposta (rif. [#54](https://github.com/anatali/isss27reference/issues/54), D7):** Il servizio deve garantire sempre una singola risposta per ciascuna richiesta (anche in caso di richiesta errata o indisponibilità operativa del microservizio) ed entro un tempo massimo definito.

* **RNF2 — Criteri di correttezza (rif. [#53](https://github.com/anatali/isss27reference/issues/53), D8 — *Assunzione di lavoro in attesa di risposta*):** La verifica della correttezza dei risultati è inizialmente impostata tramite confronto con valori di riferimento fissi, in attesa di completare l'analisi del problema e chiarire il criterio definitivo con il committente.

## 4. Tabella riepilogativa: decisioni, assunzioni e punti aperti

| ID | Issue | Stato punto | Decisione / Assunzione riformulata |
| :--- | :--- | :--- | :--- |
| D1 | [#47](https://github.com/anatali/isss27reference/issues/47) | **Assunzione di lavoro** (in attesa di risposta) | Serie temporale $x_n$ in funzione di $n$ (scelta come base più semplice per altre elaborazioni). |
| D2 | [#56](https://github.com/anatali/isss27reference/issues/56) | **Assunzione di lavoro** | Il chiamante riceve direttamente i valori nella risposta. |
| D3 | [#48](https://github.com/anatali/isss27reference/issues/48) | **Decisione** | Microservizio di rete dispiegabile indipendentemente, fruibile via browser o da altri programmi. |
| D4 | [#49](https://github.com/anatali/isss27reference/issues/49) | **Decisione** | Tutti i parametri vengono passati a ogni richiesta (non cablati come fissi). |
| D5 | [#51](https://github.com/anatali/isss27reference/issues/51) | **Decisione** | Il grafico è visualizzato sul dispositivo del client tramite browser. |
| D6 | [#52](https://github.com/anatali/isss27reference/issues/52) | **Decisione** | Calcolo completato prima della restituzione/visualizzazione; eventuale modalità incrementale lasciata possibile. |
| D7 | [#54](https://github.com/anatali/isss27reference/issues/54) | **Decisione** | Una sola risposta per richiesta, entro un tempo massimo, anche in caso di errore o malfunzionamento. |
| D8 | [#53](https://github.com/anatali/isss27reference/issues/53) | **Assunzione di lavoro** (in attesa di risposta) | Verifica di correttezza ipotizzata tramite confronto con valori fissi, da rivedere dopo l'analisi del problema con il committente. |
| D9 | [#55](https://github.com/anatali/isss27reference/issues/55) | **Decisione** | Il servizio genera solo i valori; il client fornisce lo strumento per visualizzare il grafico. |
| D10 | [#57](https://github.com/anatali/isss27reference/issues/57) | **Decisione** (con parametro da fissare) | Restituzione di $N + 1$ valori (incluso $x_0$), con $N \le N_{\max}$ ($N_{\max}$ da definire). |