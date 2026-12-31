package es03system;

import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.californium.core.CoapClient;
import org.eclipse.californium.core.CoapResponse;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import unibo.basicomm23.coap.CoapConnection;
import unibo.basicomm23.interfaces.IApplMessage;
import unibo.basicomm23.msg.ApplMessage;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.mqtt.MqttConnection;
import unibo.basicomm23.utils.ConnectionFactory;

/*
 * ============================================================================
 * Es03systemTest - test derivati dal MODELLO (src/es03system.qak), non dal codice.
 * ----------------------------------------------------------------------------
 * Il test guarda il sistema DA FUORI, come un osservatore qualsiasi: riceve le notizie dal broker
 * MQTT, legge lo stato osservabile dell'accumulatore (CoAP) e il registro logs/app_es03system.log,
 * in cui ogni attore scrive una riga per ogni lettura emessa o ricevuta.
 *
 * Dal modello:
 *   Event temperature : temperature(T,N)      emessa con emit dal termometro, ogni 400 ms
 *   Event mean        : mean(M,K)             emessa con emitlocalstream dall'accumulatore, ogni 5 letture
 *   mqttBroker "localhost" : 1883 eventTopic "es03events"
 *
 *   1. fuori dal sistema le letture arrivano attraverso il broker, sul topic es03events_out, tutte e
 *      nell'ordine in cui sono emesse; il flusso mean NON esce dal Context;
 *   2. un osservatore che e' sempre pronto (display, accumulator) riceve tutte le letture; lo stato
 *      dell'accumulatore, stats(K,Media,Min,Max), e' osservabile con CoAP;
 *   3. il flusso mean arriva a chi si e' iscritto all'accumulatore (display), con i valori emessi;
 *   4. un osservatore che si riposa (slowobs: 1.5 s senza ascoltare) PERDE letture: un evento che
 *      arriva quando l'automa non lo attende viene scartato;
 *   5. un osservatore che lavora lentamente (laggard: 1.5 s per lettura) NON perde letture, ma resta
 *      sempre piu' indietro: gli eventi lo aspettano nella coda dell'attore.
 *
 * Il test 1 richiede il broker su localhost:1883 (docker compose up -d broker); gli altri no: senza
 * broker il sistema funziona, e il termometro segnala a ogni emit che non riesce a pubblicare.
 *
 * JUnit in breve: i metodi @Test sono i casi di prova; @BeforeClass si esegue una sola volta, prima
 * di tutti i casi; assertTrue / assertEquals fanno fallire il caso, con il messaggio indicato, se la
 * condizione non vale. @FixMethodOrder(NAME_ASCENDING) esegue i casi in ordine alfabetico (t1 ... t5):
 * qui l'ordine conta, perche' i casi successivi trovano nel registro piu' letture dei precedenti.
 * ============================================================================
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class Es03systemTest {
    static final String HOST    = "localhost";
    static final int    PORT    = 8040;                       //porta del Context ctxes03 (dal modello)
    static final String BROKER  = "tcp://localhost:1883";     //mqttBroker del modello
    static final String TOPIC   = "es03events_out";           //eventTopic + "_out": gli eventi emessi verso l'esterno
    static final int    PERIODO = 400;                        //ms fra due letture (whenTime 400)
    static final String LOG     = "logs/app_es03system.log";  //il registro (logback.xml)

    /*
     * Avvio del sistema, una volta sola (come in Es02systemTest).
     * Se il Context e' gia' attivo lo si usa com'e'; altrimenti lo si avvia in questa JVM, in un thread
     * daemon. La porta si apre prima che il termometro abbia eseguito lo stato s0, che svuota il
     * registro: la breve attesa finale evita che s0 cancelli righe gia' scritte.
     */
    @BeforeClass
    public static void avviaSistema() throws Exception {
        if( ! portaAperta(HOST, PORT) ) {
            Thread t = new Thread( () -> it.unibo.ctxes03.MainCtxes03Kt.main() );
            t.setDaemon(true);
            t.start();
        }
        long fine = System.currentTimeMillis() + 15000;
        while( ! portaAperta(HOST, PORT) && System.currentTimeMillis() < fine ) Thread.sleep(200);
        assertTrue("il Context ctxes03 non e' attivo su " + PORT, portaAperta(HOST, PORT));
        Thread.sleep(500);
    }

    static boolean portaAperta(String host, int port) {
        try( java.net.Socket s = new java.net.Socket(host, port) ) { return true; } catch( Exception e ) { return false; }
    }

    /*
     * Le letture registrate da un attore, nell'ordine del registro: i numeri N di temperature(T,N).
     * Il termometro scrive  "actor thermometer | emit temperature(T,N)", gli osservatori
     * "actor <nome> | temperature(T,N)" (l'accumulatore aggiunge "-> stats(...)").
     */
    static List<Integer> letture(String attore) throws Exception {
        Pattern p = Pattern.compile("actor " + attore + " \\| (?:emit )?temperature\\([^,]+,(\\d+)\\)");
        List<Integer> ns = new ArrayList<>();
        for( String riga : Files.readAllLines(Paths.get(LOG)) ){
            Matcher m = p.matcher(riga);
            if( m.find() ) ns.add( Integer.parseInt(m.group(1)) );
        }
        return ns;
    }

    /* le righe del registro di un attore che contengono il testo indicato */
    static List<String> righe(String attore, String testo) throws Exception {
        List<String> r = new ArrayList<>();
        for( String riga : Files.readAllLines(Paths.get(LOG)) )
            if( riga.contains("actor " + attore + " | ") && riga.contains(testo) ) r.add( riga.substring(riga.indexOf("actor ")) );
        return r;
    }

    /* attende che il termometro abbia emesso almeno n letture (al piu' n periodi e qualche secondo) */
    static void attendiLetture(int n) throws Exception {
        long fine = System.currentTimeMillis() + (long) n * PERIODO + 5000;
        while( letture("thermometer").size() < n && System.currentTimeMillis() < fine ) Thread.sleep(PERIODO);
        assertTrue("il termometro non ha emesso " + n + " letture", letture("thermometer").size() >= n);
    }

    /*
     * 1. Un osservatore alieno, collegato al broker, riceve le letture.
     * Il broker e' un intermediario: l'alieno non conosce il Context (ne' host ne' porta), conosce solo
     * il broker e il nome del topic. MqttConnection (unibo.basicomm23) si collega al broker; la callback
     * messageArrived riceve ogni messaggio pubblicato sul topic, in un thread di paho (la libreria MQTT):
     * per questo la lista e' sincronizzata.
     * Si raccolgono i messaggi per 4.5 s (circa 11 letture, quindi almeno due medie emesse nel Context)
     * e si controlla che siano eventi temperature del termometro, con N consecutivi, e che fra essi non
     * ci sia nessun mean: emitlocalstream non esce dal Context.
     */
    @Test
    public void t1_unAlienoRiceveLeLettureDalBroker() throws Exception {
        assertTrue("broker MQTT non raggiungibile su localhost:1883: avviarlo con  docker compose up -d broker",
                   portaAperta("localhost", 1883));
        List<IApplMessage> ricevuti = Collections.synchronizedList(new ArrayList<>());
        MqttConnection mqtt = new MqttConnection("alienotest" + System.currentTimeMillis(), BROKER);
        mqtt.subscribe(TOPIC, new MqttCallback() {
            public void messageArrived(String topic, MqttMessage msg) { ricevuti.add( new ApplMessage(msg.toString()) ); }
            public void connectionLost(Throwable cause) { }
            public void deliveryComplete(IMqttDeliveryToken token) { }
        });
        int mediePrima = righe("accumulator", "emitlocalstream mean").size();
        Thread.sleep(4500);
        mqtt.disconnect();
        int medieDurante = righe("accumulator", "emitlocalstream mean").size() - mediePrima;

        List<IApplMessage> visti = new ArrayList<>(ricevuti);
        assertTrue("ricevute solo " + visti.size() + " letture in 4.5 s", visti.size() >= 8);
        int precedente = -1;
        for( IApplMessage m : visti ){
            assertTrue(m.toString(), m.isEvent());
            assertEquals(m.toString(), "temperature", m.msgId());        //nessun mean: il flusso non esce
            assertEquals(m.toString(), "thermometer", m.msgSender());
            int n = Integer.parseInt( m.msgContent().replaceAll(".*,(\\d+)\\)$", "$1") );
            if( precedente > 0 ) assertEquals("lettura mancante o fuori ordine dopo " + precedente, precedente + 1, n);
            precedente = n;
        }
        assertTrue("nessuna media emessa durante l'osservazione: il controllo sul flusso mean non dice nulla", medieDurante >= 1);
    }

    /*
     * 2. Gli osservatori sempre pronti ricevono tutto; lo stato dell'accumulatore e' osservabile.
     * display e accumulator tornano subito nello stato idle, che attende temperature: ricevono tutte
     * le letture emesse, nell'ordine. Si escludono le ultime due emesse, che possono essere ancora in
     * viaggio quando si legge il registro.
     * Lo stato stats(K,Media,Min,Max) si legge con un GET CoAP della risorsa dell'attore (updateResource):
     * K e' il numero di letture accumulate.
     */
    @Test
    public void t2_chiESempreProntoRiceveTutto() throws Exception {
        attendiLetture(15);
        List<Integer> emesse = letture("thermometer");
        List<Integer> attese = emesse.subList(0, emesse.size() - 2);
        for( String oss : new String[]{ "display", "accumulator" } ){
            List<Integer> ricevute = letture(oss);
            assertTrue(oss + " non ha ricevuto tutte le letture: " + ricevute, ricevute.size() >= attese.size());
            assertEquals(oss + ": letture diverse da quelle emesse", attese, ricevute.subList(0, attese.size()));
        }
        CoapClient coap = ((CoapConnection) ConnectionFactory.createClientSupport(
                ProtocolType.coap, HOST + ":" + PORT + "/ctxes03/accumulator", "")).getClient();
        coap.setTimeout(3000L);
        CoapResponse r = coap.get();
        assertNotNull("nessuna risposta CoAP dall'accumulatore", r);
        String stato = r.getResponseText();
        assertTrue(stato, stato.matches("stats\\(\\d+,[-0-9.]+,[-0-9.]+,[-0-9.]+\\)"));
        int k = Integer.parseInt( stato.replaceAll("stats\\((\\d+),.*", "$1") );
        assertTrue("stats riporta " + k + " letture, il termometro ne ha emesse almeno " + attese.size(), k >= attese.size());
    }

    /*
     * 3. Il flusso mean arriva a chi si e' iscritto.
     * display si iscrive all'accumulatore (subscribeTo nello stato s0) e riceve ogni media emessa, con
     * lo stesso valore: le righe "mean(M,K)" dell'accumulatore e del display coincidono.
     * Gli altri osservatori non sono iscritti: il loro automa non prevede mean, e il test 1 ha mostrato
     * che il flusso non arriva al broker.
     */
    @Test
    public void t3_ilFlussoArrivaSoloAgliIscritti() throws Exception {
        List<String> emesse = new ArrayList<>();
        for( String r : righe("accumulator", "emitlocalstream mean(") ) emesse.add( r.substring(r.indexOf("mean(")) );
        Thread.sleep(200);    //l'ultima media puo' essere ancora in viaggio
        List<String> ricevute = new ArrayList<>();
        for( String r : righe("display", "| mean(") ) ricevute.add( r.substring(r.indexOf("mean(")) );
        assertTrue("nessuna media emessa", emesse.size() >= 2);
        assertEquals("display non ha ricevuto le medie emesse", emesse, ricevute.subList(0, emesse.size()));
        for( String m : emesse )    //le medie arrivano ogni 5 letture
            assertTrue(m, Integer.parseInt( m.replaceAll("mean\\([^,]+,(\\d+)\\)", "$1") ) % 5 == 0);
    }

    /*
     * 4. Un osservatore che si riposa perde letture.
     * slowobs, dopo ogni lettura, passa 1.5 s nello stato rest, che ha solo la transizione whenTime:
     * le letture che arrivano in quel tempo non sono attese e l'infrastruttura le scarta (per i comandi
     * e le domande, invece, le accantonerebbe). Con una lettura ogni 400 ms ne riceve circa una su quattro.
     * Le letture ricevute sono comunque in ordine crescente.
     */
    @Test
    public void t4_chiSiRiposaPerdeLetture() throws Exception {
        int emesse = letture("thermometer").size();
        List<Integer> ricevute = letture("slowobs");
        for( int i = 1; i < ricevute.size(); i++ )
            assertTrue("fuori ordine: " + ricevute, ricevute.get(i) > ricevute.get(i-1));
        assertTrue("slowobs non ha ricevuto letture", ricevute.size() >= 2);
        assertTrue("slowobs ha ricevuto " + ricevute.size() + " letture su " + emesse + ": dovrebbe perderne piu' della meta'",
                   ricevute.size() * 2 < emesse);
        System.out.println("Es03systemTest | slowobs: " + ricevute.size() + " letture ricevute su " + emesse + " emesse " + ricevute);
    }

    /*
     * 5. Un osservatore che lavora lentamente resta sempre piu' indietro.
     * laggard torna subito nello stato idle, quindi ogni lettura e' attesa; ma per ciascuna impiega 1.5 s
     * (delay), mentre ne arriva una ogni 400 ms: le altre aspettano nella coda dell'attore. Non ne perde
     * nessuna (le N ricevute sono 1, 2, 3, ... consecutive), ma il ritardo (ultima emessa - ultima
     * ricevuta) cresce nel tempo: misurato due volte a 3 s di distanza, la seconda e' maggiore.
     */
    @Test
    public void t5_chiLavoraLentoRestaIndietro() throws Exception {
        List<Integer> ricevute = letture("laggard");
        assertTrue("laggard non ha ricevuto letture", ricevute.size() >= 2);
        for( int i = 1; i < ricevute.size(); i++ )
            assertEquals("laggard ha perso una lettura: " + ricevute, ricevute.get(i-1) + 1, (int) ricevute.get(i));
        int ritardo1 = ultima("thermometer") - ultima("laggard");
        Thread.sleep(3000);
        int ritardo2 = ultima("thermometer") - ultima("laggard");
        System.out.println("Es03systemTest | laggard: ritardo " + ritardo1 + " letture, dopo 3 s " + ritardo2);
        assertTrue("il ritardo non cresce: " + ritardo1 + " -> " + ritardo2, ritardo2 > ritardo1);
    }

    static int ultima(String attore) throws Exception {
        List<Integer> ns = letture(attore);
        return ns.isEmpty() ? 0 : ns.get(ns.size() - 1);
    }
}
