package es04system.demo

import es04system.domain.TempMaxRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ObsoleteCoroutinesApi
import kotlinx.coroutines.channels.actor
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.CompletableDeferred
import kotlin.concurrent.thread

/*
 * ============================================================================
 * ShareVsOwn - un POJO con stato CONDIVISO fra thread, o POSSEDUTO da un attore
 * ----------------------------------------------------------------------------
 * Lo stesso lavoro, fatto in due modi: P produttori (thread) registrano ciascuno K misure in un
 * TempMaxRecorder. Alla fine count() dovrebbe valere P*K e max() il massimo di tutte le misure.
 *
 *   condiviso  i produttori chiamano record() sullo STESSO oggetto, ciascuno dal proprio thread.
 *              count++ non e' un passo solo (leggi count, somma 1, scrivi count): due thread che lo
 *              eseguono insieme leggono lo stesso valore e uno dei due aggiornamenti va perso.
 *   posseduto  l'oggetto appartiene a un attore: una coroutine con una coda di messaggi (Channel), come
 *              la mailbox di un attore qak (ActorBasic usa lo stesso costrutto, actor { for(msg in channel) }).
 *              I produttori NON toccano l'oggetto: mettono una misura nella coda (send). L'attore preleva
 *              i messaggi uno alla volta e chiama record(): l'oggetto e' usato da un solo flusso di
 *              esecuzione, quindi nessun aggiornamento si perde. La comunicazione passa dalla memoria
 *              (la coda), senza rete.
 *
 * Esecuzione:  gradlew -q run -PmainClass=...  oppure dall'IDE: es04system.demo.ShareVsOwnKt
 * Il risultato del caso condiviso varia da un'esecuzione all'altra (dipende da come il sistema operativo
 * alterna i thread); quello del caso posseduto no. ShareVsOwnTest verifica il secondo.
 * ============================================================================
 */
data class Esito(val count: Long, val max: Double, val attesi: Long, val maxAtteso: Double, val ms: Long) {
    val persi get() = attesi - count
}

/* la misura i-esima del produttore p: valori diversi, con il massimo (100.0) misurato una volta sola */
private fun misura(p: Int, i: Int, k: Int): Double =
    if (p == 0 && i == k / 2) 100.0 else 20.0 + ((p * 31 + i * 17) % 1000) / 100.0

/* P thread chiamano record() sullo stesso oggetto */
fun condiviso(p: Int, k: Int): Esito {
    val rec = TempMaxRecorder()
    val t0 = System.currentTimeMillis()
    val produttori = (0 until p).map { id -> thread { for (i in 0 until k) rec.record(misura(id, i, k)) } }
    produttori.forEach { it.join() }
    return Esito(rec.count(), rec.max(), p.toLong() * k, 100.0, System.currentTimeMillis() - t0)
}

/* messaggi per l'attore che possiede l'oggetto */
sealed class Msg
class Measured(val c: Double) : Msg()                                     //come il dispatch measured(C)
class GetMax(val risposta: CompletableDeferred<Pair<Long, Double>>) : Msg() //come la request gettempmax

/* P thread mandano le misure all'attore che possiede l'oggetto */
@OptIn(ObsoleteCoroutinesApi::class)
fun posseduto(p: Int, k: Int): Esito = runBlocking {
    val t0 = System.currentTimeMillis()
    val tempmax = actor<Msg>(Dispatchers.Default, capacity = 400) {    //la mailbox: capacita' 400, come qak
        val rec = TempMaxRecorder()                                       //solo questa coroutine lo vede
        for (m in channel) when (m) {
            is Measured -> rec.record(m.c)
            is GetMax   -> m.risposta.complete(Pair(rec.count(), rec.max()))
        }
    }
    val produttori = (0 until p).map { id ->
        launch(Dispatchers.Default) { for (i in 0 until k) tempmax.send(Measured(misura(id, i, k))) }
    }
    produttori.forEach { it.join() }
    val r = CompletableDeferred<Pair<Long, Double>>()
    tempmax.send(GetMax(r))                         //arriva dopo tutte le misure: la coda e' ordinata
    val (count, max) = r.await()
    tempmax.close()
    Esito(count, max, p.toLong() * k, 100.0, System.currentTimeMillis() - t0)
}

fun main() {
    val p = maxOf(2, Runtime.getRuntime().availableProcessors())
    val k = 1_000_000
    println("ShareVsOwn | $p produttori, $k misure ciascuno (${p.toLong() * k} in tutto)")
    repeat(3) {
        val c = condiviso(p, k)
        println("  condiviso : count=${c.count}  persi=${c.persi}  max=${c.max}  (${c.ms} ms)")
    }
    repeat(3) {
        val o = posseduto(p, k)
        println("  posseduto : count=${o.count}  persi=${o.persi}  max=${o.max}  (${o.ms} ms)")
    }
}
