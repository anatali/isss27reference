package callers;

import unibo.basicomm23.interfaces.IApplMessage;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.utils.CommUtils;
import unibo.basicomm23.utils.ConnectionFactory;

/*
 * CallerVspace - interroga i tre servizi vspace del modello src/svservice.qak (sprint 1)
 *
 * Ogni richiesta e' un termine Prolog con vettori codificati come
 *     vec([3,1])   mat([[1,2],[3,4]])   poli([1,0,2])      e razionali  3  -2  q(1,3)
 * e la risposta e'  risposta(ok(R))  oppure  risposta(errore('motivo')).
 *
 * Esecuzione (servizio attivo con gradlew run, o con il main del contesto):
 *     java callers.CallerVspace                                       la sequenza di esempio
 *     java callers.CallerVspace vspacer2 "dimensione([vec([1,2]),vec([2,4])])"    una richiesta
 */
public class CallerVspace {
    private static final String NAME = "callervspace";

    private final Interaction conn;

    public CallerVspace(String host, String port) throws Exception {
        conn = ConnectionFactory.createClientSupport(ProtocolType.tcp, host, port);
        if (conn == null) throw new IllegalStateException("connessione non riuscita (servizio attivo su " + host + ":" + port + "?)");
    }

    /** invia la richiesta (il funtore del contenuto e' anche l'id del messaggio) e restituisce il contenuto della risposta */
    public String chiedi(String attore, String contenuto) throws Exception {
        String id = contenuto.substring(0, contenuto.indexOf('(')).trim();
        IApplMessage req = CommUtils.buildRequest(NAME, id, contenuto, attore);
        CommUtils.outcyan(NAME + " -> " + req);
        IApplMessage answer = conn.request(req);
        return answer.msgContent();
    }

    private void mostra(String attore, String contenuto) throws Exception {
        CommUtils.outblue(attore + " <- " + contenuto);
        String r = chiedi(attore, contenuto);
        if (r.contains("errore(")) CommUtils.outred("   -> " + r); else CommUtils.outgreen("   -> " + r);
    }

    public void esempi() throws Exception {
        //il contratto
        mostra("vspacer2", "operazioni(x)");
        //combinazione lineare e coordinate nella base non ortogonale e1 = (1,0), e2 = (1,1)
        mostra("vspacer2", "combina([2,1],[vec([1,0]),vec([1,1])])");
        mostra("vspacer2", "coordinate(vec([3,1]),[vec([1,0]),vec([1,1])])");
        //dipendenza: il servizio restituisce una relazione che la dimostra
        mostra("vspacer2", "dipendenti([vec([1,2]),vec([2,4]),vec([0,1])])");
        //le matrici simmetriche: un sottospazio di dimensione 3
        mostra("vspacemat2", "dimensione([mat([[1,0],[0,0]]),mat([[0,1],[1,0]]),mat([[0,0],[0,1]]),mat([[2,5],[5,-3]])])");
        mostra("vspacemat2", "appartiene(mat([[0,1],[0,0]]),[mat([[1,0],[0,0]]),mat([[0,1],[1,0]]),mat([[0,0],[0,1]])])");
        //polinomi: base estratta e cambio di base dalle potenze di (1+x) ai monomi (Tartaglia)
        mostra("vspacepoli3", "base([poli([1,1]),poli([0,1,1]),poli([1,2,1])])");
        mostra("vspacepoli3", "cambiobase([poli([1]),poli([1,1]),poli([1,2,1]),poli([1,3,3,1])],[poli([1]),poli([0,1]),poli([0,0,1]),poli([0,0,0,1])])");
        //un errore: non e' una base
        mostra("vspacer2", "coordinate(vec([1,1]),[vec([1,0]),vec([2,0])])");
    }
    
    public void mostraOperazioni( String attore ) throws Exception {
		String r = chiedi(attore, "operazioni(x)");
		if (r.contains("errore(")) CommUtils.outred("   -> " + r); 
		else CommUtils.outblue("" + r);
	}
    public void mostraOperazioniDomini( ) throws Exception {
    	mostraOperazioni("vspacer2");
    	mostraOperazioni("vspacemat2");
    	mostraOperazioni("vspacepoli3");
    }

    public void vettoriDipendenti() throws Exception {
		//mostra("vspacer2", "dipendenti([vec([1,2]),vec([1,-1])])");  // ok(indipendenti)
		//mostra("vspacer2", "dipendenti([vec([1,2]),vec([2,4])])");   // ok(dipendenti([-2,1])
		mostra("vspacer2", "dipendenti([vec([1,2]),vec([q(10,5),q(8,2)])])");   // ok(dipendenti([-2,1])
	}
    
    public void close() throws Exception { conn.close(); }

    public static void main(String[] args) throws Exception {
        CallerVspace c = new CallerVspace("localhost", "8130");
        if (args.length == 2) c.mostra(args[0], args[1]);
        //else c.esempi();
        //c.mostraOperazioniDomini();
        else c.vettoriDipendenti();
        c.close();
    }
}
