package es04system.actors

import alice.tuprolog.Struct
import alice.tuprolog.Term
import es04system.domain.TempConverter
import it.unibo.kactor.ActorBasic
import kotlinx.coroutines.CoroutineScope
import unibo.basicomm23.interfaces.IApplMessage
import unibo.basicomm23.utils.CommUtils

/*
 * ============================================================================
 * Converter - il NANOSERVIZIO di conversione (CodedQActor converter del modello)
 * ----------------------------------------------------------------------------
 * Lo stesso algoritmo del POJO TempConverter, offerto come servizio a messaggi:
 *
 *   Request convert   : convert(C,U)      C gradi Celsius da esprimere nell'unita' U
 *   Reply   converted : converted(V,U)    V: il valore nell'unita' U
 *
 * Un CodedQActor e' un attore scritto direttamente in Kotlin, invece che descritto con stati e
 * transizioni: il modello ne dichiara solo il nome, il Context e la classe
 *     CodedQActor converter context ctxes04 hidden className "es04system.actors.Converter"
 * Qui non serve un automa: il servizio ha un solo comportamento (ricevere convert, rispondere converted).
 *
 * Come ogni attore qak, Converter ha una coda di messaggi (mailbox) ed elabora un messaggio alla volta:
 * actorBody e' chiamato dall'infrastruttura per ciascun messaggio, nell'ordine di arrivo.
 *
 * Il costruttore (nome, scope, confined, dynamic) e' quello che l'infrastruttura cerca quando crea gli
 * attori dichiarati nel modello (sysUtil.createActor).
 * ============================================================================
 */
class Converter(name: String, scope: CoroutineScope, isconfined: Boolean = false, isdynamic: Boolean = false) :
        ActorBasic(name, scope, confined = isconfined, dynamically = isdynamic) {

    private val conv = TempConverter()     //il POJO: questo attore e' un involucro a messaggi intorno a lui

    override suspend fun actorBody(msg: IApplMessage) {
        if (!(msg.isRequest() && msg.msgId() == "convert")) {
            CommUtils.outred("$name | messaggio non previsto, ignorato: $msg")
            return
        }
        //il contenuto convert(C,U) e' un termine Prolog: lo si analizza con tuProlog
        val t = Term.createTerm(msg.msgContent()) as Struct
        val c = t.getArg(0).toString().toDouble()
        val u = t.getArg(1).toString()
        val v = try { conv.fromCelsius(c, u) } catch (e: Exception) {
            //non accade nel sistema: l'unita' e' gia' verificata al confine (System -check, unita/1).
            //Un'eccezione non gestita terminerebbe l'attore: la si segnala e il messaggio si scarta.
            CommUtils.outred("$name | ${e.message}: $msg")
            return
        }
        //la risposta: answer cerca la richiesta fra quelle memorizzate (requestMap) e risponde al mittente
        addValueToRequestMap(msg.msgId(), msg)
        answer("convert", "converted", "converted($v,$u)")
    }
}
