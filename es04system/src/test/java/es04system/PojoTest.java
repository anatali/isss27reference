package es04system;

import static org.junit.Assert.*;

import org.junit.Test;

import es04system.demo.Esito;
import es04system.demo.ShareVsOwnKt;
import es04system.domain.TempConverter;
import es04system.domain.TempMaxRecorder;

/*
 * ============================================================================
 * PojoTest - i POJO del dominio, provati da soli, senza attori ne' Context
 * ----------------------------------------------------------------------------
 * Un vantaggio di spostare gli algoritmi nei POJO: si provano con test unitari, veloci e senza rete,
 * prima ancora di metterli in un attore. Poi, nel sistema, gli stessi oggetti sono usati dagli attori.
 *
 *   t1, t2  TempConverter: le tre conversioni e l'arrotondamento; un'unita' sconosciuta e' un errore.
 *   t3      TempMaxRecorder, usato da un solo thread: massimo e conteggio corretti; NaN prima della
 *           prima misura.
 *   t4      lo stesso TempMaxRecorder posseduto da un attore (ShareVsOwn.posseduto) e usato da piu'
 *           produttori insieme: nessuna misura persa, massimo corretto. Il caso condiviso
 *           (ShareVsOwn.condiviso) non e' verificato qui: il suo risultato varia da un'esecuzione
 *           all'altra; lo si osserva eseguendo es04system.demo.ShareVsOwnKt (scheda, sezione 7).
 * ============================================================================
 */
public class PojoTest {

    @Test
    public void t1_leConversioni() {
        TempConverter conv = new TempConverter();
        assertEquals(20.0,   conv.fromCelsius(20.0, "celsius"),    0.0);
        assertEquals(68.0,   conv.fromCelsius(20.0, "fahrenheit"), 0.0);
        assertEquals(293.2,  conv.fromCelsius(20.0, "kelvin"),     0.0);   //293.15 arrotondato a un decimale
        assertEquals(-40.0,  conv.fromCelsius(-40.0, "fahrenheit"), 0.0);  //dove le due scale si incontrano
        assertEquals(21.5,   conv.fromCelsius(21.4567, "celsius"), 0.0);
        assertTrue(conv.isUnit("kelvin"));
        assertFalse(conv.isUnit("rankine"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void t2_unUnitaSconosciutaEUnErrore() {
        new TempConverter().fromCelsius(20.0, "rankine");
    }

    @Test
    public void t3_ilMassimoInUnSoloThread() {
        TempMaxRecorder rec = new TempMaxRecorder();
        assertTrue(Double.isNaN(rec.max()));
        assertEquals(0, rec.count());
        for( double c : new double[]{ 19.5, 21.2, 20.0, 21.1 } ) rec.record(c);
        assertEquals(21.2, rec.max(), 0.0);
        assertEquals(4, rec.count());
    }

    @Test
    public void t4_posseduto_daUnAttoreNonPerdeMisure() {
        Esito e = ShareVsOwnKt.posseduto(4, 200_000);
        assertEquals("misure perse", e.getAttesi(), e.getCount());
        assertEquals(e.getMaxAtteso(), e.getMax(), 0.0);
    }
}
