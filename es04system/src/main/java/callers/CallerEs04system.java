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
 * CallerEs04system - un cliente "alieno" (non qak) del sistema es04system
 * ----------------------------------------------------------------------------
 * Lo stesso cliente di Es02 (CallerEs02system), con la porta e i nomi di es04system, piu' due parti nuove.
 * Il servizio, da fuori, e' quello di Es02 piu' una domanda: le parti di Es02 funzionano invariate.
 *
 *   tcp   request su localhost:8050:  msg(gettemp,request,<cliente>,roomtemp,gettemp(celsius),N)
 *   ws    request su ws://localhost:8050/, stesso messaggio
 *   coap  request come PUT sulla risorsa coap://localhost:8050/ctxes04/roomtemp
 *   mqtt  il Context ctxes04 NON e' collegato a un broker
 *
 * CINQUE PARTI
 *   singola      (Es02) un cliente, una richiesta per ciascuna unita'
 *   concorrenti  (Es02) N clienti contemporanei, ciascuno con la propria connessione
 *   errate       (Es02) domande fuori dal contratto, rifiutate dal Context
 *   massimo      (nuova) gettempmax(U) nelle tre unita', rivolta a roomtemp: la risposta tempmax(T,U,N)
 *                arriva da tempmax, il nanoservizio a cui roomtemp delega la domanda. Il cliente non lo
 *                sa in anticipo, ma lo vede dal mittente della risposta.
 *   interni      (nuova) domande rivolte direttamente ai nanoservizi tempmax e converter, che sono hidden:
 *                il Context le tratta come rivolte a un attore inesistente e, dopo circa 5 s di tentativi,
 *                risponde requestfailed(ID,unknowndest). L'interno del servizio non fa parte del contratto.
 *
 * Esecuzione (sistema attivo con gradlew run):
 *     java callers.CallerEs04system                          menu; tutte le parti
 *     java callers.CallerEs04system tcp massimo              solo il massimo
 *     java callers.CallerEs04system ws interni               solo le domande ai nanoservizi
 *     java callers.CallerEs04system coap concorrenti 8       solo i clienti contemporanei, N=8
 * ============================================================================
 */
public class CallerEs04system {
	private static final String NAME  = "calleres04system";
	private static final String HOST  = "localhost";
	private static final String PORT  = "8050";
	private static final String CTX   = "ctxes04";
	private static final String ACTOR = "roomtemp";
	private static final int    TOUT  = 10000;   //ms massimi di attesa di una risposta

	private final ProtocolType protocol;

	public CallerEs04system(ProtocolType protocol) {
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

	public void massimo() throws Exception {
		titolo("IL MASSIMO, nelle tre unita' (domanda delegata a tempmax)");
		for (String u : UNITA) stampa(NAME, chiedi(NAME, "gettempmax", "gettempmax(" + u + ")", ACTOR));
	}

	public void interni() throws Exception {
		titolo("DOMANDE DIRETTE AI NANOSERVIZI (hidden): attesa di circa 5 s");
		ExecutorService ex = Executors.newFixedThreadPool(2);
		Future<Esito> a = ex.submit(() -> chiedi(NAME, "gettempmax", "gettempmax(celsius)", "tempmax"));
		Future<Esito> b = ex.submit(() -> chiedi(NAME, "convert", "convert(20.0,kelvin)", "converter"));
		stampa(NAME + " -> tempmax", a.get());
		stampa(NAME + " -> converter", b.get());
		ex.shutdown();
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
		return chiedi(cliente, "gettemp", contenuto, ACTOR);
	}

	/* una richiesta qualsiasi (identificatore, contenuto, destinatario) a nome di 'cliente', con una connessione propria */
	private Esito chiedi(String cliente, String msgId, String contenuto, String dest) {
		Esito e = new Esito();
		Interaction conn = null;
		long t0 = System.currentTimeMillis();
		try {
			conn = connetti();
			if (conn == null) { e.errore = "connessione non riuscita: il sistema e' attivo (gradlew run)?"; return e; }
			e.risposta = conn.request(CommUtils.buildRequest(cliente, msgId, contenuto, dest), TOUT);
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
			CommUtils.outgreen(NAME + " | " + cliente + " | " + e.risposta.msgContent()
					+ "  da=" + e.risposta.msgSender() + "  destinatario=" + e.risposta.msgReceiver() + "  dopo " + e.ms + " ms");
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
			CommUtils.outred(NAME + " | il Context ctxes04 non e' collegato a un broker MQTT "
					+ "(nel modello manca mqttBroker). Nulla da fare con questo protocollo.");
			return;
		}
		String parte = args.length > 1 ? args[1].toLowerCase() : "tutte";   //singola | concorrenti | errate | massimo | interni | tutte
		int n = args.length > 2 ? Integer.parseInt(args[2]) : 5;
		CallerEs04system caller = new CallerEs04system(p);
		CommUtils.outblue(NAME + " | protocollo " + p);
		try {
			if (parte.equals("tutte") || parte.equals("singola"))     caller.singola();
			if (parte.equals("tutte") || parte.equals("concorrenti")) caller.concorrenti(n);
			if (parte.equals("tutte") || parte.equals("errate"))      caller.errate();
			if (parte.equals("tutte") || parte.equals("massimo"))     caller.massimo();
			if (parte.equals("tutte") || parte.equals("interni"))     caller.interni();
		} catch (Exception e) {
			CommUtils.outred(NAME + " | errore: " + e.getMessage());
		}
		System.exit(0);   //chiude i thread dei supporti (WebSocket, CoAP)
	}
}
