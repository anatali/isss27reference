package conwaylifeservice;

/*
 * LifeTestClient
 * -----------------------------------------------------------------
 * Il client di prova parla il linguaggio del CONTRATTO di
 * conwaylifeservice (Dispatch in ingresso, lifestate in uscita)
 * e nasconde il canale con cui lo fa.
 * Realizzazione attuale: WsLifeTestClient (WebSocket, come la pagina).
 * -----------------------------------------------------------------
 */
public interface LifeTestClient extends AutoCloseable {

    /* identificativo del "browser" simulato (C nei messaggi) */
    String id();

    /* invia un Dispatch scritto come nel contratto, es. "cell(c2,2,3)" */
    void send(String dispatch);

    /* invia un Dispatch e attende il PRIMO lifestate ricevuto dopo l'invio */
    LifeState sendAndAwait(String dispatch);

    /* attende il prossimo lifestate (null se non arriva entro timeoutMs) */
    LifeState nextState(long timeoutMs);

    /* barriera FIFO: invia join(C), che produce sempre un aggiornamento.
       Quando arriva la risposta, ogni comando inviato prima da questo
       client e' gia' stato elaborato dall'attore. */
    default LifeState probe() {
        return sendAndAwait("join(" + id() + ")");
    }

    @Override
    void close();
}
