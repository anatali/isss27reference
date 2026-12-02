package acceptance;
/*
 * -----------------------------------------------------------------------
 * Sprint1 · Test di accettazione contro il MODELLO DI PROGETTO (bozza)
 *     src/mapservice_project.qaktt  (ModelFor Project; da rinominare in .qak)
 *
 * Un test per ogni scenario di docs/scenari.md (D8: il committente vuole
 * un caso per ciascun comportamento della mappa). Valori a 2 decimali (Q6),
 * N <= 100 (Q5), cause di fallimento distinte (Q4).
 * I valori si confrontano come NUMERI: il servizio scrive 0.50, ma il payload
 * viaggia come termine Prolog e il client riceve 0.5 (prova dalla pagina del Context).
 * Gli ultimi test mandano la STESSA richiesta con protocolli diversi:
 * la risposta non deve cambiare (il modello non dipende dal protocollo).
 * -----------------------------------------------------------------------
 */
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.BeforeClass;
import org.junit.Test;

import unibo.basicomm23.interfaces.IApplMessage;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.utils.CommUtils;
import unibo.basicomm23.utils.ConnectionFactory;

public class TestMapserviceProject {

    static final String HOST = "localhost";
    static final String PORT = "8333";
    static final String DEST = "mapservice";
    static final long   T    = 5000;          // il client non attende oltre T (Q8)

    @BeforeClass
    public static void setup() {
        it.unibo.ctxmapservice.MainCtxmapserviceKt.main();
        CommUtils.delay(1500);
    }

    /* --- infrastruttura del test: richiesta e lettura della risposta --- */

    private static IApplMessage ask(Interaction conn, String args) throws Exception {
        IApplMessage req   = CommUtils.buildRequest("tester", "evallogistic", args, DEST);
        IApplMessage reply = conn.request(req);
        CommUtils.outyellow("TestMapserviceProject | " + args + " -> " + reply.msgContent());
        return reply;
    }
    private static IApplMessage ask(String args) throws Exception {
        return ask(ConnectionFactory.createClientSupport(ProtocolType.tcp, HOST, PORT), args);
    }
    /** done([0.7,0.42,...]) -> [0.7, 0.42, ...]. Due decimali (Q6): si confronta con una tolleranza minima. */
    private static List<Double> values(IApplMessage reply) {
        assertEquals("logisticdone", reply.msgId());
        String c = reply.msgContent();
        return Arrays.stream(c.substring(c.indexOf('[') + 1, c.lastIndexOf(']')).split(","))
                     .map(String::trim).map(Double::parseDouble).collect(Collectors.toList());
    }
    private static double last(List<Double> v, int k) { return v.get(v.size() - 1 - k); }
    private static final double EPS = 1e-9;
    private static void same(List<Double> expected, List<Double> actual) {
        assertEquals(expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) assertEquals(expected.get(i), actual.get(i), EPS);
    }
    private static void failsWith(String args, String cause) throws Exception {
        IApplMessage reply = ask(args);
        assertEquals("logisticfailed", reply.msgId());
        assertEquals("failed(" + cause + ")", reply.msgContent());
    }

    /* --- S1, S3-S7: i regimi ------------------------------------------- */

    @Test(timeout = T) public void s1_superstable() throws Exception {
        List<Double> v = values(ask("args(2.0,0.7,8)"));
        assertEquals(9, v.size());                                   // D10
        assertEquals(0.50, last(v, 0), EPS);
    }
    @Test(timeout = T) public void s3_extinction() throws Exception {
        List<Double> v = values(ask("args(0.5,0.5,20)"));
        assertEquals(21, v.size());
        assertEquals(0.00, last(v, 0), EPS);
    }
    @Test(timeout = T) public void s4_fixedPoint() throws Exception {
        assertEquals(0.64, last(values(ask("args(2.8,0.2,100)")), 0), EPS);
    }
    @Test(timeout = T) public void s5_periodTwo() throws Exception {
        List<Double> v = values(ask("args(3.2,0.2,100)"));
        same(List.of(0.51, 0.80), List.of(last(v, 1), last(v, 0)));
    }
    @Test(timeout = T) public void s6_periodFour() throws Exception {
        List<Double> v = values(ask("args(3.5,0.2,100)"));
        same(List.of(0.50, 0.87, 0.38, 0.83),
             List.of(last(v, 3), last(v, 2), last(v, 1), last(v, 0)));
    }
    @Test(timeout = T) public void s7_periodThreeInChaos() throws Exception {
        List<Double> v = values(ask("args(3.83,0.2,100)"));
        same(List.of(0.16, 0.50, 0.96), List.of(last(v, 2), last(v, 1), last(v, 0)));
    }

    /* --- S8-S10: caos e casi limite ------------------------------------ */

    @Test(timeout = T) public void s8_chaos() throws Exception {
        List<Double> v = values(ask("args(4.0,0.2,100)"));
        same(List.of(0.20, 0.64, 0.92, 0.29, 0.82, 0.59), v.subList(0, 6)); // primi passi
        for (double x : v) assertTrue("fuori da [0,1]: " + x, 0.0 <= x && x <= 1.0);
    }
    @Test(timeout = T) public void s9_zeroSteps() throws Exception {
        same(List.of(0.30), values(ask("args(2.0,0.3,0)")));
    }
    @Test(timeout = T) public void s10_degenerateStarts() throws Exception {
        assertEquals(0.00, last(values(ask("args(3.7,0.0,5)")), 0), EPS);
        assertEquals(0.00, last(values(ask("args(3.7,1.0,5)")), 0), EPS);
        same(List.of(0.50, 1.00, 0.00, 0.00), values(ask("args(4.0,0.5,3)")));
    }

    /* --- S2, S11: fallimenti con causa (Q4) ---------------------------- */

    @Test(timeout = T) public void s2_wrongR()      throws Exception { failsWith("args(-2.0,0.7,8)", "wrongr"); }
    @Test(timeout = T) public void s11_wrongX0()    throws Exception { failsWith("args(2.0,1.5,8)", "wrongx0"); }
    @Test(timeout = T) public void s11_wrongN()     throws Exception { failsWith("args(2.0,0.7,101)", "wrongn"); }
    @Test(timeout = T) public void s11_malformed()  throws Exception { failsWith("args(abc,0.7,8)", "malformed"); }

    /* --- stessa richiesta, protocolli diversi -------------------------- */

    @Test(timeout = T) public void sameAnswerOverCoap() throws Exception {
        Interaction coap = ConnectionFactory.createClientSupport(ProtocolType.coap, HOST + ":" + PORT, "ctxmapservice/mapservice");
        assertEquals(ask("args(2.0,0.7,8)").msgContent(), ask(coap, "args(2.0,0.7,8)").msgContent());
    }
    @Test(timeout = T) public void sameAnswerOverWs() throws Exception {
        Interaction ws = ConnectionFactory.createClientSupport(ProtocolType.ws, HOST + ":" + PORT, "ctxmapservice/mapservice");
        assertEquals(ask("args(2.0,0.7,8)").msgContent(), ask(ws, "args(2.0,0.7,8)").msgContent());
    }
}
