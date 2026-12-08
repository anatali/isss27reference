package conwaylifeservice;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/*
 * WsLifeTestClient
 * -----------------------------------------------------------------
 * Client di prova che usa lo STESSO canale della pagina conwaylifegui.html:
 *   ws://host:port/<ctx>/<attore>?client=<mittente>&id=<C>
 * Collegandosi a questo percorso il Context abbona il client alla
 * risorsa dell'attore: ogni updateResource arriva come
 *   msg(<C>,dispatch,<attore>,<mittente>,changed(lifestate(...)),<num>)
 * e appena collegato il client riceve lo stato corrente.
 * I comandi partono come messaggi qak:
 *   msg(join,dispatch,<mittente>,<attore>,join(<C>),<num>)
 * Usa java.net.http (JDK 11+): nessuna dipendenza in piu'.
 * -----------------------------------------------------------------
 */
public final class WsLifeTestClient implements LifeTestClient {

    public static final long TIMEOUT_MS = 3000;
    /* silenzio che separa un invio dagli aggiornamenti ancora in viaggio */
    public static final long QUIET_MS = 150;

    private final String id;
    private final String sender;
    private final String actor;
    private final WebSocket ws;
    private final BlockingQueue<LifeState> states = new LinkedBlockingQueue<>();
    /* storia completa: ogni lifestate ricevuto, nell'ordine di arrivo (livello 4) */
    private final List<LifeState> history = Collections.synchronizedList(new ArrayList<>());
    /* istante di arrivo (ms) di ciascuno stato della storia, nello stesso ordine */
    private final List<Long> arrivals = new ArrayList<>();
    private final AtomicInteger msgNum = new AtomicInteger();
    private final LifeState initial;

    /* base: ad es. "ws://localhost:8945/ctxconwaylife/conwaylifeappl" */
    public WsLifeTestClient(String base, String actor, String id) {
        this.id = id;
        this.actor = actor;
        this.sender = "tester" + id;            // atomo: lettera minuscola iniziale
        URI uri = URI.create(base + "?client=" + sender + "&id=" + id);
        this.ws = HttpClient.newHttpClient()
            .newWebSocketBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .buildAsync(uri, new Listener())
            .join();
        // il Context invia subito lo stato corrente: e' il punto di partenza
        this.initial = nextState(TIMEOUT_MS);
    }

    public LifeState initialState() { return initial; }

    /* copia della storia ricevuta finora (non consuma la coda di sendAndAwait) */
    public List<LifeState> history() {
        synchronized (history) { return new ArrayList<>(history); }
    }

    /* istanti di arrivo, allineati a history() (da chiamare a canale fermo) */
    public List<Long> arrivals() {
        synchronized (history) { return new ArrayList<>(arrivals); }
    }

    @Override public String id() { return id; }

    @Override
    public void send(String dispatch) {
        String msgId = dispatch.substring(0, dispatch.indexOf('('));
        String msg = "msg(" + msgId + ",dispatch," + sender + "," + actor + ","
                   + dispatch + "," + msgNum.incrementAndGet() + ")";
        ws.sendText(msg, true).join();
    }

    @Override
    public LifeState sendAndAwait(String dispatch) {
        settle();                                // solo cio' che arriva DOPO l'invio
        send(dispatch);
        LifeState s = nextState(TIMEOUT_MS);
        if (s == null) {
            throw new AssertionError(id + ": nessun lifestate entro "
                                     + TIMEOUT_MS + " ms dopo " + dispatch);
        }
        return s;
    }

    /* scarta gli aggiornamenti ancora in arrivo (prodotti da comandi
       precedenti, anche di altri client) finche' il canale tace per QUIET_MS.
       Nessun limite sul numero (sotto traffico intenso la coda puo' contenere
       centinaia di stati), ma al massimo 30 s complessivi. */
    public void settle() {
        long deadline = System.currentTimeMillis() + 30_000;
        while (System.currentTimeMillis() < deadline && nextState(QUIET_MS) != null) { }
    }

    @Override
    public LifeState nextState(long timeoutMs) {
        try {
            return states.poll(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    @Override
    public void close() {
        try {
            ws.sendClose(WebSocket.NORMAL_CLOSURE, "bye").get(2, TimeUnit.SECONDS);
        } catch (Exception e) {
            ws.abort();
        }
    }

    /* riceve i frame di testo, ricompone i messaggi spezzati, conserva i lifestate */
    private final class Listener implements WebSocket.Listener {
        private final StringBuilder partial = new StringBuilder();

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            partial.append(data);
            if (last) {
                LifeState s = LifeState.parse(partial.toString());
                partial.setLength(0);
                if (s != null) {
                    synchronized (history) { history.add(s); arrivals.add(System.currentTimeMillis()); }
                    states.offer(s);
                }
            }
            webSocket.request(1);
            return null;
        }
    }
}
