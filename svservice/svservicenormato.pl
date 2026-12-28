%====================================================================================
% svservicenormato description   
%====================================================================================
system(svservicenormato).   %%[Claude, Nov 2026] CONTEXT INFO
request( norma, norma(V,TIPO) ). %la norma di V; TIPO = uno | due | inf | quadro
msgcheck( norma, norma(V,TIPO) ) :- vettore(V), tiponorma(TIPO).
reply( rnorma, risposta(R) ). %%for norma | ok(VALORE) | errore(M); VALORE razionale oppure radq(Q)
request( assiominorma, assiominorma(TIPO) ). %positivita, omogeneita, disuguaglianza triangolare, su vettori casuali
msgcheck( assiominorma, assiominorma(TIPO) ) :- tiponorma(TIPO).
reply( rassiominorma, risposta(R) ). %%for assiominorma | ok(assiomi(TIPO,[vale(A) | violato(A,'controesempio'), ...])) | errore(M)
request( distanza, distanza(U,V,TIPO) ). %||U - V||
msgcheck( distanza, distanza(U,V,TIPO) ) :- vettore(U), vettore(V), tiponorma(TIPO).
reply( rdistanza, risposta(R) ). %%for distanza | ok(VALORE) | errore(M)
request( palla, palla(C,R,V,TIPO) ). %V sta nella palla chiusa di centro C e raggio R?
msgcheck( palla, palla(C,R,V,TIPO) ) :- vettore(C), nonnegativo(R), vettore(V), tiponorma(TIPO).
reply( rpalla, risposta(R) ). %%for palla | ok(dentro(D)) | ok(bordo(D)) | ok(fuori(D)) | errore(M); D = ||V - C||
request( parallelogramma, parallelogramma(U,V,TIPO) ). %vale ||U+V||^2 + ||U-V||^2 = 2||U||^2 + 2||V||^2 ?
msgcheck( parallelogramma, parallelogramma(U,V,TIPO) ) :- vettore(U), vettore(V), tiponorma(TIPO).
reply( rparallelogramma, risposta(R) ). %%for parallelogramma | ok(vale(L)) | ok(nonvale(L,R)) | errore(M)
request( operazioni, operazioni(X) ). %il contratto: dominio, norme, operazioni locali e che usano vspacer2
reply( roperazioni, risposta(R) ). %%for operazioni | ok(operazioni(...))
request( combina, combina(COEFF,VETTORI) ). %combinazione lineare (servizio vspace, svservice.qak)
reply( rcombina, risposta(R) ). %%for combina | ok(V) | errore(M)
%%--- CHECK RULES: predicati di supporto per le clausole where (solo per il motore di MsgCheck)
%%| 	razionale(X)      :- integer(X).
%%| 	razionale(q(N,D)) :- integer(N), integer(D), D =\= 0.
%%| 	nonnegativo(X)      :- integer(X), X >= 0.
%%| 	nonnegativo(q(N,D)) :- razionale(q(N,D)), P is N*D, P >= 0.   % NB tuProlog 2p301 non accetta  N*D >= 0
%%| 	vettore(vec([X,Y])) :- razionale(X), razionale(Y).
%%| 	tiponorma(T)        :- member(T, [uno,due,inf,quadro]).
%%--- CONTEXT INFO: msgdoc/2 replyfor/2 internalmsg/1
msgdoc( norma, 'la norma di V; TIPO = uno | due | inf | quadro' ).
replyfor( rnorma, norma ).
msgdoc( rnorma, 'ok(VALORE) | errore(M); VALORE razionale oppure radq(Q)' ).
msgdoc( assiominorma, 'positivita, omogeneita, disuguaglianza triangolare, su vettori casuali' ).
replyfor( rassiominorma, assiominorma ).
msgdoc( rassiominorma, 'ok(assiomi(TIPO,[vale(A) | violato(A,`controesempio`), ...])) | errore(M)' ).
msgdoc( distanza, '||U - V||' ).
replyfor( rdistanza, distanza ).
msgdoc( rdistanza, 'ok(VALORE) | errore(M)' ).
msgdoc( palla, 'V sta nella palla chiusa di centro C e raggio R?' ).
replyfor( rpalla, palla ).
msgdoc( rpalla, 'ok(dentro(D)) | ok(bordo(D)) | ok(fuori(D)) | errore(M); D = ||V - C||' ).
msgdoc( parallelogramma, 'vale ||U+V||^2 + ||U-V||^2 = 2||U||^2 + 2||V||^2 ?' ).
replyfor( rparallelogramma, parallelogramma ).
msgdoc( rparallelogramma, 'ok(vale(L)) | ok(nonvale(L,R)) | errore(M)' ).
msgdoc( operazioni, 'il contratto: dominio, norme, operazioni locali e che usano vspacer2' ).
replyfor( roperazioni, operazioni ).
msgdoc( roperazioni, 'ok(operazioni(...))' ).
msgdoc( combina, 'combinazione lineare (servizio vspace, svservice.qak)' ).
replyfor( rcombina, combina ).
msgdoc( rcombina, 'ok(V) | errore(M)' ).
msgdoc( requestfailed, 'la request REQID e` stata rifiutata dal Context del destinatario' ).
%====================================================================================
context(ctxsvservice, "127.0.0.1",  "TCP", "8130").
context(ctxsvnormato, "localhost",  "TCP", "8131").
 qactor( vspacer2, ctxsvservice, "external").
  qactor( normr2, ctxsvnormato, "it.unibo.normr2.Normr2").
 static(normr2).
contentcheck.   %%[Claude, Dec 2026] CONTENT CHECK (System -check)
