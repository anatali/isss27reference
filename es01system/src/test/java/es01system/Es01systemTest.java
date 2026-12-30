package es01system;

import static org.junit.Assert.*;

import org.eclipse.californium.core.CoapClient;
import org.eclipse.californium.core.CoapResponse;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import unibo.basicomm23.coap.CoapConnection;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.utils.CommUtils;
import unibo.basicomm23.utils.ConnectionFactory;

/*
 * Es01systemTest - test derivati dal MODELLO (src/es01system.qak), non dal codice.
 *
 * Dal modello (automa a due stati, comandi turnon/turnoff, stato osservabile lamp(on)|lamp(off)):
 *   1. all'avvio la lampada e' spenta: lamp(off);
 *   2. turnon la accende, turnoff la spegne;
 *   3. un comando che arriva nello stato sbagliato non va perso: dopo turnon, turnon, turnoff
 *      la lampada e' ACCESA (il secondo turnon resta accantonato e viene elaborato dopo turnoff).
 * Un dispatch non ha risposta: l'effetto di un comando si verifica osservando lo stato
 * (GET CoAP della risorsa dell'attore). I comandi passano per TCP, con l'astrazione Interaction.
 * L'ordine dei test conta (lo stato e' quello lasciato dal test precedente): NAME_ASCENDING.
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class Es01systemTest {
    static final String HOST = "localhost";
    static final int    PORT = 8020;
    static final String NAME = "testes01system";
    static Interaction tcp;
    static CoapClient  coap;

    @BeforeClass
    public static void avviaSistema() throws Exception {
        if( ! portaAperta() ) {
            Thread t = new Thread( () -> it.unibo.ctxes01.MainCtxes01Kt.main() );
            t.setDaemon(true);
            t.start();
        }
        long fine = System.currentTimeMillis() + 15000;
        while( ! portaAperta() && System.currentTimeMillis() < fine ) Thread.sleep(200);
        assertTrue("il Context ctxes01 non e' attivo su " + PORT, portaAperta());
        tcp  = ConnectionFactory.createClientSupport(ProtocolType.tcp, HOST, "" + PORT);
        coap = ((CoapConnection) ConnectionFactory.createClientSupport(
                    ProtocolType.coap, HOST + ":" + PORT + "/ctxes01/lamp", "")).getClient();
        coap.setTimeout(3000L);
    }

    @AfterClass
    public static void chiudi() throws Exception {
        if( tcp != null ) tcp.close();
    }

    static boolean portaAperta() {
        try( java.net.Socket s = new java.net.Socket(HOST, PORT) ) { return true; } catch( Exception e ) { return false; }
    }

    static void comando(String id) throws Exception {
        tcp.forward( CommUtils.buildDispatch(NAME, id, id + "(1)", "lamp") );
    }

    static String stato() throws Exception {
        CoapResponse r = coap.get();
        return r == null ? null : r.getResponseText();
    }

    /* lo stato atteso entro un tempo massimo: i comandi sono asincroni */
    static void attendiStato(String atteso) throws Exception {
        long fine = System.currentTimeMillis() + 3000;
        String s = stato();
        while( ! atteso.equals(s) && System.currentTimeMillis() < fine ){ Thread.sleep(100); s = stato(); }
        assertEquals(atteso, s);
    }

    @Test
    public void t1_allAvvioSpenta() throws Exception {
        attendiStato("lamp(off)");
    }

    @Test
    public void t2_accendiSpegni() throws Exception {
        comando("turnon");
        attendiStato("lamp(on)");
        comando("turnoff");
        attendiStato("lamp(off)");
    }

    @Test
    public void t3_ilComandoNelloStatoSbagliatoNonVaPerso() throws Exception {
        comando("turnon");
        comando("turnon");     //a lampada accesa: accantonato
        comando("turnoff");
        Thread.sleep(500);     //tempo per elaborare i tre comandi
        attendiStato("lamp(on)");
    }
}
