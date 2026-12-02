package acceptance;
/*
 * -----------------------------------------------------------------------
 * Test di accettazione scritti contro il CONTRATTO del modello (slide 24)
 *     src/mapservice_requisiti.qak   (ModelFor Requirements)
 *
 *   Request evallogistic   : args(R,X0,N)                         // D4
 *   Reply   logisticdone   : done(TODO)    for evallogistic       // S1, TODO
 *   Reply   logisticfailed : failed(CAUSE) for evallogistic       // D7, D11, S2
 *   Context ctxmapservice ip [host="localhost" port=8333]         // D3
 *
 * I test usano solo cio' che il modello dichiara (nomi dei messaggi,
 * struttura del payload, destinatario, Context): restano validi quando
 * il comportamento fittizio verra' sostituito da quello reale.
 *
 * Sono test del CONTRATTO, non del DOMINIO: verificano messaggi, tempi
 * ed errori. L'unico valore atteso (0.5 per r = 2) e' un campione noto.
 * I test sul comportamento della mappa al variare di r (punto fisso,
 * oscillazioni periodiche, caos) e il criterio di correttezza (D8)
 * verranno dopo l'analisi del dominio (Sprint1).
 *
 * Esito atteso contro il modello dei requisiti:
 *   t1_validRequestGetsDone        VERDE
 *   t2_successPayloadIsPlaceholder VERDE  (D2 (a): diventera' ROSSO quando il modello dichiarera' i valori)
 *   t3_invalidRequestGetsFailed    ROSSO  (S2: la validazione non e' ancora modellata)
 * -----------------------------------------------------------------------
 */
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import unibo.basicomm23.interfaces.IApplMessage;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.utils.CommUtils;
import unibo.basicomm23.utils.ConnectionFactory;

public class TestMapserviceContract {

    static final String HOST = "localhost";   // dal Context del modello
    static final String PORT = "8333";        // dal Context del modello
    static final String DEST = "mapservice";  // la facade: unico destinatario per i client
    static final long   T    = 5000;          // <T> di S1/S2, in ms: valore provvisorio (D7)

    private static Interaction conn;

    @BeforeClass
    public static void setup() throws Exception {
        // Avvia il Context generato dal modello (stesso schema di firstprj27).
        // Se il Context e' gia' avviato a parte (./gradlew run), commentare la riga seguente.
        it.unibo.ctxmapservice.MainCtxmapserviceKt.main();
        CommUtils.delay(1000);   // attesa dell'attivazione del Context
        conn = ConnectionFactory.createClientSupport23(ProtocolType.tcp, HOST, PORT);
        assertNotNull("connessione a " + HOST + ":" + PORT, conn);
    }

    @AfterClass
    public static void down() {
        try { conn.close(); } catch (Exception ignored) { }
    }

    private IApplMessage ask(String args) throws Exception {
        IApplMessage req = CommUtils.buildRequest("tester", "evallogistic", args, DEST);
        CommUtils.outyellow("TestMapserviceContract | request=" + req);
        IApplMessage reply = conn.request(req);
        CommUtils.outyellow("TestMapserviceContract | reply=" + reply);
        return reply;
    }

    /**
     * S1 (caso normale). r=2, x0=0.7, N=8: la risposta e' predicibile senza calcolatore,
     * perche' per 1 < r <= 3 la mappa converge al punto fisso 1 - 1/r = 0.5.
     * A questo punto il contratto fissa solo il TIPO di esito: successo, entro T.
     */
    @Test(timeout = T)
    public void t1_validRequestGetsDone() throws Exception {
        IApplMessage reply = ask("args(2.0,0.7,8)");
        assertEquals("logisticdone", reply.msgId());
        // D2 (a): l'esito di successo contiene i valori. Quando il modello
        // li dichiarera' al posto di done(TODO), si aggiungera' l'oracolo (D10):
        //   assertEquals(9,   valori.length);            // N+1 valori
        //   assertEquals(0.5, valori[8], 1e-6);          // punto fisso 1 - 1/r
    }

    /**
     * Il contenuto dell'esito di successo e' il segnaposto dichiarato nel modello.
     * Il test rende visibile il TODO: fallira' (volutamente) quando il modello dichiarera'
     * i valori previsti da D2 (a),
     * ricordando di sostituirlo con l'asserzione sul contenuto reale.
     */
    @Test(timeout = T)
    public void t2_successPayloadIsPlaceholder() throws Exception {
        IApplMessage reply = ask("args(2.0,0.7,8)");
        assertEquals("done(todo)", reply.msgContent());
    }

    /**
     * S2 (parametri non validi). r=-2 e' fuori da (0,4] (D11): atteso un fallimento, entro T (D7).
     * Contro il modello dei requisiti questo test e' ROSSO: serve risponde sempre logisticdone.
     * Il rosso misura la distanza fra cio' che esiste e cio' che e' richiesto.
     */
    @Test(timeout = T)
    public void t3_invalidRequestGetsFailed() throws Exception {
        IApplMessage reply = ask("args(-2.0,0.7,8)");
        assertEquals("logisticfailed", reply.msgId());
        assertTrue("failed(CAUSE) atteso, ricevuto " + reply.msgContent(),
                   reply.msgContent().startsWith("failed("));
    }
}
