package callers;

import java.util.Arrays;
import java.util.Scanner;

import org.eclipse.californium.core.CoapClient;
import org.eclipse.californium.core.CoapHandler;
import org.eclipse.californium.core.CoapObserveRelation;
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
 * CallerEs01system - un cliente "alieno" (non qak) del sistema es01system
 * ----------------------------------------------------------------------------
 * Invia alla lampada dei comandi con il protocollo scelto, usando l'astrazione
 * Interaction di unibo.basicomm23:
 *
 *   tcp   connessione a localhost:8020, forward di msg(turnon,dispatch,...,lamp,turnon(1),N)
 *   ws    connessione a ws://localhost:8020/, stesso messaggio
 *   coap  PUT del messaggio sulla risorsa coap://localhost:8020/ctxes01/lamp
 *   mqtt  il Context ctxes01 NON e' collegato a un broker (mancano mqttBroker e +mqtt)
 *
 * Un dispatch non ha risposta. L'effetto si vede dallo stato della lampada, lamp(on) | lamp(off),
 * che l'attore rende osservabile con updateResource:
 *   ws    un OSSERVATORE sulla stessa connessione: il cliente chiede al Context wsobserve e riceve
 *         una notifica a ogni cambiamento di stato;
 *   coap  un OSSERVATORE CoAP (observe) sulla risorsa dell'attore, con la stessa connessione;
 *   tcp   nessuna osservazione su TCP: dopo ogni comando il cliente legge lo stato con un GET CoAP.
 * Gli osservatori non fanno parte di Interaction (forward/request/reply): IObservable per ws,
 * CoapConnection.observeResource per coap.
 *
 * DUE PARTI
 *   comandiGiusti  i comandi del contratto. Sequenza predefinita: turnon, turnon, turnoff.
 *                  Il secondo turnon arriva a lampada accesa: non e' scartato ma accantonato,
 *                  e viene elaborato dopo turnoff. La lampada finisce ACCESA.
 *   comandiErrati  messaggi che il contratto non prevede, o che non lo rispettano:
 *                  1. un comando non dichiarato (blink)       accantonato per sempre: nessun effetto
 *                  2. un messaggio malformato                  scartato dal Context: nessun effetto
 *                  3. una request al posto del dispatch        accantonata: nessun effetto
 *                  4. un destinatario inesistente (lampx)      tcp/ws: il Context riprova e lo scarta;
 *                                                              coap: decide la risorsa, non il destinatario
 *                                                              scritto nel messaggio: arriva a lamp!
 *                  5. un contenuto fuori dalla forma dichiarata accettato: senza System -check il
 *                                                              contenuto non e' confrontato (sezione 3 della scheda)
 *
 * Esecuzione (sistema attivo con gradlew run):
 *     java callers.CallerEs01system                          menu; comandi giusti, poi errati
 *     java callers.CallerEs01system ws                       protocollo; comandi giusti, poi errati
 *     java callers.CallerEs01system coap giusti              solo i comandi giusti
 *     java callers.CallerEs01system tcp errati               solo i comandi errati
 *     java callers.CallerEs01system tcp giusti on off on     comandi giusti a scelta (on = turnon, off = turnoff)
 * ============================================================================
 */
public class CallerEs01system {
	private static final String NAME  = "calleres01system";
	private static final String HOST  = "localhost";
	private static final String PORT  = "8020";
	private static final String CTX   = "ctxes01";
	private static final String ACTOR = "lamp";
	private static final int    PAUSA = 800;     //ms fra un comando e la lettura dello stato
	private static final int    TOUT  = 3000;    //ms massimi di un'operazione CoAP

	private final ProtocolType protocol;
	private Interaction conn;
	private CoapObserveRelation relazione;        //coap: l'osservazione della risorsa
	private CoapClient stato;                     //tcp: GET CoAP dello stato dopo ogni comando
	private volatile String ultimoStato = null;   //l'ultimo stato visto (osservatori o GET)
	private volatile boolean finito = false;

	public CallerEs01system(ProtocolType protocol) {
		this.protocol = protocol;
	}

	/* ------------------------------------------------------------------ */
	/* Connessione e osservazione                                          */
	/* ------------------------------------------------------------------ */

	public boolean avvia() throws Exception {
		CommUtils.outblue(NAME + " | protocollo " + protocol);
		switch (protocol) {
			case tcp:  conn = ConnectionFactory.createClientSupport(ProtocolType.tcp, HOST, PORT); break;
			case ws:   conn = ConnectionFactory.createClientSupport(ProtocolType.ws, HOST + ":" + PORT, ""); break;
			case coap: conn = ConnectionFactory.createClientSupport(ProtocolType.coap, HOST + ":" + PORT + "/" + CTX + "/" + ACTOR, "");
			           if (conn != null) ((CoapConnection) conn).getClient().setTimeout((long) TOUT);
			           break;
			case mqtt:
				CommUtils.outred(NAME + " | il Context " + CTX + " non e' collegato a un broker MQTT: "
						+ "nel modello mancano mqttBroker e +mqtt. Nulla da fare con questo protocollo.");
				return false;
			default:   CommUtils.outred(NAME + " | protocollo non trattato: " + protocol); return false;
		}
		if (conn == null) { CommUtils.outred(NAME + " | connessione non riuscita: il sistema e' attivo (gradlew run)?"); return false; }

		/* lo stato: osservatore sulla stessa connessione (ws, coap) oppure GET dopo ogni comando (tcp) */
		switch (protocol) {
			case ws:   osservaViaWs(); break;
			case coap: relazione = osservaViaCoap(); break;
			default:
				stato = ((CoapConnection) ConnectionFactory.createClientSupport(
						ProtocolType.coap, HOST + ":" + PORT + "/" + CTX + "/" + ACTOR, "")).getClient();
				stato.setTimeout((long) TOUT);
				if (leggiStato() == null) { CommUtils.outred(NAME + " | nessuna risposta: il sistema e' attivo (gradlew run)?"); return false; }
		}
		CommUtils.delay(PAUSA);
		return true;
	}

	public void chiudi() {
		CommUtils.delay(PAUSA);   //le ultime notifiche degli osservatori
		finito = true;            //la cancellazione dell'osservazione CoAP produce un'ultima risposta: non va mostrata
		if (relazione != null) relazione.proactiveCancel();
		try { if (conn != null) conn.close(); } catch (Exception e) { /* chiusura */ }
	}

	/* ------------------------------------------------------------------ */
	/* Comandi giusti: quelli del contratto                                */
	/* ------------------------------------------------------------------ */

	public void comandiGiusti(String[] comandi) throws Exception {
		titolo("COMANDI GIUSTI: " + String.join(", ", comandi));
		for (String c : comandi) {
			String id = c.equalsIgnoreCase("on") || c.equals("turnon") ? "turnon" : "turnoff";
			invia(CommUtils.buildDispatch(NAME, id, id + "(1)", ACTOR).toString());
		}
	}

	/* ------------------------------------------------------------------ */
	/* Comandi errati: fuori dal contratto, o che non lo rispettano        */
	/* ------------------------------------------------------------------ */

	public void comandiErrati() throws Exception {
		titolo("COMANDI ERRATI");

//		caso("1. comando non dichiarato nel contratto",
//		     "nessun effetto: lamp lo accantona (msgQueueStore) e nessuno stato lo attendera' mai");
//		invia("msg(blink,dispatch," + NAME + ",lamp,blink(1),1)");
//
//		caso("2. messaggio malformato (non e' un termine Prolog)",
//		     "nessun effetto: il Context non riesce a interpretarlo e lo scarta");
//		invia("msg(turnon,dispatch," + NAME + ",lamp,turnon(,2)");
//
		caso("3. una request al posto del dispatch",
		     "nessun effetto: le transizioni attendono il dispatch turnon/turnoff; la request resta accantonata");
		invia("msg(turnon,request," + NAME + ",lamp,turnon(1),3)");

		String opposto = "lamp(on)".equals(ultimoStato) ? "turnoff" : "turnon";
		caso("4. destinatario inesistente (lampx), comando " + opposto,
		     protocol == ProtocolType.coap
		     ? "con CoAP decide la risorsa del PUT (ctxes01/lamp), non il destinatario scritto nel messaggio: lamp lo esegue!"
		     : "nessun effetto: il Context cerca lampx per qualche secondo (10 tentativi), poi scarta il messaggio");
		invia("msg(" + opposto + ",dispatch," + NAME + ",lampx," + opposto + "(1),4)");
		if (protocol != ProtocolType.coap) CommUtils.delay(5500);   //i tentativi del Context

//		opposto = "lamp(on)".equals(ultimoStato) ? "turnoff" : "turnon";
//		caso("5. contenuto fuori dalla forma dichiarata: " + opposto + " con contenuto 42",
//		     "lamp lo esegue: senza System -check il contenuto non e' confrontato con " + opposto + "(X)");
//		invia("msg(" + opposto + ",dispatch," + NAME + ",lamp,42,5)");
	}

	/* ------------------------------------------------------------------ */
	/* Supporto                                                            */
	/* ------------------------------------------------------------------ */

	/* un messaggio come stringa: forward(String) di Interaction, anche per i messaggi malformati */
	private void invia(String m) throws Exception {
		CommUtils.outblue(NAME + " | invio " + m);
		try { conn.forward(m); }
		catch (Exception e) { CommUtils.outred(NAME + " | errore nell'invio: " + e.getMessage()); }
		CommUtils.delay(PAUSA);
		if (protocol == ProtocolType.tcp) CommUtils.outgreen(NAME + " | stato (GET): " + leggiStato());
	}

	private void titolo(String t) { 
		CommUtils.outmagenta(NAME + " | ---------- " + t + " ----------"); 
		}

	private void caso(String descr, String atteso) {
		CommUtils.outyellow(NAME + " | " + descr);
		CommUtils.outyellow(NAME + " |    atteso: " + atteso);
		CommUtils.outyellow(NAME + " |    stato prima: " + ultimoStato);
	}

	/* GET CoAP dello stato della lampada (il GET non fa parte di Interaction) */
	private String leggiStato() throws Exception {
		CoapResponse r = stato.get();
		ultimoStato = r == null ? null : r.getResponseText();
		return ultimoStato;
	}

	/*
	 * WS: osservatore della connessione (IObservable) + richiesta di osservazione al Context:
	 *     msg(wsobserve,dispatch,calleres01system,lamp,wsobserve(lampstate),N)
	 * da quel momento il Context invia sulla stessa WebSocket, a ogni updateResource di lamp:
	 *     msg(lampstate,dispatch,lamp,calleres01system,changed(lamp(on)),N)
	 * La prima notifica riporta lo stato corrente.
	 */
	private void osservaViaWs() throws Exception {
		((IObservable) conn).addObserver(new IObserver() {
			@Override public void update(String value) { }
			@Override public void update(java.util.Observable o, Object news) {
				String s = String.valueOf(news);
				int i = s.indexOf("changed(");
				if (s.startsWith("msg(lampstate,") && i >= 0) {
					ultimoStato = s.substring(i + 8, s.lastIndexOf("),"));
					CommUtils.outmagenta(NAME + " | osservatore ws   | stato: " + ultimoStato);
				}
			}
		});
		conn.forward(CommUtils.buildDispatch(NAME, "wsobserve", "wsobserve(lampstate)", ACTOR));
	}

	/*
	 * CoAP: osservazione della risorsa coap://localhost:8020/ctxes01/lamp (CoAP observe, RFC 7641):
	 * il server invia una notifica a ogni updateResource di lamp; la prima riporta lo stato corrente.
	 * observeResource non fa parte di Interaction: e' un metodo di CoapConnection.
	 */
	private CoapObserveRelation osservaViaCoap() {
		return ((CoapConnection) conn).observeResource(new CoapHandler() {
			@Override public void onLoad(CoapResponse response) {
				if (finito) return;
				ultimoStato = response.getResponseText();
				CommUtils.outmagenta(NAME + " | osservatore coap | stato: " + ultimoStato);
			}
			@Override public void onError() {
				if (!finito) CommUtils.outred(NAME + " | osservatore coap | errore (il sistema e' attivo?)");
			}
		});
	}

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
		String parte = args.length > 1 ? args[1].toLowerCase() : "tutti";      //giusti | errati | tutti
		String[] comandi = args.length > 2 ? Arrays.copyOfRange(args, 2, args.length)
		                                   : new String[] { "on", "on", "off" };
		CallerEs01system caller = new CallerEs01system(p);
		try {
			if (caller.avvia()) {
				if (!parte.equals("errati")) caller.comandiGiusti(comandi);
				if (!parte.equals("giusti")) caller.comandiErrati();
			}
		} catch (Exception e) {
			CommUtils.outred(NAME + " | errore: " + e.getMessage());
		} finally {
			caller.chiudi();
		}
		System.exit(0);   //chiude i thread dei supporti (WebSocket, CoAP)
	}
}
