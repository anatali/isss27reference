package conwaylifeservice;

import java.util.concurrent.atomic.AtomicInteger;

import unibo.basicomm23.utils.CommUtils;

/*
 * ServiceUnderTest
 * -----------------------------------------------------------------
 * Il servizio sotto test, condiviso da tutte le classi di test
 * eseguite nella stessa JVM (ContractLevel1Test, ConcurrencyLevel4Test, ...):
 *   - se la variabile d'ambiente CONWAYLIFE_URL e' definita
 *     (es. ws://localhost:8945/ctxconwaylife/conwaylifeappl)
 *     si usa un servizio gia' attivo (gradle run, Docker);
 *   - altrimenti si attiva il Context ctxconwaylife in questo processo,
 *     UNA SOLA VOLTA: le classi successive lo riusano.
 * -----------------------------------------------------------------
 */
public final class ServiceUnderTest {

    public static final String ACTOR       = "conwaylifeappl";
    public static final String DEFAULT_URL = "ws://localhost:8945/ctxconwaylife/" + ACTOR;

    private static String url;                      // null finche' il servizio non e' pronto
    private static final AtomicInteger probes = new AtomicInteger();

    private ServiceUnderTest() { }

    public static synchronized String ensureActive() throws InterruptedException {
    	CommUtils.outcyan("ServiceUnderTest | ensureActive url=" + url + " CONWAYLIFE_URL=" + System.getenv("CONWAYLIFE_URL"));
        if (url != null) return url;                 // gia' attivo in questa JVM
        String ext = System.getenv("CONWAYLIFE_URL");
        if (ext != null && !ext.isBlank()) {
            url = ext.trim();
            CommUtils.outmagenta("ServiceUnderTest | servizio esterno " + url);
            return url;
        }
        if (reachable(DEFAULT_URL)) {
        	CommUtils.outred("ServiceUnderTest | servizio esterno " + DEFAULT_URL);
            throw new IllegalStateException("porta 8945 gia' occupata: fermare il servizio "
                + "o definire CONWAYLIFE_URL per usarlo");
        }
        // il main generato da qak non ritorna (runBlocking): va su un thread a parte
        Thread ctx = new Thread(() ->
            it.unibo.ctxconwaylife.MainCtxconwaylifeKt.main(), "ctxconwaylife"); //"ctxconwaylife" è il nome del thread
        ctx.setDaemon(true);
        ctx.start();
        CommUtils.outmagenta("ServiceUnderTest | service started " );
        long deadline = System.currentTimeMillis() + 30_000;
        // Il Context apre la porta PRIMA di creare gli attori: un collegamento
        // anticipato produrrebbe "cannot observe unknown actor". Si attende
        // quindi che l'attore esista nel Context (stessa JVM), poi si sonda la porta.
        while (it.unibo.kactor.sysUtil.getActor(ACTOR) == null) {
        	CommUtils.outmagenta("ServiceUnderTest | non trova  " + ACTOR);
            if (System.currentTimeMillis() > deadline)
                throw new IllegalStateException("l'attore " + ACTOR + " non e' stato creato");
            Thread.sleep(100);
        }
        while (!reachable(DEFAULT_URL)) {
        	System.out.println("ServiceUnderTest | uuu");
            if (System.currentTimeMillis() > deadline)
                throw new IllegalStateException("il Context non risponde su " + DEFAULT_URL);
            Thread.sleep(500);
        }
        url = DEFAULT_URL;
        System.out.println("ServiceUnderTest | Context attivo in questo processo");
        return url;
    }

    /* il servizio risponde se, collegandosi, si riceve lo stato corrente */
    public static boolean reachable(String u) {
        try (WsLifeTestClient probe = new WsLifeTestClient(u, ACTOR, "p" + probes.incrementAndGet())) {
            return probe.initialState() != null;
        } catch (Exception e) {
            return false;
        }
    }
}
