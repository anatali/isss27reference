package callers;

import unibo.basicomm23.interfaces.IApplMessage;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.utils.CommUtils;
import unibo.basicomm23.utils.ConnectionFactory;

/*
 * CallerNormato - interroga il servizio normato normr2 (modello src/svservice.qak, contesto ctxsvservice, porta 8130)
 *
 * A normr2 si possono inviare:
 *   - le richieste del contratto normato: norma, assiominorma, operazioni, distanza, palla, parallelogramma
 *     (le ultime tre usano vspacer2: normr2 gli chiede somme e differenze);
 *   - le richieste dello sprint 1 (combina, base, coordinate, ...): normr2 le inoltra a vspacer2
 *     (primitiva delegate) e la risposta arriva da vspacer2.
 *
 * Esecuzione:
 *     java callers.CallerNormato                                               la sequenza di esempio
 *     java callers.CallerNormato "distanza(vec([4,6]),vec([1,2]),due)"         una richiesta
 */
public class CallerNormato {
    private static final String NAME = "callernormato";
    private final Interaction conn;

    public CallerNormato(String host, String port) throws Exception {
        conn = ConnectionFactory.createClientSupport(ProtocolType.tcp, host, port);
        if (conn == null) throw new IllegalStateException("connessione non riuscita (servizio attivo su " + host + ":" + port + "?)");
    }

    /** il funtore del contenuto e' anche l'id della richiesta */
    public String chiedi(String contenuto) throws Exception {
        String id = contenuto.substring(0, contenuto.indexOf('(')).trim();
        IApplMessage answer = conn.request(CommUtils.buildRequest(NAME, id, contenuto, "normr2"));
        return answer.msgContent();
    }

    private void mostra(String contenuto) throws Exception {
        CommUtils.outblue("normr2 <- " + contenuto);
        String r = chiedi(contenuto);
        if (r.contains("errore(") || r.contains("violato(")) CommUtils.outred("   -> " + r); else CommUtils.outgreen("   -> " + r);
    }

    public void esempi() throws Exception {
        //locali: solo normr2
        mostra("operazioni(x)");
        mostra("norma(vec([3,-4]),uno)");
        mostra("norma(vec([3,-4]),due)");
        mostra("norma(vec([3,-4]),inf)");
        mostra("norma(vec([1,1]),due)");
        mostra("assiominorma(due)");
        mostra("assiominorma(quadro)");
        //usano vspacer2: normr2 gli chiede la differenza (o la somma), poi misura
        mostra("distanza(vec([4,6]),vec([1,2]),due)");
        mostra("palla(vec([0,0]),1,vec([1,1]),due)");
        mostra("palla(vec([0,0]),1,vec([1,1]),inf)");
        mostra("palla(vec([0,0]),1,vec([1,1]),uno)");
        mostra("parallelogramma(vec([1,0]),vec([0,1]),due)");
        mostra("parallelogramma(vec([1,0]),vec([0,1]),uno)");
        //sprint 1, inviate a normr2: inoltrate a vspacer2, che risponde
        mostra("combina([1,-1],[vec([4,6]),vec([1,2])])");
        mostra("coordinate(vec([3,1]),[vec([1,0]),vec([1,1])])");
        mostra("base([vec([1,2]),vec([2,4]),vec([0,1])])");
    }

    public void close() throws Exception { conn.close(); }

    public static void main(String[] args) throws Exception {
        CallerNormato c = new CallerNormato("localhost", "8130");
        if (args.length == 1) c.mostra(args[0]); else c.esempi();
        c.close();
    }
}
