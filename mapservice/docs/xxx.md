# Requisiti — mapservice

> Documento riformulato a partire dal testo iniziale del committente (`#46`) e dalle decisioni / assunzioni emerse nelle issue `D1`–`D9` (`bozza-requisiti-1.md`).

## 1. Obiettivo e perimetro del sistema
Realizzare un microservizio denominato **`mapservice`** che calcoli e visualizzi il grafico della funzione iterativa nota come **mappa logistica** ($x_{n+1} = r \cdot x_n \cdot (1 - x_n)$), a supporto dell'analisi e della sperimentazione sul modello.

## 2. Requisiti funzionali riformulati
* **RF1 — Architettura a microservizio (rif. #48, D3):** Il sistema deve essere realizzato come componente di rete dispiegabile in modo indipendente, utilizzabile sia da altri programmi/servizi sia da utenti umani tramite browser.
* **RF2 — Parametri per richiesta (rif. #49, D4):** I parametri necessari al calcolo devono essere forniti esplicitamente a ogni singola richiesta, evitando parametri fissi cablati nel servizio.
* **RF3 — Generazione dei dati e visualizzazione lato client (rif. #55, D9 e #51, D5):** Il servizio genera i valori calcolati, mentre la visualizzazione del grafico avviene sul dispositivo del client (tramite browser), non sullo schermo della macchina che ospita il servizio.
* **RF4 — Modalità di calcolo del grafico (rif. #52, D6):** Il grafico viene prodotto a calcolo completato (opzione principale); resta possibile in futuro un aggiornamento incrementale o guidato (avvio/arresto).
* **RF5 — Contenuto della risposta (rif. #56, D2):** **Da definire** — non è ancora presente una risposta/decisione consolidata su cosa debba ricevere esattamente il chiamante nella risposta.

## 3. Requisiti non funzionali e vincoli
* **RNF1 — Gestione errori e tempi di risposta (rif. #54, D7):** Il servizio deve garantire sempre una singola risposta per ciascuna richiesta (anche in caso di richiesta errata o indisponibilità operativa del microservizio) ed entro un tempo massimo definito.

## 4. Tabella riepilogativa: decisioni, assunzioni e punti aperti

| ID | Issue | Stato punto | Decisione / Assunzione riformulata |
| :--- | :--- | :--- | :--- |
| D1 | #47 | **Assunzione di lavoro** (in attesa di risposta) | Grafico della serie temporale $x_n$ in funzione di $n$ (scelta come base più semplice per altre elaborazioni). |
| D2 | #56 | **Aperto / Nessuna risposta** | Contenuto esatto della risposta al chiamante ancora da specificare. |
| D3 | #48 | **Decisione** | Microservizio di rete dispiegabile indipendentemente, fruibile via browser o da altri programmi. |
| D4 | #49 | **Decisione** | Tutti i parametri vengono passati a ogni richiesta (non cablati come fissi). |
| D5 | #51 | **Decisione** | Il grafico è visualizzato sul dispositivo del client tramite browser. |
| D6 | #52 | **Decisione** | Calcolo completato prima della restituzione/visualizzazione del grafico; eventuale modalità incrementale lasciata aperta per il futuro. |
| D7 | #54 | **Decisione** | Una sola risposta per richiesta, entro un tempo massimo, anche in caso di errore o indisponibilità del servizio. |
| D8 | #53 | **Assunzione di lavoro** (in attesa di risposta) | Verifica di correttezza inizialmente ipotizzata tramite confronto con valori fissi, da approfondire dopo l'analisi del problema e il chiarimento con il committente. |
| D9 | #55 | **Decisione** | Il microservizio genera i valori; il client si occupa della visualizzazione del grafico. |