%====================================================================================
% es04system description   
%====================================================================================
system(es04system).   %%[Claude, Nov 2026] CONTEXT INFO
request( gettemp, gettemp(U) ). %temperatura corrente della stanza nell'unita' U: celsius | fahrenheit | kelvin
msgcheck( gettemp, gettemp(U) ) :- unita(U).
reply( temp, temp(T,U) ). %%for gettemp | T: valore della temperatura nell'unita' U
request( gettempmax, gettempmax(U) ). %massima temperatura misurata dall'avvio, nell'unita' U
msgcheck( gettempmax, gettempmax(U) ) :- unita(U).
reply( tempmax, tempmax(T,U,N) ). %%for gettempmax | T: la massima fra le N misure fatte dall'avvio, nell'unita' U
dispatch( measured, measured(C) ). %una misura, in gradi Celsius (roomtemp -> tempmax)
request( convert, convert(C,U) ). %esprimi C gradi Celsius nell'unita' U (-> converter)
reply( converted, converted(V,U) ). %%for convert | V: il valore nell'unita' U
%%--- CHECK RULES: predicati di supporto per le clausole where (solo per il motore di MsgCheck)
%%| 	unita(U) :- atom(U), member(U, [celsius, fahrenheit, kelvin]).    %atom(U): una variabile NON e' un'unita'
%%--- CONTEXT INFO: msgdoc/2 replyfor/2 internalmsg/1
msgdoc( gettemp, 'temperatura corrente della stanza nell`unita` U: celsius | fahrenheit | kelvin' ).
replyfor( temp, gettemp ).
msgdoc( temp, 'T: valore della temperatura nell`unita` U' ).
msgdoc( gettempmax, 'massima temperatura misurata dall`avvio, nell`unita` U' ).
replyfor( tempmax, gettempmax ).
msgdoc( tempmax, 'T: la massima fra le N misure fatte dall`avvio, nell`unita` U' ).
internalmsg( measured ).
msgdoc( measured, 'una misura, in gradi Celsius (roomtemp -> tempmax)' ).
internalmsg( convert ).
msgdoc( convert, 'esprimi C gradi Celsius nell`unita` U (-> converter)' ).
replyfor( converted, convert ).
msgdoc( converted, 'V: il valore nell`unita` U' ).
%====================================================================================
context(ctxes04, "localhost",  "TCP", "8050").
 qactor( converter, ctxes04, "es04system.actors.Converter").
 static(converter).
hidden(converter).
  qactor( tempmax, ctxes04, "it.unibo.tempmax.Tempmax").
 static(tempmax).
hidden(tempmax).
  qactor( roomtemp, ctxes04, "it.unibo.roomtemp.Roomtemp").
 static(roomtemp).
contentcheck.   %%[Claude, Dec 2026] CONTENT CHECK (System -check)
