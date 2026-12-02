package acceptance;
/*
 * -----------------------------------------------------------------------
 * Sprint1 · Test di accettazione contro il MODELLO DI ANALISI (bozza)
 *     src/mapservice_sprint1.qaktt  (ModelFor Analysis; da rinominare in .qak)
 *
 *   Request evallogistic   : args(R,X0,N)                      // D4
 *   Reply   logisticdone   : done(V)        V = [x0,...,xN]     // D2 a, D10
 *   Reply   logisticfailed : failed(CAUSE)  wrongparams | ...   // D7, D11, Q4
 *
 * Rispetto a TestMapserviceContract (Sprint0):
 *   - l'oracolo di S1 e' attivo (9 valori, l'ultimo vale 0.5);
 *   - S2 diventa verde: la validazione e' modellata;
 *   - si aggiungono S9 (N = 0) e una richiesta malformata (Q4).
 * I comportamenti del dominio (S3-S8, S10) sono verificati da
 * domain.LogisticMapTest, senza rete: qui basta un caso per il contratto.
 * -----------------------------------------------------------------------
 */
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import unibo.basicomm23.interfaces.IApplMessage;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.utils.CommUtils;
import unibo.basicomm23.utils.ConnectionFactory;

public class TestMapserviceAnalysis {

    static final String HOST = "localhost";
    static final String PORT = "8333";
    static final String DEST = "mapservice";
    static final long   T    = 5000;          // <T> provvisorio (D7)
    static final double EPS  = 1e-6;          // assunzione su D8

    private static Interaction conn;

    @BeforeClass
    public static void setup() throws Exception {
        it.unibo.ctxmapservice.MainCtxmapserviceKt.main();
        CommUtils.delay(1000);
        conn = ConnectionFactory.createClientSupport23(ProtocolType.tcp, HOST, PORT);
        assertNotNull("connessione a " + HOST + ":" + PORT, conn);
    }

    @AfterClass
    public static void down() {
        try { conn.close(); } catch (Exception ignored) { }
    }

    private IApplMessage ask(String args) throws Exception {
        IApplMessage req = CommUtils.buildRequest("tester", "evallogistic", args, DEST);
        IApplMessage reply = conn.request(req);
        CommUtils.outyellow("TestMapserviceAnalysis | " + args + " -> " + reply.msgContent());
        return reply;
    }

    /** done([x0,...,xN]) -> lista di double. La forma del testo e' una scelta del sistema (Q6). */
    static List<Double> values(IApplMessage reply) {
        String c = reply.msgContent().trim();
        String list = c.substring(c.indexOf('[') + 1, c.lastIndexOf(']'));
        return Arrays.stream(list.split(","))
                     .map(String::trim).map(Double::parseDouble)
                     .collect(Collectors.toList());
    }

    @Test(timeout = T)                                   // S1
    public void s1_valuesAreReturned() throws Exception {
        IApplMessage reply = ask("args(2.0,0.7,8)");
        assertEquals("logisticdone", reply.msgId());
        List<Double> v = values(reply);
        assertEquals(9, v.size());                       // D10: N+1
        assertEquals(0.5, v.get(8), EPS);                // punto fisso 1 - 1/r
    }

    @Test(timeout = T)                                   // S2 · D11
    public void s2_outOfRangeGetsFailed() throws Exception {
        IApplMessage reply = ask("args(-2.0,0.7,8)");
        assertEquals("logisticfailed", reply.msgId());
        assertEquals("failed(wrongparams)", reply.msgContent());
    }

    @Test(timeout = T)                                   // S9 · D10
    public void s9_zeroStepsGivesOnlyX0() throws Exception {
        assertEquals(List.of(0.3), values(ask("args(2.0,0.3,0)")));
    }

    @Test(timeout = T)                                   // Q4: stessa causa di S2, finche' il committente non decide
    public void malformedRequestGetsFailed() throws Exception {
        IApplMessage reply = ask("args(abc,0.7,8)");
        assertEquals("logisticfailed", reply.msgId());
    }
}
