%====================================================================================
% es01system description   
%====================================================================================
system(es01system).   %%[Claude, Nov 2026] CONTEXT INFO
dispatch( turnon, turnon(X) ). %accendi la lampada
dispatch( turnoff, turnoff(X) ). %spegni la lampada
%%--- CONTEXT INFO: msgdoc/2 replyfor/2 internalmsg/1
msgdoc( turnon, 'accendi la lampada' ).
msgdoc( turnoff, 'spegni la lampada' ).
%====================================================================================
context(ctxes01, "localhost",  "TCP", "8020").
 qactor( lamp, ctxes01, "it.unibo.lamp.Lamp").
 static(lamp).
