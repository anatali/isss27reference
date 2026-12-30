package es00system;

import static org.junit.Assert.*;

import org.junit.BeforeClass;
import org.junit.Test;

import unibo.basicomm23.http.HttpConnection;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.utils.ConnectionFactory;

/*
 * Es00systemTest2 - gli stessi test di Es00systemTest, ma con il supporto HTTP di unibo.basicomm23
 * (HttpConnection.get, aggiunto nel dicembre 2026) invece di java.net.HttpURLConnection.
 *
 * Affermazioni ricavate dal MODELLO (src/es00system.qak), verificabili da fuori:
 *   1. esiste un nodo su localhost:8010 (Context ctxes00);
 *   2. il sistema si chiama es00system e contiene l'attore hello nel Context ctxes00;
 *   3. la scheda dell'esempio (es00system.html) e' servita dal sistema;
 *   4. una risorsa che il sistema non ha produce 404.
 * La connessione si crea con ConnectionFactory come per gli altri protocolli; get e getStatus
 * non fanno parte di Interaction (forward/request/reply), quindi serve il cast a HttpConnection.
 */
public class Es00systemTest2 {
    static final String HOST = "localhost";
    static final int    PORT = 8010;
    static HttpConnection http;

    @BeforeClass
    public static void avviaSistema() throws Exception {
        if( ! portaAperta() ) {
            Thread t = new Thread( () -> it.unibo.ctxes00.MainCtxes00Kt.main() );
            t.setDaemon(true);
            t.start();
        }
        long fine = System.currentTimeMillis() + 15000;
        while( ! portaAperta() && System.currentTimeMillis() < fine ) Thread.sleep(200);
        assertTrue("il Context ctxes00 non e' attivo su " + PORT, portaAperta());

        Interaction conn = ConnectionFactory.createClientSupport(ProtocolType.http, HOST + ":" + PORT, "");
        assertNotNull("connessione HTTP non creata", conn);
        http = (HttpConnection) conn;
    }

    static boolean portaAperta() {
        try( java.net.Socket s = new java.net.Socket(HOST, PORT) ) { 
        	return true; 
        } catch( Exception e ) { return false; }
    }

    @Test
    public void ilNodoEsiste() throws Exception {
        assertEquals( 200, http.getStatus("/") );
        assertTrue( http.get("/").toLowerCase().contains("<html") );
    }

    @Test
    public void ilSistemaEQuelloDelModello() throws Exception {
        String info = http.get("/info.json");
        assertTrue( info, info.contains("es00system") );
        assertTrue( info, info.contains("ctxes00") );
        assertTrue( info, info.contains("hello") );
    }

    @Test
    public void laSchedaEServitaDalSistema() throws Exception {
        assertTrue( http.get("/es00system.html").contains("Es00") );
    }

    @Test
    public void unaRisorsaInesistenteDa404() throws Exception {
        assertEquals( 404, http.getStatus("/nonesiste.html") );
    }
}
