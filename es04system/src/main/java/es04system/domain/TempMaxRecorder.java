package es04system.domain;

/*
 * ============================================================================
 * TempMaxRecorder - il massimo delle temperature misurate, e quante sono
 * ----------------------------------------------------------------------------
 * Un POJO CON STATO: ogni chiamata a record() modifica max e count.
 *
 * NON e' thread-safe, di proposito: record() legge e poi scrive (count++ e il confronto con max), e due
 * thread che lo chiamano insieme possono perdere aggiornamenti (scheda, sezione 7;
 * es04system.demo.ShareVsOwn lo mostra). Si potrebbe rimediare con synchronized; nel sistema si fa
 * un'altra scelta: l'oggetto appartiene a UN SOLO attore (tempmax, withobj rec), che lo usa un messaggio
 * alla volta. Chi vuole registrare una misura o conoscere il massimo manda un messaggio a quell'attore:
 * l'oggetto non e' mai toccato da due thread insieme, per costruzione.
 * ============================================================================
 */
public class TempMaxRecorder {
    private double max   = Double.NaN;   //NaN: nessuna misura ancora
    private long   count = 0;

    public void record(double celsius) {
        count++;                                       //lettura, somma, scrittura: tre passi
        if (Double.isNaN(max) || celsius > max) max = celsius;
    }

    public double max()   { return max; }
    public long   count() { return count; }
}
