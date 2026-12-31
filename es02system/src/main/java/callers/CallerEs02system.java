package callers;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import unibo.basicomm23.coap.CoapConnection;
import unibo.basicomm23.interfaces.IApplMessage;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.utils.CommUtils;
import unibo.basicomm23.utils.ConnectionFactory;

/*
 * ============================================================================
 * CallerEs02system - un cliente "alieno" (non qak) del sistema es02system
 * ----------------------------------------------------------------------------
 * Chiede la temperatura della stanza nell'unita' U (Request gettemp : gettemp(U), Reply temp : temp(T,U))
 * con il protocollo scelto, usando l'astrazione Interaction di unibo.basicomm23:
 *
 *   tcp   request su localhost:8030:  msg(gettemp,request,<cliente>,roomtemp,gettemp(celsius),N)
 *   ws    request su ws://localhost:8030/, stesso messaggio
 *   coap  request come PUT sulla risorsa coap://localhost:8030/ctxes02/roomtemp:
 *         la risposta arriva nella risposta CoAP
 *   mqtt  il Context ctxes02 NON e' collegato a un broker (mancano mqttBroker e +mqtt)
 *
 * TRE PARTI
 *   singola      un cliente, una richiesta per ciascuna unita': celsius, fahrenheit, kelvin
 *   concorrenti  N clienti contemporanei, ciascuno con la propria connessione e il proprio nome
 *                (cliente1 ... clienteN). Per ciascuno si stampa la risposta, a chi e' indirizzata
 *                e dopo quanto tempo arriva: l'attore serve una richiesta alla volta, quindi i tempi
 *                crescono (circa 300 ms per lettura); ognuno riceve il valore misurato quando la SUA
 *                richiesta e' stata elaborata, nell'unita' che ha chiesto (a rotazione fra le tre).
 *   errate       domande che non rispettano il contratto: gettemp(rankine), gettemp(U), gettemp(a,b).
 *                Con System -check il Context le rifiuta con requestfailed(gettemp,CAUSA), prima
 *                che arrivino all'attore.
 *   Il registro del servizio (logs/app_es02system.log) riporta chi ha chiesto e che cosa ha ricevuto.
 *
 * Esecuzione (sistema attivo con gradlew run):
 *     java callers.CallerEs02system                          menu; singola, concorrenti (N=5), errate
 *     java callers.CallerEs02system ws                       protocollo; tutte le parti
 *     java callers.CallerEs02system tcp errate               solo le domande errate
 *     java callers.CallerEs02system tcp singola              solo la richiesta singola
 *     java callers.CallerEs02system coap concorrenti 8       solo i clienti contemporanei, N=8
 * ============================================================================
 */
public class CallerEs02system {
	private static final String NAME  = "calleres02system";
	private static final String HOST  = "localhost";
	private static final String PORT  = "8030";
	private static final String CTX   = "ctxes02";
	private static final String ACTOR = "roomtemp";
	private static final int    TOUT  = 10000;   //ms massimi di attesa di una risposta

	private final ProtocolType protocol;

	public CallerEs02system(ProtocolType protocol) {
		this.protocol = protocol;
	}

	/* ------------------------------------------------------------------ */

	private static final String[] UNITA = { "celsius", "fahrenheit", "kelvin" };

	public void singola() throws Exception {
		titolo("RICHIESTA SINGOLA, nelle tre unita'");
		for (String u : UNITA) stampa(NAME, chiedi(NAME, "gettemp(" + u + ")"));
	}

	public void errate() throws Exception {
		titolo("RICHIESTE ERRATE (fuori dal contratto)");
		for (String c : new String[] { "gettemp(rankine)", "gettemp(U)", "gettemp(a,b)" }) {
			CommUtils.outyellow(NAME + " | invio " + c);
			stampa(NAME, chiedi(NAME, c));
		}
	}

	public void concorrenti(int n) throws Exception {
		titolo("RICHIESTE CONCORRENTI: " + n + " clienti");
		ExecutorService ex = Executors.newFixedThreadPool(n);
		List<Future<Esito>> futuri = new ArrayList<>();
		for (int i = 1; i <= n; i++) {
			final String cliente = "cliente" + i;
			final String unita   = UNITA[i % UNITA.length];
			futuri.add(ex.submit(() -> chiedi(cliente, "gettemp(" + unita + ")")));
		}
		for (int i = 1; i <= n; i++) stampa("cliente" + i, futuri.get(i - 1).get());
		ex.shutdown();
	}

	/* ------------------------------------------------------------------ */

	static class Esito { IApplMessage risposta; long ms; String errore; }

	/* una richiesta gettemp a nome di 'cliente', con una connessione propria */
	private Esito chiedi(String cliente, String contenuto) {
		Esito e = new Esito();
		Interaction conn = null;
		long t0 = System.currentTimeMillis();
		try {
			conn = connetti();
			if (conn == null) { e.errore = "connessione non riuscita: il sistema e' attivo (gradlew run)?"; return e; }
			e.risposta = conn.request(CommUtils.buildRequest(cliente, "gettemp", contenuto, ACTOR), TOUT);
		} catch (Exception ex) {
			e.errore = ex.getMessage();
		} finally {
			e.ms = System.currentTimeMillis() - t0;
			try { if (conn != null) conn.close(); } catch (Exception ex) { /* chiusura */ }
		}
		return e;
	}

	private Interaction connetti() throws Exception {
		switch (protocol) {
			case tcp:  return ConnectionFactory.createClientSupport(ProtocolType.tcp, HOST, PORT);
			case ws:   return ConnectionFactory.createClientSupport(ProtocolType.ws, HOST + ":" + PORT, "");
			case coap:
				Interaction c = ConnectionFactory.createClientSupport(ProtocolType.coap, HOST + ":" + PORT + "/" + CTX + "/" + ACTOR, "");
				if (c != null) ((CoapConnection) c).getClient().setTimeout((long) TOUT);
				return c;
			default:   return null;
		}
	}

	private void stampa(String cliente, Esito e) {
		if (e.errore != null || e.risposta == null)
			CommUtils.outred(NAME + " | " + cliente + " | nessuna risposta (" + e.errore + ") dopo " + e.ms + " ms");
		else
			CommUtils.outmagenta(NAME + " | " + cliente + " | " + e.risposta.msgContent()
					+ "  da=" + e.risposta.msgSender() + "  destinatario=" + e.risposta.msgReceiver() 
					+ "  dopo " + e.ms + " ms");
	}

	private void titolo(String t) { CommUtils.outyellow(NAME + " | ---------- " + t + " ----------"); }

	private static ProtocolType scegli(String s) {
		if (s == null) {
			System.out.println("Protocollo:  1) tcp   2) ws   3) coap   4) mqtt");
			System.out.print("scelta [1]: ");
			String line = new Scanner(System.in).nextLine().trim();
			s = line.isEmpty() ? "1" : line;
		}
		switch (s.toLowerCase()) {
			case "1": case "tcp":  return ProtocolType.tcp;
			case "2": case "ws":   return ProtocolType.ws;
			case "3": case "coap": return ProtocolType.coap;
			case "4": case "mqtt": return ProtocolType.mqtt;
			default:  return null;
		}
	}

	public static void main(String[] args) {
		ProtocolType p = scegli(args.length > 0 ? args[0] : null);
		if (p == null) { CommUtils.outred(NAME + " | protocollo non riconosciuto"); return; }
		if (p == ProtocolType.mqtt) {
			CommUtils.outred(NAME + " | il Context ctxes02 non e' collegato a un broker MQTT: "
					+ "nel modello mancano mqttBroker e +mqtt. Nulla da fare con questo protocollo.");
			return;
		}
		String parte = args.length > 1 ? args[1].toLowerCase() : "tutte";   //singola | concorrenti | errate | tutte
		int n = args.length > 2 ? Integer.parseInt(args[2]) : 5;
		CallerEs02system caller = new CallerEs02system(p);
		CommUtils.outblue(NAME + " | protocollo " + p);
		try {
			if (parte.equals("tutte") || parte.equals("singola"))     caller.singola();
//			if (parte.equals("tutte") || parte.equals("concorrenti")) caller.concorrenti(n);
//			if (parte.equals("tutte") || parte.equals("errate"))      caller.errate();
		} catch (Exception e) {
			CommUtils.outred(NAME + " | errore: " + e.getMessage());
		}
		System.exit(0);   //chiude i thread dei supporti (WebSocket, CoAP)
	}
}
