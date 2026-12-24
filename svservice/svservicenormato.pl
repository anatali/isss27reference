%====================================================================================
% svservicenormato description   
%====================================================================================
system(svservicenormato).   %%[Claude, Nov 2026] CONTEXT INFO
request( norma, norma(V,TIPO) ). %la norma di V; TIPO = uno | due | inf | quadro
reply( rnorma, risposta(R) ). %%for norma | ok(VALORE) | errore(M); VALORE razionale oppure radq(Q)
request( assiominorma, assiominorma(TIPO) ). %positivita, omogeneita, disuguaglianza triangolare, su vettori casuali
reply( rassiominorma, risposta(R) ). %%for assiominorma | ok(assiomi(TIPO,[vale(A) | violato(A,'controesempio'), ...])) | errore(M)
request( distanza, distanza(U,V,TIPO) ). %||U - V||
reply( rdistanza, risposta(R) ). %%for distanza | ok(VALORE) | errore(M)
request( palla, palla(C,R,V,TIPO) ). %V sta nella palla chiusa di centro C e raggio R?
reply( rpalla, risposta(R) ). %%for palla | ok(dentro(D)) | ok(bordo(D)) | ok(fuori(D)) | errore(M); D = ||V - C||
request( parallelogramma, parallelogramma(U,V,TIPO) ). %vale ||U+V||^2 + ||U-V||^2 = 2||U||^2 + 2||V||^2 ?
reply( rparallelogramma, risposta(R) ). %%for parallelogramma | ok(vale(L)) | ok(nonvale(L,R)) | errore(M)
request( operazioni, operazioni(X) ). %il contratto: dominio, norme, operazioni locali e delegate
reply( roperazioni, risposta(R) ). %%for operazioni | ok(operazioni(...))
request( combina, combina(COEFF,VETTORI) ). %combinazione lineare (servizio vspace, svservice.qak)
reply( rcombina, risposta(R) ). %%for combina | ok(V) | errore(M)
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
msgdoc( operazioni, 'il contratto: dominio, norme, operazioni locali e delegate' ).
replyfor( roperazioni, operazioni ).
msgdoc( roperazioni, 'ok(operazioni(...))' ).
msgdoc( combina, 'combinazione lineare (servizio vspace, svservice.qak)' ).
replyfor( rcombina, combina ).
msgdoc( rcombina, 'ok(V) | errore(M)' ).
%====================================================================================
context(ctxsvservice, "127.0.0.1",  "TCP", "8130").
context(ctxsvnormato, "localhost",  "TCP", "8131").
 qactor( vspacer2, ctxsvservice, "external").
  qactor( normr2, ctxsvnormato, "it.unibo.normr2.Normr2").
 static(normr2).
