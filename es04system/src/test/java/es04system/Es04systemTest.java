package es04system;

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
 * ============================================================================
 * Es04systemTest - test derivati dal MODELLO (src/es04system.qak), non dal codice.
 * ----------------------------------------------------------------------------
 * I casi t1, t2, t3 sono QUELLI DI Es02systemTest, copiati senza modifiche: sono cambiati solo la porta
 * (8050), il nome del Context (ctxes04) e il nome del registro. E' la verifica della crescita monotona del
 * modello (scheda, sezione 8): l'interno del servizio e' stato ristrutturato (POJO, nanoservizi, delega),
 * ma da fuori il contratto di Es02 vale come prima. Si veda Es02systemTest per i loro commenti.
 *
 * I casi nuovi riguardano cio' che il modello aggiunge:
 *   4. a gettempmax(U) risponde tempmax(T,U,N): un massimo mai minore delle letture gia' ricevute, con
 *      N misure contate dall'avvio (che crescono, perche' roomtemp misura anche da se' ogni secondo), e
 *      coerente fra le unita'; la risposta arriva da tempmax, a cui roomtemp ha delegato la domanda;
 *      una domanda gettempmax fuori dal contratto e' rifiutata dal Context, come gettemp;
 *   5. i nanoservizi tempmax e converter sono hidden: una domanda rivolta direttamente a loro, da fuori,
 *      e' rifiutata dal Context come se il destinatario non esistesse (requestfailed(ID,unknowndest)).
 *
 * I POJO hanno test propri (PojoTest), che confrontano anche un TempMaxRecorder usato da piu' thread
 * con lo stesso oggetto posseduto da un attore (es04system.demo.ShareVsOwn).
 * ============================================================================
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class Es04systemTest {
    static final String HOST    = "localhost";
    static final int    PORT    = 8050;                      //porta del Context ctxes04 (dal modello)
    static final int    N       = 5;                         //clienti contemporanei in t2
    static final int    LETTURA = 300;                       //ms: delay 300 nello stato measure
    static final String LOG     = "logs/app_es04system.log"; //il registro (logback.xml), relativo alla cartella del progetto

    /*
     * Avvio del sistema, una volta sola.
     * Se il Context e' gia' attivo (ad esempio lanciato a mano con gradlew run) lo si usa com'e';
     * altrimenti lo si avvia in questa JVM, chiamando in un thread a parte il main generato dalla
     * factory (main non termina: il Context resta in esecuzione). Il thread e' daemon, cosi' non
     * impedisce alla JVM di terminare alla fine dei test.
     */
    @BeforeClass
    public static void avviaSistema() throws Exception {
        if( ! portaAperta() ) {
            Thread t = new Thread( () -> it.unibo.ctxes04.MainCtxes04Kt.main() );
            t.setDaemon(true);
            t.start();
        }
        //si attende che il Context apra la sua porta, al piu' 15 secondi
        long fine = System.currentTimeMillis() + 15000;
        while( ! portaAperta() && System.currentTimeMillis() < fine ) Thread.sleep(200);
        assertTrue("il Context ctxes04 non e' attivo su " + PORT, portaAperta());
        //la porta si apre prima che l'attore abbia eseguito lo stato s0, che svuota il registro (clearlog):
        //senza questa attesa s0 potrebbe cancellare righe scritte durante i test
        Thread.sleep(500);
    }

    /* il Context e' attivo se accetta una connessione TCP sulla sua porta */
    static boolean portaAperta() {
        try( java.net.Socket s = new java.net.Socket(HOST, PORT) ) { return true; } catch( Exception e ) { return false; }
    }

    /*
     * Una domanda gettemp a nome di 'cliente', con il 'contenuto' indicato, su una connessione propria.
     * Una connessione nuova a ogni domanda fa di ogni chiamata un cliente indipendente (come serve in t2).
     * request(msg, 5000) attende la risposta al piu' 5 secondi; allo scadere solleva un'eccezione, e il
     * caso di prova fallisce.
     */
    static IApplMessage chiedi(String cliente, String contenuto) throws Exception {
        Interaction conn = ConnectionFactory.createClientSupport(ProtocolType.tcp, HOST, "" + PORT);
        try {
            //msg(gettemp,request,<cliente>,roomtemp,<contenuto>,N)
            return conn.request( CommUtils.buildRequest(cliente, "gettemp", contenuto, "roomtemp"), 5000 );
        } finally { conn.close(); }
    }

    /* le unita' ammesse dal contratto (CheckRules: unita/1) */
    static final String[] UNITA = { "celsius", "fahrenheit", "kelvin" };

    /*
     * Il contenuto della risposta e' un termine Prolog, temp(T,U): lo si analizza con tuProlog
     * (Term.createTerm) invece che con operazioni sulle stringhe. Si controlla che il nome sia temp e
     * che il secondo argomento sia l'unita' chiesta; si restituisce il primo argomento, T, come numero.
     */
    static double valore(IApplMessage reply, String unita) {
        Struct t = (Struct) Term.createTerm(reply.msgContent());
        assertEquals("temp", t.getName());
        assertEquals(unita, t.getArg(1).toString());
        return Double.parseDouble( t.getArg(0).toString() );
    }

    /*
     * 1. Una domanda, una risposta, per ciascuna unita'.
     * La temperatura e' simulata e varia nel tempo, quindi non si puo' controllare un valore preciso:
     * si controlla che stia nell'intervallo atteso. Nel modello C = 20 + 1.5*sin(...) gradi Celsius,
     * cioe' fra 18.5 e 21.5; gli intervalli sono un po' piu' larghi e convertiti nelle altre unita':
     *   18..22 C  ->  F = C*9/5 + 32  ->  64.4..71.6       ->  64..72
     *             ->  K = C + 273.15   ->  291.15..295.15  ->  291..295
     */
    @Test
    public void t1_unaRichiestaUnaRisposta() throws Exception {
        double[][] intervallo = { {18, 22}, {64, 72}, {291, 295} };
        for( int k = 0; k < UNITA.length; k++ ){
            IApplMessage r = chiedi("clientet1", "gettemp(" + UNITA[k] + ")");
            assertNotNull(r);
            assertEquals("temp", r.msgId());                 //la risposta e' la Reply temp del contratto
            double v = valore(r, UNITA[k]);
            assertTrue(UNITA[k] + ": fuori dall'intervallo simulato: " + v, v >= intervallo[k][0] && v <= intervallo[k][1]);
        }
    }

    /*
     * 2, 3, 4. N clienti contemporanei.
     * Un ExecutorService con N thread esegue le N domande nello stesso momento; ogni submit restituisce
     * un Future, cioe' il "posto" in cui comparira' la risposta di quel cliente: f.get() attende che ci sia.
     * Il cliente i chiede l'unita' UNITA[i % 3], cosi' clienti diversi chiedono unita' diverse.
     * Il test NON presuppone l'ordine in cui i clienti sono serviti: dipende dall'ordine di arrivo,
     * che non e' prevedibile.
     */
    @Test
    public void t2_piuClientiAciascunoLaSua() throws Exception {
        ExecutorService ex = Executors.newFixedThreadPool(N);
        List<Future<IApplMessage>> futuri = new ArrayList<>();
        long inizio = System.currentTimeMillis();
        for( int i = 1; i <= N; i++ ){
            final String cliente = "cliente" + i;            //final: sono usate dentro la lambda
            final String unita   = UNITA[i % UNITA.length];
            futuri.add( ex.submit( (Callable<IApplMessage>) () -> chiedi(cliente, "gettemp(" + unita + ")") ) );
        }
        List<IApplMessage> risposte = new ArrayList<>();
        for( Future<IApplMessage> f : futuri ) risposte.add( f.get() );   //attende tutte le risposte
        long durata = System.currentTimeMillis() - inizio;
        ex.shutdown();

        //2. una risposta per cliente, indirizzata a lui e nell'unita' che ha chiesto
        for( int i = 1; i <= N; i++ ){
            IApplMessage r = risposte.get(i-1);
            assertNotNull("nessuna risposta per cliente" + i, r);
            assertEquals("cliente" + i, r.msgReceiver());
            valore(r, UNITA[i % UNITA.length]);
        }

        //3. il valore ricevuto e' quello che il registro riporta per quel cliente.
        //   Il modello scrive, per ogni domanda servita:  ... gettemp(U) da <cliente> -> temp(T,U)
        //   (logger.info nello stato measure). Si cerca quella riga con il contenuto ricevuto dal cliente.
        //   La breve attesa lascia a logback il tempo di scrivere l'ultima riga nel file.
        Thread.sleep(200);
        List<String> righe = Files.readAllLines(Paths.get(LOG));
        for( int i = 1; i <= N; i++ ){
            String atteso = "gettemp(" + UNITA[i % UNITA.length] + ") da cliente" + i + " -> " + risposte.get(i-1).msgContent();
            assertTrue( "nel registro manca: " + atteso, righe.stream().anyMatch( l -> l.contains(atteso) ) );
        }

        //4. servite una alla volta: se l'attore servisse le domande in parallelo, tutte le risposte
        //   arriverebbero dopo circa una lettura (300 ms); in sequenza l'ultima arriva dopo circa N letture.
        //   Il fattore 0.9 lascia un margine all'imprecisione della misura del tempo.
        assertTrue( "durata " + durata + " ms: le richieste non sembrano servite in sequenza",
                    durata >= (long)(N * LETTURA * 0.9) );
    }

    /*
     * 5. Il contratto verificato al confine (System -check, where, CheckRules).
     * Per ogni domanda non conforme ci si aspetta una risposta requestfailed(gettemp,CAUSA) inviata dal
     * Context (mittente ctxes04), non dall'attore roomtemp: la domanda non arriva all'attore.
     *   badvalue   la forma gettemp(U) e' giusta, ma il vincolo where unita(U) non vale
     *   badcontent il contenuto non si unifica con gettemp(U)
     * Il caso gettemp(U) controlla la regola atom(U) di CheckRules: senza, member/2 legherebbe la
     * variabile a celsius e la domanda sarebbe accettata.
     */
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
            assertEquals(c[0], "ctxes04", r.msgSender());   //risponde il Context, non l'attore
            //requestfailed(gettemp,badvalue('gettemp(U)')): si controlla solo l'inizio, fino alla causa
            assertTrue(c[0] + " -> " + r.msgContent(), r.msgContent().startsWith("requestfailed(gettemp," + c[1] + "("));
        }
    }

    /* --------------------------------------------------------------------------------------------
     * Casi nuovi di Es04
     * ------------------------------------------------------------------------------------------ */

    /* una domanda qualsiasi (msgId, contenuto, destinatario) a nome di 'cliente', su una connessione propria */
    static IApplMessage domanda(String cliente, String msgId, String contenuto, String dest, int tout) throws Exception {
        Interaction conn = ConnectionFactory.createClientSupport(ProtocolType.tcp, HOST, "" + PORT);
        try {
            return conn.request( CommUtils.buildRequest(cliente, msgId, contenuto, dest), tout );
        } finally { conn.close(); }
    }

    /* tempmax(T,U,N) come termine Prolog: { T, N } dopo aver controllato nome e unita' */
    static double[] massimo(IApplMessage reply, String unita) {
        Struct t = (Struct) Term.createTerm(reply.msgContent());
        assertEquals(reply.toString(), "tempmax", t.getName());
        assertEquals(reply.toString(), unita, t.getArg(1).toString());
        return new double[]{ Double.parseDouble(t.getArg(0).toString()), Double.parseDouble(t.getArg(2).toString()) };
    }

    /*
     * 4. La domanda nuova: il massimo.
     * La domanda e' indirizzata a roomtemp, il punto di ingresso: il cliente non sa che a rispondere sara'
     * tempmax (delegate). La risposta pero' lo dice: il mittente e' tempmax.
     * Il massimo non e' mai minore di una lettura gia' ricevuta: tre letture in Celsius, poi il massimo.
     * N conta le misure fatte dall'avvio: dopo 2 s ce ne sono almeno 2 in piu' (roomtemp misura ogni secondo).
     * Il massimo in kelvin e' quello in Celsius piu' 273.15 (a meno di arrotondamenti e di un eventuale
     * nuovo massimo fra le due domande: la temperatura simulata varia lentamente, 0.3 gradi di tolleranza).
     * Infine il vincolo where di gettempmax e' verificato al confine, come quello di gettemp.
     */
    @Test
    public void t4_ilMassimoEUnaDomandaNuova() throws Exception {
        double piuAlta = -1000;
        for( int i = 0; i < 3; i++ ) piuAlta = Math.max( piuAlta, valore(chiedi("clientet4", "gettemp(celsius)"), "celsius") );
        IApplMessage r = domanda("clientet4", "gettempmax", "gettempmax(celsius)", "roomtemp", 5000);
        assertEquals(r.toString(), "tempmax", r.msgId());
        assertEquals("risponde il nanoservizio a cui e' delegata la domanda", "tempmax", r.msgSender());
        assertEquals("clientet4", r.msgReceiver());
        double[] mc = massimo(r, "celsius");
        assertTrue("massimo " + mc[0] + " minore di una lettura ricevuta (" + piuAlta + ")", mc[0] >= piuAlta);
        assertTrue("troppo poche misure contate: " + mc[1], mc[1] >= 4);

        Thread.sleep(2000);
        double[] mk = massimo( domanda("clientet4", "gettempmax", "gettempmax(kelvin)", "roomtemp", 5000), "kelvin" );
        assertTrue("N non cresce: " + mc[1] + " -> " + mk[1], mk[1] >= mc[1] + 2);
        assertEquals("massimo in kelvin incoerente con quello in Celsius", mc[0] + 273.15, mk[0], 0.3);

        IApplMessage rf = domanda("clientet4", "gettempmax", "gettempmax(rankine)", "roomtemp", 5000);
        assertEquals("ctxes04", rf.msgSender());
        assertTrue(rf.msgContent(), rf.msgContent().startsWith("requestfailed(gettempmax,badvalue("));
    }

    /*
     * 5. I nanoservizi non sono raggiungibili da fuori.
     * tempmax e converter sono hidden: ricevono dispatch e request solo da attori del loro Context. Una
     * domanda che arriva da fuori, rivolta direttamente a loro, e' trattata come se il destinatario non
     * esistesse: il Context riprova per circa 5 s e poi risponde requestfailed(ID,unknowndest). Le due
     * domande si fanno insieme, per non attendere due volte.
     */
    @Test
    public void t5_iNanoserviziNonSonoRaggiungibiliDaFuori() throws Exception {
        java.util.concurrent.ExecutorService ex = java.util.concurrent.Executors.newFixedThreadPool(2);
        java.util.concurrent.Future<IApplMessage> a = ex.submit( () -> domanda("clientet5", "gettempmax", "gettempmax(celsius)", "tempmax", 10000) );
        java.util.concurrent.Future<IApplMessage> b = ex.submit( () -> domanda("clientet5", "convert", "convert(20.0,kelvin)", "converter", 10000) );
        IApplMessage ra = a.get(), rb = b.get();
        ex.shutdown();
        assertEquals("ctxes04", ra.msgSender());
        assertEquals("requestfailed(gettempmax,unknowndest)", ra.msgContent());
        assertEquals("ctxes04", rb.msgSender());
        assertEquals("requestfailed(convert,unknowndest)", rb.msgContent());
    }
}
