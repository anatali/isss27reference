package conwaylifeservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import unibo.basicomm23.utils.CommUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/*
 * ContractLevel1Test
 * -----------------------------------------------------------------
 * Livello 1 del piano dei test (deck "Analisi del problema", slide 18-20):
 * il CONTRATTO di conwaylifeappl, un comando alla volta.
 *
 * Il servizio:
 *   - se la variabile d'ambiente CONWAYLIFE_URL e' definita
 *     (es. ws://localhost:8945/ctxconwaylife/conwaylifeappl)
 *     il test si collega a un servizio gia' attivo (gradle run, Docker);
 *   - altrimenti il test attiva il Context ctxconwaylife in questo processo.
 *
 * Isolamento: un solo attore per tutta la classe, quindi ogni test
 * usa identificativi nuovi e alla fine riporta il servizio allo stato
 * iniziale (fermo, griglia vuota, T = 500, owner none).
 * Non si prova EXIT (D8): terminerebbe il processo.
 * -----------------------------------------------------------------
 */
public class ContractLevel1Test {  
 
    private static final String ACTOR = "conwaylifeappl";
    private static String url;

    private static final AtomicInteger counter = new AtomicInteger();
    private final List<WsLifeTestClient> clients = new ArrayList<>();
    private WsLifeTestClient owner;          // il client che diventa owner nel test
    
    private static final Logger logger = LoggerFactory.getLogger(ContractLevel1Test.class);

    // ------------------------------------------------------------ servizio
    @BeforeClass
    public static void activateService() throws Exception {
        // attiva il servizio (o lo riusa, se un'altra classe di test l'ha gia' attivato)
         url = ServiceUnderTest.ensureActive();
        CommUtils.outgreen("BeforeClass | url=" + url);
        //CommUtils.clearlog("./logs/app_conwaylifeservice.log");  //Il file logs/test_conwaylifeservice.log viene riscritto a ogni esecuzione
         
        logger.info(  "BeforeClass | url=" + url  );
    }

    // ------------------------------------------------------------ client
    private WsLifeTestClient browser(String prefix) {
        WsLifeTestClient c = 
        		new WsLifeTestClient(url, ACTOR, prefix + counter.incrementAndGet());
        clients.add(c);
        return c;
    }

    /* un browser che si collega e diventa owner (il servizio deve essere libero) */
    private WsLifeTestClient newOwner() {
        WsLifeTestClient c = browser("o");
        LifeState s = c.sendAndAwait("join(" + c.id() + ")");
        assertEquals("il primo join diventa owner", c.id(), s.owner());
        owner = c;
        return c;
    }

    /* il lampeggiatore orizzontale sulla riga 2, colonne 1-3 */
    private LifeState blinker(WsLifeTestClient o) {
        o.sendAndAwait("cell(" + o.id() + ",2,1)");
        o.sendAndAwait("cell(" + o.id() + ",2,2)");
        return o.sendAndAwait("cell(" + o.id() + ",2,3)");
    }

    private static Set<Integer> cells(LifeState s, int[]... rc) {
        Set<Integer> set = new TreeSet<>();
        for (int[] p : rc) set.add(s.index(p[0], p[1]));
        return set;
    }

    @Before
    public void serviceIsFree() {
    	//CommUtils.outgreen("Before | serviceIsFree");
        WsLifeTestClient watcher = browser("w");
        LifeState s = watcher.initialState();
        assertNotNull("lo stato corrente arriva al collegamento", s);
        assertEquals("all'inizio di ogni test nessuno e' owner", "none", s.owner());
        assertFalse("all'inizio di ogni test il gioco e' fermo", s.running());
    }

    @After
    public void resetService() {
        try {
            if (owner != null) {
                String c = owner.id();
                // stop a gioco fermo non produce aggiornamenti: si invia e poi si usa la sonda
                owner.send("stop(" + c + ")");
                owner.send("clear(" + c + ")");
                owner.send("period(" + c + ",500)");
                LifeState s = owner.probe();
                assertTrue("dopo il ripristino la griglia e' vuota", s.vive().isEmpty());
                s = owner.sendAndAwait("leave(" + c + ")");
                assertEquals("none", s.owner());
            }
        } finally {
            owner = null;
            for (WsLifeTestClient c : clients) c.close();
            clients.clear();
        }
    }

    // ------------------------------------------------------------ owner (D10, D11)
    @Test
    public void ilPrimoJoinDiventaOwnerIlSecondoOsserva() {
    	CommUtils.outblue("ilPrimoJoinDiventaOwnerIlSecondoOsserva");
        logger.info(  "ilPrimoJoinDiventaOwnerIlSecondoOsserva"  );

        WsLifeTestClient o = newOwner();
        WsLifeTestClient obs = browser("b");
        LifeState s = obs.sendAndAwait("join(" + obs.id() + ")");
        assertEquals("il secondo join non cambia l'owner", o.id(), s.owner());
    }

    @Test
    public void loStessoBrowserRestaOwner() {                       // D10
    	CommUtils.outblue("loStessoBrowserRestaOwner");
    	logger.info(  "D10 - loStessoBrowserRestaOwner "  );
        WsLifeTestClient o = newOwner();
        // la pagina ricaricata: nuova connessione, stesso identificativo
        WsLifeTestClient reloaded = new WsLifeTestClient(url, ACTOR, o.id());
        clients.add(reloaded);
        LifeState s = reloaded.sendAndAwait("join(" + o.id() + ")");
        assertEquals(o.id(), s.owner());
    }

    // ------------------------------------------------------------ celle (D3, D14)
    @Test
    public void lOwnerInverteUnaCella() {
    	CommUtils.outblue("lOwnerInverteUnaCella");
    	logger.info(  "celle (D3, D14) - lOwnerInverteUnaCella "  );
        WsLifeTestClient o = newOwner();
        LifeState s1 = o.sendAndAwait("cell(" + o.id() + ",2,3)");
        assertTrue(s1.isAlive(2, 3));
        LifeState s2 = o.sendAndAwait("cell(" + o.id() + ",2,3)");
        assertFalse(s2.isAlive(2, 3));
    }

    @Test
    public void unaCellaFuoriGrigliaEIgnorata() {
    	CommUtils.outblue("unaCellaFuoriGrigliaEIgnorata");
    	logger.info(  "unaCellaFuoriGrigliaEIgnorata "  );
    	
        WsLifeTestClient o = newOwner();
        LifeState before = o.probe();
        LifeState after = o.sendAndAwait("cell(" + o.id() + "," + before.n() + ",0)");
        assertEquals(before.vive(), after.vive());
    }

    @Test
    public void unOsservatoreNonModificaCelle() {                   // barriera FIFO
    	CommUtils.outblue("unOsservatoreNonModificaCelle");
    	logger.info(  "barriera FIFO - unOsservatoreNonModificaCelle "  );
    	
        WsLifeTestClient o = newOwner();
        WsLifeTestClient obs = browser("b");
        LifeState before = obs.sendAndAwait("join(" + obs.id() + ")");
        obs.send("cell(" + obs.id() + ",2,3)");                     // da ignorare: nessun aggiornamento
        LifeState after = obs.probe();                               // sonda
        assertEquals(before.vive(), after.vive());
        assertEquals(o.id(), after.owner());
    }

    // ------------------------------------------------------------ comandi (D6, D7, D14)
    @Test
    public void unOsservatoreNonAvviaIlGioco() {
    	CommUtils.outblue("unOsservatoreNonAvviaIlGioco");
    	logger.info(  "comandi (D6, D7, D14) - unOsservatoreNonAvviaIlGioco "  );
    	
        WsLifeTestClient o = newOwner();
        blinker(o);
        WsLifeTestClient obs = browser("b");
        obs.send("start(" + obs.id() + ")");
        LifeState after = obs.probe();
        assertFalse(after.running());
    }

    @Test
    public void aGiocoInCorsoLeCelleNonSiModificano() {             // D14
    	CommUtils.outblue("aGiocoInCorsoLeCelleNonSiModificano");
    	logger.info(  "D14 - aGiocoInCorsoLeCelleNonSiModificano "  );
    	
        WsLifeTestClient o = newOwner();
        o.sendAndAwait("period(" + o.id() + ",5000)");               // nessuna generazione durante il test
        LifeState initial = blinker(o);
        LifeState running = o.sendAndAwait("start(" + o.id() + ")");
        assertTrue(running.running());
        o.send("cell(" + o.id() + ",0,0)");
        LifeState after = o.probe();
        assertEquals(running.gen(), after.gen());
        assertEquals(initial.vive(), after.vive());
        assertFalse(after.isAlive(0, 0));
    }

    @Test
    public void aGiocoInCorsoCleanEDisattivo() {                     // D7
    	CommUtils.outblue("aGiocoInCorsoCleanEDisattivo");
    	logger.info(  "D7 - aGiocoInCorsoCleanEDisattivo "  );
    	
        WsLifeTestClient o = newOwner();
        o.sendAndAwait("period(" + o.id() + ",5000)");
        LifeState initial = blinker(o);
        o.sendAndAwait("start(" + o.id() + ")");
        o.send("clear(" + o.id() + ")");
        LifeState after = o.probe();
        assertTrue(after.running());
        assertEquals(initial.vive(), after.vive());
    }

    @Test
    public void cleanAGiocoFermoSvuotaERiparteDaZero() {             // D7
    	CommUtils.outblue("cleanAGiocoFermoSvuotaERiparteDaZero");
    	logger.info(  "D7 - cleanAGiocoFermoSvuotaERiparteDaZero "  );
        WsLifeTestClient o = newOwner();
        LifeState s0 = blinker(o);
        assertEquals(cells(s0, new int[]{2, 1}, new int[]{2, 2}, new int[]{2, 3}), s0.vive());
        LifeState s1 = o.sendAndAwait("clear(" + o.id() + ")");
        assertTrue(s1.vive().isEmpty());
        assertEquals(0, s1.gen());
    }

    // ------------------------------------------------------------ ritmo (D4)
    @Test
    public void ilRitmoRestaFraILimiti() {
    	CommUtils.outblue("ilRitmoRestaFraILimiti");
    	logger.info(  "ritmo (D4) - ilRitmoRestaFraILimiti "  );
    	
        WsLifeTestClient o = newOwner();
        assertEquals(50, o.sendAndAwait("period(" + o.id() + ",10)").period());
        assertEquals(5000, o.sendAndAwait("period(" + o.id() + ",100000)").period());
        assertEquals(800, o.sendAndAwait("period(" + o.id() + ",800)").period());
    }

    // ------------------------------------------------------------ uscita dell'owner (D9)
    @Test
    public void seLOwnerEsceIlGiocoSiFermaELaProprietaSiLibera() {
    	CommUtils.outblue("seLOwnerEsceIlGiocoSiFermaELaProprietaSiLibera");
    	logger.info(  "seLOwnerEsceIlGiocoSiFermaELaProprietaSiLibera "  );
    	
        WsLifeTestClient o = newOwner();
        o.sendAndAwait("period(" + o.id() + ",5000)");
        blinker(o);
        assertTrue(o.sendAndAwait("start(" + o.id() + ")").running());
        LifeState s = o.sendAndAwait("leave(" + o.id() + ")");
        assertEquals("none", s.owner());
        assertFalse(s.running());
        // il servizio e' di nuovo libero: pulizia con un nuovo owner
        owner = null;
        WsLifeTestClient next = newOwner();
        assertEquals(next.id(), next.probe().owner());
    }
}
