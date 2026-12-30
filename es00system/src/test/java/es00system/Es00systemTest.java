package es00system;

import static org.junit.Assert.*;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.junit.BeforeClass;
import org.junit.Test;

/*
 * Es00 - test derivati dal MODELLO (src/es00system.qak), non dal codice.
 *
 * Dal modello si ricavano tre affermazioni verificabili da fuori:
 *   1. esiste un nodo su localhost:8010 (Context ctxes00);
 *   2. il sistema si chiama es00system e contiene l'attore hello nel Context ctxes00;
 *   3. il contratto e' vuoto: il sistema non accetta alcun messaggio applicativo.
 * Il test avvia il sistema nella stessa JVM (MainCtxes00Kt) e lo interroga come
 * farebbe un cliente qualsiasi: via HTTP (/info.json), sulla porta del Context.
 */
public class Es00systemTest {
    static final String HOST = "localhost";
    static final int    PORT = 8010;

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
    }

    static boolean portaAperta() {
        try( Socket s = new Socket(HOST, PORT) ) { return true; } catch( Exception e ) { return false; }
    }

    static String get(String path) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL("http://" + HOST + ":" + PORT + path).openConnection();
        c.setConnectTimeout(3000);
        c.setReadTimeout(5000);
        assertEquals("GET " + path, 200, c.getResponseCode());
        try( InputStream in = c.getInputStream() ) { return new String(in.readAllBytes(), StandardCharsets.UTF_8); }
    }

    @Test
    public void ilNodoEsiste() throws Exception {
        assertTrue( get("/").toLowerCase().contains("<html") );
    }

    @Test
    public void ilSistemaEQuelloDelModello() throws Exception {
        String info = get("/info.json");
        assertTrue( info, info.contains("es00system") );
        assertTrue( info, info.contains("ctxes00") );
        assertTrue( info, info.contains("hello") );
    }

    @Test
    public void laSchedaEServitaDalSistema() throws Exception {
        assertTrue( get("/es00system.html").contains("Es00") );
    }
}
