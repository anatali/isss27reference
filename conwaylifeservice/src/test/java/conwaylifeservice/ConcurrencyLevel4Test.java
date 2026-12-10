package conwaylifeservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.BeforeClass;
import org.junit.Test;

import unibo.basicomm23.utils.CommUtils;

/*
 * ConcurrencyLevel4Test
 * -----------------------------------------------------------------
 * Livello 4 del piano dei test (deck "Analisi del problema", percorso A):
 * la CONCORRENZA, verificata con invarianti.
 *
 * Scenario:
 *   - due osservatori puri (v1, v2) registrano tutto cio' che ricevono;
 *   - due browser (a, b) inviano, ciascuno dal proprio thread, una sequenza
 *     casuale di comandi con pause casuali: cell, start, stop, clear,
 *     period, join, leave. L'intreccio dei due flussi non e' prevedibile:
 *     molti comandi saranno rifiutati, l'owner puo' cambiare;
 *   - alla fine entrambi inviano stop, clear, period(500), leave: grazie
 *     all'ordine FIFO di ciascuna connessione il servizio torna a riposo
 *     (nessun owner, gioco fermo) comunque si siano intrecciati i flussi.
 * Non si prevede l'esito: si controlla che le storie ricevute dagli
 * osservatori rispettino le invarianti di sicurezza (I1-I5, D13) e la
 * proprieta' di vitalita' L1 (LifeInvariants).
 *
 * Riproducibilita': ogni browser usa un generatore con seme fisso
 * (variabile d'ambiente LIFE_SEED, default 2026): la sequenza di comandi
 * di ciascuno si ripete, l'intreccio fra i due no.
 * -----------------------------------------------------------------
 */
public class ConcurrencyLevel4Test {

    private static final String ACTOR = ServiceUnderTest.ACTOR;
    private static final int STEPS = 150;           // comandi per ciascun browser
    private static final long TOLERANCE_MS = 300;   // margine per L1 (consegna, carico della JVM)
    private static String url;

    @BeforeClass
    public static void activateService() throws Exception {
        url = ServiceUnderTest.ensureActive();
        CommUtils.outgreen("BeforeClass | url=" + url);
    }

    @Test
    public void leInvariantiValgonoSottoConcorrenza() throws Exception {
        long seed = seed();
        System.out.println("ConcurrencyLevel4Test | seme " + seed + ", " + STEPS + " comandi per browser");

        WsLifeTestClient v1 = new WsLifeTestClient(url, ACTOR, "v1");
        WsLifeTestClient v2 = new WsLifeTestClient(url, ACTOR, "v2");
        WsLifeTestClient a  = new WsLifeTestClient(url, ACTOR, "a" + seed);
        WsLifeTestClient b  = new WsLifeTestClient(url, ACTOR, "b" + seed);
        try {
            LifeState start = v1.initialState();
            assertNotNull("lo stato corrente arriva al collegamento", start);
            assertEquals("all'inizio nessuno e' owner", "none", start.owner());
            assertFalse("all'inizio il gioco e' fermo", start.running());
            int n = start.n();

            // ---- i due flussi concorrenti
            a.sendAndAwait("join(" + a.id() + ")");            // a parte come owner
            List<Throwable> errors = new ArrayList<>();
            Thread ta = new Thread(() -> randomCommands(a, n, new Random(seed), errors), "browser-a");
            Thread tb = new Thread(() -> randomCommands(b, n, new Random(seed + 1), errors), "browser-b");
            ta.start(); tb.start();
            ta.join(); tb.join();
            assertTrue("errori nei flussi: " + errors, errors.isEmpty());

            // ---- ripristino. Non si sa chi sia owner, ne' quanti comandi siano ancora
            // in coda. Entrambi i browser inviano stop, clear, period(500), leave:
            // sulla stessa connessione arrivano DOPO tutti i comandi precedenti
            // (FIFO), quindi l'ultimo join di ciascuno e' seguito dal suo leave.
            // Comunque si intreccino i due flussi, alla fine nessuno e' owner.
            for (WsLifeTestClient c : List.of(a, b)) {
                String id = c.id();
                c.send("stop(" + id + ")");
                c.send("clear(" + id + ")");
                c.send("period(" + id + ",500)");
                c.send("leave(" + id + ")");
            }
            // si attende che il canale degli osservatori taccia: servizio a riposo
            awaitQuiet(v1);
            awaitQuiet(v2);
            List<LifeState> tail = v1.history();
            LifeState last = tail.get(tail.size() - 1);
            assertEquals("alla fine nessuno e' owner", "none", last.owner());
            assertFalse("alla fine il gioco e' fermo", last.running());

            // ---- verifica sulle storie
            List<LifeState> h1 = v1.history(), h2 = v2.history();
            List<String> violations = new ArrayList<>();
            violations.addAll(LifeInvariants.check("v1", h1));
            violations.addAll(LifeInvariants.check("v2", h2));
            violations.addAll(LifeInvariants.sameHistory("v1", h1, "v2", h2));
            violations.addAll(LifeInvariants.liveness("v1", h1, v1.arrivals(), TOLERANCE_MS));

            System.out.println("ConcurrencyLevel4Test | stati ricevuti " + h1.size()
                + ", generazioni " + LifeInvariants.generations(h1)
                + ", cambi di owner " + LifeInvariants.ownerChanges(h1)
                + ", violazioni " + violations.size());
            violations.stream().limit(10).forEach(x -> System.out.println("  " + x));

            assertTrue("violazioni delle invarianti: " + violations.size()
                       + (violations.isEmpty() ? "" : ", la prima: " + violations.get(0)),
                       violations.isEmpty());
            assertTrue("lo scenario deve far evolvere il gioco almeno una volta",
                       LifeInvariants.generations(h1) > 0);
        } finally {
            a.close(); b.close(); v1.close(); v2.close();
        }
    }

    /*
     * Vitalita' sotto traffico: l'owner avvia un lampeggiatore (non si ferma mai)
     * con T = 100 ms; intanto un altro browser invia per 2 s un messaggio ogni
     * ~10 ms (join e cell, questi ultimi rifiutati). Il ritmo non deve dipendere
     * dal traffico: devono arrivare circa 20 generazioni, ciascuna entro T + tolleranza.
     */
    @Test
    public void ilRitmoNonDipendeDalTraffico() throws Exception {
        long seed = seed();
        WsLifeTestClient v = new WsLifeTestClient(url, ACTOR, "w" + seed);
        WsLifeTestClient o = new WsLifeTestClient(url, ACTOR, "r" + seed);
        WsLifeTestClient f = new WsLifeTestClient(url, ACTOR, "f" + seed);
        try {
            LifeState start = v.initialState();
            assertNotNull("lo stato corrente arriva al collegamento", start);
            assertEquals("all'inizio nessuno e' owner", "none", start.owner());
            String c = o.id();
            o.sendAndAwait("join(" + c + ")");
            o.sendAndAwait("period(" + c + ",100)");
            o.sendAndAwait("cell(" + c + ",2,1)");
            o.sendAndAwait("cell(" + c + ",2,2)");
            o.sendAndAwait("cell(" + c + ",2,3)");
            assertTrue(o.sendAndAwait("start(" + c + ")").running());

            long end = System.currentTimeMillis() + 2000;      // traffico per 2 s
            int k = 0;
            while (System.currentTimeMillis() < end) {
                f.send((k++ % 2 == 0) ? "join(" + f.id() + ")" : "cell(" + f.id() + ",0,0)");
                Thread.sleep(10);
            }
            o.send("stop(" + c + ")");
            awaitQuiet(v);              // si esaurisce il traffico ancora in coda: poi nessuna ambiguita'
            o.send("clear(" + c + ")");
            o.send("period(" + c + ",500)");
            o.probe();
            assertEquals("none", o.sendAndAwait("leave(" + c + ")").owner());
            awaitQuiet(v);

            List<LifeState> h = v.history();
            List<String> violations = new ArrayList<>();
            violations.addAll(LifeInvariants.check(v.id(), h));
            violations.addAll(LifeInvariants.liveness(v.id(), h, v.arrivals(), TOLERANCE_MS));
            int gens = LifeInvariants.generations(h);
            System.out.println("ConcurrencyLevel4Test | traffico: " + k + " messaggi in 2 s, generazioni "
                + gens + ", violazioni " + violations.size());
            violations.stream().limit(5).forEach(x -> System.out.println("  " + x));
            assertTrue("violazioni: " + violations.size()
                       + (violations.isEmpty() ? "" : ", la prima: " + violations.get(0)),
                       violations.isEmpty());
            assertTrue("con T = 100 ms in 2 s servono almeno 10 generazioni, ricevute " + gens, gens >= 10);
        } finally {
            f.close(); o.close(); v.close();
        }
    }

    /* attende che per QUIET_END_MS non arrivi nulla (al massimo 30 s) */
    private static final long QUIET_END_MS = 1000;
    private static void awaitQuiet(WsLifeTestClient c) {
        long deadline = System.currentTimeMillis() + 30_000;
        while (c.nextState(QUIET_END_MS) != null) {
            if (System.currentTimeMillis() > deadline)
                throw new AssertionError(c.id() + ": il servizio non torna a riposo");
        }
    }

    /* una sequenza casuale di comandi, inviati senza attendere risposta, con pause casuali */
    private static void randomCommands(WsLifeTestClient c, int n, Random rnd, List<Throwable> errors) {
        String id = c.id();
        try {
            for (int i = 0; i < STEPS; i++) {
                int x = rnd.nextInt(100);
                String cmd;
                if      (x < 35) cmd = "cell(" + id + "," + rnd.nextInt(n) + "," + rnd.nextInt(n) + ")";
                else if (x < 50) cmd = "start(" + id + ")";
                else if (x < 60) cmd = "stop(" + id + ")";
                else if (x < 68) cmd = "clear(" + id + ")";
                else if (x < 78) cmd = "period(" + id + "," + (new int[]{50, 80, 120, 200})[rnd.nextInt(4)] + ")";
                else if (x < 95) cmd = "join(" + id + ")";
                else             cmd = "leave(" + id + ")";
                c.send(cmd);
                Thread.sleep(rnd.nextInt(40));
            }
        } catch (Throwable t) {
            synchronized (errors) { errors.add(t); }
        }
    }

    private static long seed() {
        String s = System.getenv("LIFE_SEED");
        try { return s == null ? 2026 : Long.parseLong(s.trim()); }
        catch (NumberFormatException e) { return 2026; }
    }
}
