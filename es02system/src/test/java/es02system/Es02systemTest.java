package es02system;

import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import alice.tuprolog.Struct;
import alice.tuprolog.Term;
import unibo.basicomm23.interfaces.IApplMessage;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.utils.CommUtils;
import unibo.basicomm23.utils.ConnectionFactory;

/*
 * Es02systemTest - test derivati dal MODELLO (src/es02system.qak), non dal codice.
 *
 * Dal modello (Request gettemp : gettemp(U) where "unita(U)", Reply temp : temp(T,U) for gettemp;
 * System -check; l'attore serve una richiesta alla volta e impiega circa 300 ms per ogni lettura):
 *   1. a gettemp(U) risponde temp(T,U), con T un numero nell'unita' U richiesta;
 *   2. con N clienti contemporanei, ciascuno riceve UNA risposta, indirizzata a lui
 *      (destinatario della reply = mittente della request);
 *   3. la risposta e' quella misurata per lui: il registro logs/app_es02system.log riporta,
 *      per ogni cliente, lo stesso valore che il cliente ha ricevuto;
 *   4. le richieste sono servite una alla volta: con N clienti l'ultima risposta arriva dopo
 *      circa N letture (N * 300 ms), non dopo una sola;
 *   5. una domanda che non rispetta il contratto (unita' sconosciuta, forma diversa, variabile)
 *      riceve dal Context la risposta requestfailed(gettemp,CAUSA), senza arrivare all'attore.
 * Ogni cliente usa una propria connessione TCP (Interaction.request).
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class Es02systemTest {
    static final String HOST   = "localhost";
    static final int    PORT   = 8030;
    static final int    N      = 5;
    static final int    LETTURA = 300;          //ms: delay 300 nello stato measure
    static final String LOG    = "logs/app_es02system.log";

    @BeforeClass
    public static void avviaSistema() throws Exception {
        if( ! portaAperta() ) {
            Thread t = new Thread( () -> it.unibo.ctxes02.MainCtxes02Kt.main() );
            t.setDaemon(true);
            t.start();
        }
        long fine = System.currentTimeMillis() + 15000;
        while( ! portaAperta() && System.currentTimeMillis() < fine ) Thread.sleep(200);
        assertTrue("il Context ctxes02 non e' attivo su " + PORT, portaAperta());
        Thread.sleep(500);   //s0 svuota il registro: le righe dei test vengono dopo
    }

    static boolean portaAperta() {
        try( java.net.Socket s = new java.net.Socket(HOST, PORT) ) { return true; } catch( Exception e ) { return false; }
    }

    /* una richiesta gettemp da parte di 'cliente', con una connessione propria */
    static IApplMessage chiedi(String cliente, String contenuto) throws Exception {
        Interaction conn = ConnectionFactory.createClientSupport(ProtocolType.tcp, HOST, "" + PORT);
        try {
            return conn.request( CommUtils.buildRequest(cliente, "gettemp", contenuto, "roomtemp"), 5000 );
        } finally { conn.close(); }
    }

    static final String[] UNITA = { "celsius", "fahrenheit", "kelvin" };

    /* temp(T,U): controlla l'unita' e restituisce T */
    static double valore(IApplMessage reply, String unita) {
        Struct t = (Struct) Term.createTerm(reply.msgContent());
        assertEquals("temp", t.getName());
        assertEquals(unita, t.getArg(1).toString());
        return Double.parseDouble( t.getArg(0).toString() );
    }

    @Test
    public void t1_unaRichiestaUnaRisposta() throws Exception {
        //intervalli della temperatura simulata (18.5..21.5 gradi Celsius) nelle tre unita'
        double[][] intervallo = { {18, 22}, {64, 72}, {291, 295} };
        for( int k = 0; k < UNITA.length; k++ ){
            IApplMessage r = chiedi("clientet1", "gettemp(" + UNITA[k] + ")");
            assertNotNull(r);
            assertEquals("temp", r.msgId());
            double v = valore(r, UNITA[k]);
            assertTrue(UNITA[k] + ": fuori dall'intervallo simulato: " + v, v >= intervallo[k][0] && v <= intervallo[k][1]);
        }
    }

    @Test
    public void t2_piuClientiAciascunoLaSua() throws Exception {
        ExecutorService ex = Executors.newFixedThreadPool(N);
        List<Future<IApplMessage>> futuri = new ArrayList<>();
        long inizio = System.currentTimeMillis();
        for( int i = 1; i <= N; i++ ){
            final String cliente = "cliente" + i;
            final String unita   = UNITA[i % UNITA.length];
            futuri.add( ex.submit( (Callable<IApplMessage>) () -> chiedi(cliente, "gettemp(" + unita + ")") ) );
        }
        List<IApplMessage> risposte = new ArrayList<>();
        for( Future<IApplMessage> f : futuri ) risposte.add( f.get() );
        long durata = System.currentTimeMillis() - inizio;
        ex.shutdown();

        //2. una risposta per cliente, indirizzata a lui
        for( int i = 1; i <= N; i++ ){
            IApplMessage r = risposte.get(i-1);
            assertNotNull("nessuna risposta per cliente" + i, r);
            assertEquals("cliente" + i, r.msgReceiver());
            valore(r, UNITA[i % UNITA.length]);   //l'unita' chiesta da quel cliente
        }

        //3. il valore ricevuto e' quello che il registro riporta per quel cliente
        Thread.sleep(200);
        List<String> righe = Files.readAllLines(Paths.get(LOG));
        for( int i = 1; i <= N; i++ ){
            String atteso = "gettemp(" + UNITA[i % UNITA.length] + ") da cliente" + i + " -> " + risposte.get(i-1).msgContent();
            assertTrue( "nel registro manca: " + atteso, righe.stream().anyMatch( l -> l.contains(atteso) ) );
        }

        //4. servite una alla volta: almeno N letture in sequenza
        assertTrue( "durata " + durata + " ms: le richieste non sembrano servite in sequenza",
                    durata >= (long)(N * LETTURA * 0.9) );
    }

    @Test
    public void t3_ilContrattoEVerificatoAlConfine() throws Exception {
        String[][] casi = {
            { "gettemp(rankine)", "badvalue" },     //unita' sconosciuta: where unita(U) fallisce
            { "gettemp(1)",       "badvalue" },     //un numero non e' un'unita'
            { "gettemp(U)",       "badvalue" },     //una variabile non e' un'unita' (atom(U) in CheckRules)
            { "gettemp(a,b)",     "badcontent" },   //non si unifica con gettemp(U)
            { "temperatura",      "badcontent" } }; //idem
        for( String[] c : casi ){
            IApplMessage r = chiedi("clientet3", c[0]);
            assertNotNull("nessuna risposta per " + c[0], r);
            assertEquals(c[0], "requestfailed", r.msgId());
            assertEquals(c[0], "ctxes02", r.msgSender());   //risponde il Context, non l'attore
            assertTrue(c[0] + " -> " + r.msgContent(), r.msgContent().startsWith("requestfailed(gettemp," + c[1] + "("));
        }
    }
}
