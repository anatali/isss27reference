package callers;

import java.util.Scanner;

import org.eclipse.californium.core.CoapClient;
import org.eclipse.californium.core.CoapHandler;
import org.eclipse.californium.core.CoapObserveRelation;
import org.eclipse.californium.core.CoapResponse;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import unibo.basicomm23.coap.CoapConnection;
import unibo.basicomm23.interfaces.IObservable;
import unibo.basicomm23.interfaces.IObserver;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.mqtt.MqttConnection;
import unibo.basicomm23.utils.CommUtils;
import unibo.basicomm23.utils.ConnectionFactory;

/*
 * ============================================================================
 * CallerEs03system - un osservatore "alieno" (non qak) del sistema es03system
 * ----------------------------------------------------------------------------
 * Il sistema non riceve comandi ne' domande: diffonde notizie (le letture del termometro) e ha uno
 * stato osservabile (le statistiche dell'accumulatore). Il protocollo scelto decide CHE COSA si osserva:
 *
 *   mqtt  le NOTIZIE: il cliente si collega al broker (tcp://localhost:1883) e si iscrive al topic
 *         es03events_out, su cui il Context pubblica ogni evento emesso con emit. Il cliente non
 *         conosce il Context: conosce solo il broker e il nome del topic.
 *   coap  lo STATO: osservazione (CoAP observe) della risorsa coap://localhost:8040/ctxes03/accumulator,
 *         aggiornata con updateResource a ogni lettura accumulata: stats(K,Media,Min,Max).
 *   ws    lo STATO, sulla connessione ws://localhost:8040/: il cliente chiede wsobserve all'accumulatore
 *         e riceve una notifica a ogni updateResource.
 *   tcp   nulla da osservare: su TCP il Context non invia eventi ne' notifiche ai clienti alieni.
 * Le osservazioni non fanno parte di Interaction (forward/request/reply): MqttConnection.subscribe per
 * mqtt, CoapConnection.observeResource per coap, IObservable per ws.
 *
 * DUE PARTI
 *   osserva  osserva per S secondi (predefinito 6) con il protocollo scelto.
 *   intruso  PUBBLICA sul broker, nel topic es03events (gli eventi in ingresso), una lettura falsa
 *            temperature(99.9,0) a nome di "intruso", e mostra con un GET CoAP lo stato
 *            dell'accumulatore prima e dopo: la lettura falsa e' accettata come le altre e altera Max
 *            e Media. Chiunque possa scrivere sul broker puo' dare notizie (problema rimandato, scheda).
 *
 * Esecuzione (broker attivo: docker compose up -d broker; sistema attivo: gradlew run):
 *     java callers.CallerEs03system                     menu; osserva per 6 s
 *     java callers.CallerEs03system mqtt                le letture, per 6 s
 *     java callers.CallerEs03system coap osserva 10     lo stato dell'accumulatore, per 10 s
 *     java callers.CallerEs03system ws                  lo stato, sulla connessione WebSocket
 *     java callers.CallerEs03system mqtt intruso        una lettura falsa
 * ============================================================================
 */
public class CallerEs03system {
	private static final String NAME    = "calleres03system";
	private static final String HOST    = "localhost";
	private static final String PORT    = "8040";
	private static final String CTX     = "ctxes03";
	private static final String ACTOR   = "accumulator";
	private static final String BROKER  = "tcp://localhost:1883";
	private static final String TOPICIN = "es03events";             //eventTopic: eventi verso il sistema
	private static final String TOPICOUT= TOPICIN + "_out";         //eventi emessi dal sistema
	private static final int    TOUT    = 3000;                      //ms massimi di un'operazione CoAP

	private final ProtocolType protocol;
	private volatile boolean finito = false;   //la cancellazione dell'osservazione CoAP produce un'ultima risposta

	public CallerEs03system(ProtocolType protocol) { this.protocol = protocol; }

	/* osservazione per 'secondi' secondi, con il protocollo scelto */
	public void osserva(int secondi) throws Exception {
		switch (protocol) {
			case mqtt: osservaLetture(secondi); break;
			case coap: osservaStatoCoap(secondi); break;
			case ws:   osservaStatoWs(secondi); break;
			default:
				CommUtils.outred(NAME + " | su " + protocol + " il Context non invia eventi ne' notifiche ai clienti alieni: "
						+ "le letture si osservano con mqtt, lo stato dell'accumulatore con coap o ws.");
		}
	}

	/*
	 * MQTT: iscrizione al topic es03events_out. La callback messageArrived riceve, in un thread della
	 * libreria paho, ogni messaggio pubblicato sul topic: msg(temperature,event,thermometer,none,temperature(T,N),SEQ).
	 */
	private void osservaLetture(int secondi) throws Exception {
		MqttConnection mqtt = new MqttConnection(NAME + System.currentTimeMillis(), BROKER);
		if (!mqtt.isConnected()) { CommUtils.outred(NAME + " | broker non raggiungibile: docker compose up -d broker"); return; }
		final int[] n = { 0 };
		mqtt.subscribe(TOPICOUT, new MqttCallback() {
			@Override public void messageArrived(String topic, MqttMessage msg) {
				n[0]++;
				CommUtils.outmagenta(NAME + " | mqtt " + topic + " | " + msg);
			}
			@Override public void connectionLost(Throwable cause) { CommUtils.outred(NAME + " | connessione al broker persa"); }
			@Override public void deliveryComplete(IMqttDeliveryToken token) { }
		});
		CommUtils.delay(secondi * 1000);
		mqtt.disconnect();
		CommUtils.outblue(NAME + " | " + n[0] + " letture in " + secondi + " s" + (n[0] == 0 ? ": il sistema e' attivo (gradlew run)?" : ""));
	}

	/* CoAP observe della risorsa dell'accumulatore: una notifica a ogni updateResource */
	private void osservaStatoCoap(int secondi) throws Exception {
		Interaction conn = ConnectionFactory.createClientSupport(ProtocolType.coap, HOST + ":" + PORT + "/" + CTX + "/" + ACTOR, "");
		CoapObserveRelation relazione = ((CoapConnection) conn).observeResource(new CoapHandler() {
			@Override public void onLoad(CoapResponse response) {
				if (!finito) CommUtils.outmagenta(NAME + " | osservatore coap | " + response.getResponseText());
			}
			@Override public void onError() {
				if (!finito) CommUtils.outred(NAME + " | osservatore coap | errore (il sistema e' attivo?)");
			}
		});
		CommUtils.delay(secondi * 1000);
		finito = true;
		relazione.proactiveCancel();
		conn.close();
	}

	/*
	 * WebSocket: il cliente chiede all'accumulatore wsobserve(accstate); il Context invia sulla stessa
	 * connessione una notifica msg(accstate,...,changed(stats(...)),...) a ogni updateResource.
	 */
	private void osservaStatoWs(int secondi) throws Exception {
		Interaction conn = ConnectionFactory.createClientSupport(ProtocolType.ws, HOST + ":" + PORT, "");
		((IObservable) conn).addObserver(new IObserver() {
			@Override public void update(String value) { }
			@Override public void update(java.util.Observable o, Object news) {
				String s = String.valueOf(news);
				int i = s.indexOf("changed(");
				if (s.startsWith("msg(accstate,") && i >= 0)
					CommUtils.outmagenta(NAME + " | osservatore ws   | " + s.substring(i + 8, s.lastIndexOf("),")));
			}
		});
		conn.forward(CommUtils.buildDispatch(NAME, "wsobserve", "wsobserve(accstate)", ACTOR));
		CommUtils.delay(secondi * 1000);
		conn.close();
	}

	/*
	 * Una lettura falsa: un evento pubblicato sul topic di ingresso arriva a tutti gli attori del Context
	 * (ognuno e' iscritto a es03events). Lo stato dell'accumulatore, letto con un GET CoAP prima e dopo,
	 * mostra l'effetto.
	 */
	public void intruso() throws Exception {
		CoapClient stato = ((CoapConnection) ConnectionFactory.createClientSupport(
				ProtocolType.coap, HOST + ":" + PORT + "/" + CTX + "/" + ACTOR, "")).getClient();
		stato.setTimeout((long) TOUT);
		CoapResponse prima = stato.get();
		if (prima == null) { CommUtils.outred(NAME + " | nessuna risposta: il sistema e' attivo (gradlew run)?"); return; }
		CommUtils.outblue(NAME + " | stato prima:  " + prima.getResponseText());

		MqttConnection mqtt = new MqttConnection(NAME + System.currentTimeMillis(), BROKER);
		if (!mqtt.isConnected()) { CommUtils.outred(NAME + " | broker non raggiungibile: docker compose up -d broker"); return; }
		String falsa = CommUtils.buildEvent("intruso", "temperature", "temperature(99.9,0)").toString();
		CommUtils.outred(NAME + " | pubblico su " + TOPICIN + ": " + falsa);
		mqtt.publish(TOPICIN, falsa);
		mqtt.disconnect();

		CommUtils.delay(300);    //meno di una lettura: lo stato riflette la lettura falsa
		CoapResponse dopo = stato.get();
		CommUtils.outblue(NAME + " | stato dopo:   " + (dopo == null ? "?" : dopo.getResponseText()));
		CommUtils.outblue(NAME + " | la lettura falsa e' stata accettata: Max e' 99.9, la Media e' alterata");
	}

	private static ProtocolType scegli(String s) {
		if (s == null) {
			System.out.println("Protocollo:  1) mqtt (le letture)   2) coap (lo stato)   3) ws (lo stato)   4) tcp");
			System.out.print("scelta [1]: ");
			String line = new Scanner(System.in).nextLine().trim();
			s = line.isEmpty() ? "1" : line;
		}
		switch (s.toLowerCase()) {
			case "1": case "mqtt": return ProtocolType.mqtt;
			case "2": case "coap": return ProtocolType.coap;
			case "3": case "ws":   return ProtocolType.ws;
			case "4": case "tcp":  return ProtocolType.tcp;
			default:  return null;
		}
	}

	public static void main(String[] args) {
		ProtocolType p = scegli(args.length > 0 ? args[0] : null);
		if (p == null) { CommUtils.outred(NAME + " | protocollo non riconosciuto"); return; }
		String parte = args.length > 1 ? args[1].toLowerCase() : "osserva";     //osserva | intruso
		int secondi  = args.length > 2 ? Integer.parseInt(args[2]) : 6;
		CallerEs03system caller = new CallerEs03system(p);
		try {
			if (parte.equals("intruso")) caller.intruso();
			else caller.osserva(secondi);
		} catch (Exception e) {
			CommUtils.outred(NAME + " | ERRORE " + e.getMessage());
		}
		System.exit(0);    //paho e Californium lasciano thread attivi
	}
}
