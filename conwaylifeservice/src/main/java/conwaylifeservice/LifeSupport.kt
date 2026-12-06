package conwaylifeservice

import conwaylifedomain.Life
import conwaylifedomain.LifeInterface

/*
 * LifeSupport
 * -----------------------------------------------------------------
 * Adattatore fra l'attore conwaylifeappl (livello sistema) e il
 * dominio conwaylifedomain (mylibs/conwaylifedomain-1.0.jar).
 * L'attore non conosce Grid e Cell: usa solo LifeInterface,
 * attraverso le poche operazioni che servono al servizio.
 *
 * Fornisce anche la rappresentazione dello stato verso le pagine:
 *     lifestate(N,GEN,STATO,OWNER,T,VIVE)
 * con VIVE = lista degli indici k = r*N + c delle celle vive.
 * -----------------------------------------------------------------
 */
class LifeSupport(val n: Int) {

    private val life: LifeInterface = Life(n, n)

    var gen = 0          // numero di generazione (D12)
        private set

    /* D3, D14: inverte lo stato di una cella; false se fuori griglia */
    fun switchCell(r: Int, c: Int): Boolean {
        if (r !in 0 until n || c !in 0 until n) return false
        life.setCell(r, c, !life.isAlive(r, c))
        return true
    }

    /* D7: pulisce la griglia e riparte dalla generazione 0 */
    fun clear() {
        life.resetGrids()
        gen = 0
    }

    fun alive(): List<Int> = (0 until n * n).filter { life.isAlive(it / n, it % n) }

    fun isEmpty(): Boolean = alive().isEmpty()

    /* Una generazione. Restituisce true se la configurazione e' cambiata
       (false = griglia stabile, D5) */
    fun step(): Boolean {
        val before = alive()
        life.nextGeneration()
        gen++
        return alive() != before
    }

    fun lifestate(stato: String, owner: String, period: Long): String =
        "lifestate($n,$gen,$stato,$owner,$period,[${alive().joinToString(",")}])"

    companion object {
        /* D1: N scelto all'avvio del servizio (variabile d'ambiente LIFE_N, default 20) */
        fun sizeFromEnv(default: Int = 20, max: Int = 100): Int =
            (System.getenv("LIFE_N")?.trim()?.toIntOrNull() ?: default).coerceIn(3, max)
    }
}
