%====================================================================================
% conwaylifeservice description   
%====================================================================================
system(conwaylifeservice).   %%[Claude, Nov 2026] CONTEXT INFO
dispatch( join, join(C) ). %un browser si collega; il primo diventa owner
dispatch( leave, leave(C) ). %un browser se ne va; se e' l'owner il gioco si ferma (D9)
dispatch( cell, cell(C,R,K) ). %inverte lo stato della cella (R,K), solo a gioco fermo (D14)
dispatch( start, start(C) ). %avvia o riprende dalla generazione corrente (D6)
dispatch( stop, stop(C) ). %ferma il gioco
dispatch( clear, clear(C) ). %pulisce la griglia, solo a gioco fermo (D7)
dispatch( exit, exit(C) ). %termina il servizio (D8)
dispatch( period, period(C,T) ). %millisecondi fra due generazioni (D4)
dispatch( clockon, clockon(T,E) ). %servizio -> orologio: un tick ogni T ms, epoca E
dispatch( clockoff, clockoff(E) ). %servizio -> orologio: fermati
dispatch( tick, tick(E) ). %orologio -> servizio: e' ora di una generazione
%%--- CONTEXT INFO: msgdoc/2 replyfor/2 internalmsg/1
msgdoc( join, 'un browser si collega; il primo diventa owner' ).
msgdoc( leave, 'un browser se ne va; se e` l`owner il gioco si ferma (D9)' ).
msgdoc( cell, 'inverte lo stato della cella (R,K), solo a gioco fermo (D14)' ).
msgdoc( start, 'avvia o riprende dalla generazione corrente (D6)' ).
msgdoc( stop, 'ferma il gioco' ).
msgdoc( clear, 'pulisce la griglia, solo a gioco fermo (D7)' ).
msgdoc( exit, 'termina il servizio (D8)' ).
msgdoc( period, 'millisecondi fra due generazioni (D4)' ).
internalmsg( clockon ).
msgdoc( clockon, 'servizio -> orologio: un tick ogni T ms, epoca E' ).
internalmsg( clockoff ).
msgdoc( clockoff, 'servizio -> orologio: fermati' ).
internalmsg( tick ).
msgdoc( tick, 'orologio -> servizio: e` ora di una generazione' ).
%====================================================================================
context(ctxconwaylife, "localhost",  "TCP", "8945").
 qactor( conwaylifeappl, ctxconwaylife, "it.unibo.conwaylifeappl.Conwaylifeappl").
 static(conwaylifeappl).
  qactor( lifeclock, ctxconwaylife, "it.unibo.lifeclock.Lifeclock").
 static(lifeclock).
hidden(lifeclock).
