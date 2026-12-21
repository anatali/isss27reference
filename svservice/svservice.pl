%====================================================================================
% svservice description   
%====================================================================================
system(svservice).   %%[Claude, Nov 2026] CONTEXT INFO
request( combina, combina(COEFF,VETTORI) ). %combinazione lineare c1 v1 + ... + ck vk
reply( rcombina, risposta(R) ). %%for combina | ok(V) | errore(M)
request( dipendenti, dipendenti(VETTORI) ). %i vettori sono linearmente dipendenti?
reply( rdipendenti, risposta(R) ). %%for dipendenti | ok(dipendenti(COEFF)) con c1 v1 + ... = 0, oppure ok(indipendenti) | errore(M)
request( appartiene, appartiene(V,VETTORI) ). %V sta nello span dei vettori?
reply( rappartiene, risposta(R) ). %%for appartiene | ok(si(COEFF)) con c1 v1 + ... = V, oppure ok(no) | errore(M)
request( base, base(VETTORI) ). %una base dello span, scelta tra i vettori dati
reply( rbase, risposta(R) ). %%for base | ok(base(VETTORI)) | errore(M)
request( dimensione, dimensione(VETTORI) ). %dimensione dello span
reply( rdimensione, risposta(R) ). %%for dimensione | ok(N) | errore(M)
request( coordinate, coordinate(V,BASE) ). %coordinate di V nella base (anche di un sottospazio)
reply( rcoordinate, risposta(R) ). %%for coordinate | ok(COEFF) | errore(M)
request( cambiobase, cambiobase(DA,A) ). %matrice M (per righe) con coord_A(v) = M coord_DA(v)
reply( rcambiobase, risposta(R) ). %%for cambiobase | ok(matrice(RIGHE)) | errore(M)
request( operazioni, operazioni(X) ). %il contratto: dominio e operazioni offerte
reply( roperazioni, risposta(R) ). %%for operazioni | ok(operazioni(dominio(NOME,FUNTORE,DIM),LISTA)) | errore(M)
%%--- CONTEXT INFO: msgdoc/2 replyfor/2 internalmsg/1
msgdoc( combina, 'combinazione lineare c1 v1 + ... + ck vk' ).
replyfor( rcombina, combina ).
msgdoc( rcombina, 'ok(V) | errore(M)' ).
msgdoc( dipendenti, 'i vettori sono linearmente dipendenti?' ).
replyfor( rdipendenti, dipendenti ).
msgdoc( rdipendenti, 'ok(dipendenti(COEFF)) con c1 v1 + ... = 0, oppure ok(indipendenti) | errore(M)' ).
msgdoc( appartiene, 'V sta nello span dei vettori?' ).
replyfor( rappartiene, appartiene ).
msgdoc( rappartiene, 'ok(si(COEFF)) con c1 v1 + ... = V, oppure ok(no) | errore(M)' ).
msgdoc( base, 'una base dello span, scelta tra i vettori dati' ).
replyfor( rbase, base ).
msgdoc( rbase, 'ok(base(VETTORI)) | errore(M)' ).
msgdoc( dimensione, 'dimensione dello span' ).
replyfor( rdimensione, dimensione ).
msgdoc( rdimensione, 'ok(N) | errore(M)' ).
msgdoc( coordinate, 'coordinate di V nella base (anche di un sottospazio)' ).
replyfor( rcoordinate, coordinate ).
msgdoc( rcoordinate, 'ok(COEFF) | errore(M)' ).
msgdoc( cambiobase, 'matrice M (per righe) con coord_A(v) = M coord_DA(v)' ).
replyfor( rcambiobase, cambiobase ).
msgdoc( rcambiobase, 'ok(matrice(RIGHE)) | errore(M)' ).
msgdoc( operazioni, 'il contratto: dominio e operazioni offerte' ).
replyfor( roperazioni, operazioni ).
msgdoc( roperazioni, 'ok(operazioni(dominio(NOME,FUNTORE,DIM),LISTA)) | errore(M)' ).
%====================================================================================
context(ctxsvservice, "localhost",  "TCP", "8130").
 qactor( vspacer2, ctxsvservice, "it.unibo.vspacer2.Vspacer2").
 static(vspacer2).
  qactor( vspacemat2, ctxsvservice, "it.unibo.vspacemat2.Vspacemat2").
 static(vspacemat2).
  qactor( vspacepoli3, ctxsvservice, "it.unibo.vspacepoli3.Vspacepoli3").
 static(vspacepoli3).
