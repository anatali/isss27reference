%====================================================================================
% es02system description   
%====================================================================================
system(es02system).   %%[Claude, Nov 2026] CONTEXT INFO
request( gettemp, gettemp(U) ). %temperatura corrente della stanza nell'unita' U: celsius | fahrenheit | kelvin
msgcheck( gettemp, gettemp(U) ) :- unita(U).
reply( temp, temp(T,U) ). %%for gettemp | T: valore della temperatura nell'unita' U
%%--- CHECK RULES: predicati di supporto per le clausole where (solo per il motore di MsgCheck)
%%| 	%atom(U): una variabile NON e' un'unita'
%%| 	unita(U) :- atom(U), member(U, [celsius, fahrenheit, kelvin]).
%%--- CONTEXT INFO: msgdoc/2 replyfor/2 internalmsg/1
msgdoc( gettemp, 'temperatura corrente della stanza nell`unita` U: celsius | fahrenheit | kelvin' ).
replyfor( temp, gettemp ).
msgdoc( temp, 'T: valore della temperatura nell`unita` U' ).
%====================================================================================
context(ctxes02, "localhost",  "TCP", "8030").
 qactor( roomtemp, ctxes02, "it.unibo.roomtemp.Roomtemp").
 static(roomtemp).
contentcheck.   %%[Claude, Dec 2026] CONTENT CHECK (System -check)
