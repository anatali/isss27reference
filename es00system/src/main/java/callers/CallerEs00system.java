package callers;

import java.util.Scanner;

import org.eclipse.californium.core.CoapResponse;

import unibo.basicomm23.coap.CoapConnection;
import unibo.basicomm23.interfaces.IApplMessage;
import unibo.basicomm23.interfaces.IObservable;
import unibo.basicomm23.interfaces.IObserver;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.utils.CommUtils;
import unibo.basicomm23.utils.ConnectionFactory;

/*
 * ============================================================================
 * CallerEs00system - un cliente "alieno" (non qak) del sistema es00system
 * ----------------------------------------------------------------------------
 * Il modello src/es00system.qak NON dichiara alcun messaggio: non c'e' un comando
 * ne' una richiesta da inviare. Il cliente fa quindi cio' che si puo' fare con un
 * sistema dal contratto vuoto: verifica che ESISTE, con il protocollo scelto,
 * usando l'astrazione Interaction di unibo.basicomm23.
 *
 *   tcp   connessione a localhost:8010 (porta del Context ctxes00).
 *         Poi una domanda non prevista dal contratto, msg(ping,request,...,hello,...):
 *         hello la accantona e non risponde -> scade il tempo (contratto vuoto).
 *   ws    connessione a ws://localhost:8010/ e richiesta di sistema
 *         msg(info,request,calleres00system,context,info,N): il Context risponde con la
 *         descrizione JSON del sistema. La risposta non e' un msg(...): arriva agli
 *         osservatori della connessione (IObservable), non come esito di request.
 *         Poi la stessa domanda non prevista dal contratto del caso tcp.
 *   coap  connessione alla risorsa coap://localhost:8010/ctxes00/hello e GET del suo
 *         stato. Il GET non fa parte di Interaction (forward/request/reply): si usa il
 *         CoapClient sottostante. CoAP usa UDP, senza connessione: l'esistenza del sistema
 *         si vede solo dalla risposta (2.05). Lo stato e' quello iniziale ('nonews'):
 *         hello non usa updateResource.
 *         Poi la domanda non prevista: un PUT con msg(ping,request,...); il Context crea un attore
 *         di appoggio (CoapToActor) che la consegna a hello e attende una risposta che non arrivera'
 *         mai. Scade il tempo del cliente; l'attore di appoggio resta in attesa.
 *   mqtt  il Context ctxes00 NON e' collegato a un broker (nel modello manca +mqtt e
 *         mqttBroker): il cliente lo spiega e termina. Si vedra' MQTT negli esempi
 *         successivi.
 *
 * Esecuzione (sistema attivo con gradlew run):
 *     java callers.CallerEs00system            menu per scegliere il protocollo
 *     java callers.CallerEs00system ws         protocollo indicato come argomento
 * ============================================================================
 */
public class CallerEs00system {
	private static final String NAME   = "calleres00system";
	private static final String HOST   = "localhost";
	private static final String PORT   = "8010";
	private static final String CTX    = "ctxes00";
	private static final String ACTOR  = "hello";
	private static final int    TOUT   = 3000;   //ms di attesa per la domanda non prevista

	private final ProtocolType protocol;

	public CallerEs00system(ProtocolType protocol) {
		this.protocol = protocol;
	}

	public void doJob() {
		CommUtils.outblue(NAME + " | protocollo " + protocol);
		Interaction conn = null;
		try {
			switch (protocol) {
				case tcp:
					conn = ConnectionFactory.createClientSupport(
							ProtocolType.tcp, HOST, PORT);
					if (!connesso(conn)) return;
					domandaNonPrevista(conn);
					break;
				case ws:
					conn = ConnectionFactory.createClientSupport(
							ProtocolType.ws, HOST + ":" + PORT, "");
					if (!connesso(conn)) return;
					descrizioneViaWs(conn);
					domandaNonPrevista(conn);
					break;
				case coap:
					conn = ConnectionFactory.createClientSupport(
							ProtocolType.coap, HOST + ":" + PORT + "/" + CTX + "/" + ACTOR, "");
					if (!connesso(conn)) return;
					statoViaCoap(conn);
					domandaNonPrevista(conn);
					break;
				case mqtt:
					CommUtils.outred(NAME + " | il Context " + CTX + " non e' collegato a un broker MQTT: "
							+ "nel modello mancano mqttBroker e +mqtt. Nulla da fare con questo protocollo.");
					//con un Context +mqtt (esempi successivi) la connessione sarebbe ad esempio:
					//conn = ConnectionFactory.createClientSupport(ProtocolType.mqtt, "tcp://localhost:1883",
					//                                             NAME + "-unibo/qak/" + NAME + "-unibo/qak/" + ACTOR);
					return;
				default:
					CommUtils.outred(NAME + " | protocollo non trattato: " + protocol);
					return;
			}
		} catch (Exception e) {
			CommUtils.outred(NAME + " | errore: " + e.getMessage());
		} finally {
			try { if (conn != null) conn.close(); } catch (Exception e) { /* chiusura */ }
		}
	}

	/* Se la connessione c'e', il nodo esiste (porta 8010 del Context ctxes00) */
	private boolean connesso(Interaction conn) {
		if (conn == null) {
			CommUtils.outred(NAME + " | connessione non riuscita: il sistema e' attivo (gradlew run)?");
			return false;
		}
		//con CoAP (su UDP) non c'e' una connessione: l'esistenza si vede solo dalla risposta al GET
		if (protocol == ProtocolType.coap) CommUtils.outblue(NAME + " | client CoAP pronto per " + conn);
		else CommUtils.outgreen(NAME + " | connessione stabilita: il sistema esiste (" + conn + ")");
		return true;
	}

	/* WS: richiesta di sistema info, risposta JSON ricevuta come osservatore della connessione */
	private void descrizioneViaWs(Interaction conn) throws Exception {
		final String[] json = { null };
		IObserver obs = new IObserver() {
			@Override public void update(String value) { }
			@Override public void update(java.util.Observable o, Object news) {
				String s = String.valueOf(news);
				if (s.startsWith("{")) synchronized (json) { json[0] = s; json.notifyAll(); }
			}
		};
		((IObservable) conn).addObserver(obs);
		IApplMessage info = CommUtils.buildRequest(NAME, "info", "info", "context");
		CommUtils.outblue(NAME + " | invio " + info);
		conn.forward(info.toString());   //non request: la risposta non e' un msg(...)
		synchronized (json) { if (json[0] == null) json.wait(TOUT); }
		if (json[0] == null) CommUtils.outred(NAME + " | nessuna descrizione entro " + TOUT + " ms");
		else CommUtils.outgreen(NAME + " | descrizione del sistema: "
				+ json[0].substring(0, Math.min(400, json[0].length())) + (json[0].length() > 400 ? " ..." : ""));
		((IObservable) conn).deleteObserver(obs);
	}

	/* Una domanda che il contratto non prevede: hello la accantona e nessuno risponde */
	private void domandaNonPrevista(Interaction conn) {
		IApplMessage ping = CommUtils.buildRequest(NAME, "ping", "ping(x)", ACTOR);
		CommUtils.outblue(NAME + " | invio una domanda non prevista dal contratto: " + ping);
		try {
			IApplMessage answer = conn.request(ping, TOUT);
			CommUtils.outyellow(NAME + " | risposta inattesa: " + answer);
		} catch (Exception e) {
			CommUtils.outyellow(NAME + " | nessuna risposta entro " + TOUT + " ms (" + e.getMessage()
					+ "): il contratto di es00system e' vuoto");
		}
	}

	/* CoAP: GET dello stato della risorsa hello (fuori dall'astrazione Interaction) */
	private void statoViaCoap(Interaction conn) throws Exception {
		org.eclipse.californium.core.CoapClient client = ((CoapConnection) conn).getClient();
		client.setTimeout((long) TOUT);   //senza scadenza, con il sistema spento il GET attenderebbe a lungo
		CoapResponse r = client.get();
		if (r == null) CommUtils.outred(NAME + " | GET senza risposta: il sistema e' attivo (gradlew run)?");
		else CommUtils.outgreen(NAME + " | GET " + ACTOR + ": codice " + r.getCode() + ", il sistema esiste; stato '"
				+ r.getResponseText() + "' (valore iniziale: hello non usa updateResource)");
	}

	private static ProtocolType scegli(String[] args) {
		String s = args.length > 0 ? args[0] : null;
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
		ProtocolType p = scegli(args);
		if (p == null) { CommUtils.outred(NAME + " | protocollo non riconosciuto"); return; }
		new CallerEs00system(p).doJob();
		System.exit(0);   //chiude i thread dei supporti (WebSocket, CoAP)
	}
}
