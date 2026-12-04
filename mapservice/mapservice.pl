%====================================================================================
% mapservice description   
%====================================================================================
system(mapservice).   %%[Claude, Nov 2026] CONTEXT INFO
request( evallogistic, args(R,X0,N) ). %parametri forniti a ogni richiesta (D4)
reply( logisticdone, done(V) ). %%for evallogistic | V = [x0,...,xN], 2 decimali (D2 a, D10, Q6)
reply( logisticfailed, failed(CAUSE) ). %%for evallogistic | CAUSE = malformed | wrongr | wrongx0 | wrongn (D7, D11, Q4)
request( calc, calc(R,X0,N,K) ). %interna: mapservice -> mapcalculator, K = numero della richiesta
reply( calcdone, calcdone(V,K) ).  %%for calc
%%--- CONTEXT INFO: msgdoc/2 replyfor/2 internalmsg/1
msgdoc( evallogistic, 'parametri forniti a ogni richiesta (D4)' ).
replyfor( logisticdone, evallogistic ).
msgdoc( logisticdone, 'V = [x0,...,xN], 2 decimali (D2 a, D10, Q6)' ).
replyfor( logisticfailed, evallogistic ).
msgdoc( logisticfailed, 'CAUSE = malformed | wrongr | wrongx0 | wrongn (D7, D11, Q4)' ).
msgdoc( calc, 'interna: mapservice -> mapcalculator, K = numero della richiesta' ).
replyfor( calcdone, calc ).
%====================================================================================
context(ctxmapservice, "localhost",  "TCP", "8333").
 qactor( mapservice, ctxmapservice, "it.unibo.mapservice.Mapservice").
 static(mapservice).
  qactor( mapcalculator, ctxmapservice, "it.unibo.mapcalculator.Mapcalculator").
 static(mapcalculator).
hidden(mapcalculator).
  qactor( clientsim, ctxmapservice, "it.unibo.clientsim.Clientsim").
 static(clientsim).
