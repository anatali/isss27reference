package service;

import static org.junit.Assert.assertEquals;

import java.util.Locale;
import org.junit.Test;

/** Sprint1 · Progetto: il confine sistema/dominio, senza rete. */
public class CodecTest {

    @Test public void validRequestHasNoCause() {
        assertEquals("", Codec.check("2.0", "0.7", "8"));
    }

    @Test public void causesAreDistinguished() {                  // Q4
        assertEquals(Codec.MALFORMED, Codec.check("abc", "0.7", "8"));
        assertEquals(Codec.MALFORMED, Codec.check("2.0", "0.7", "8.5"));
        assertEquals(Codec.WRONG_R,   Codec.check("-2", "0.7", "8"));      // S2
        assertEquals(Codec.WRONG_R,   Codec.check("0", "0.7", "8"));       // D11: 0 < r
        assertEquals(Codec.WRONG_X0,  Codec.check("2.0", "1.5", "8"));
        assertEquals(Codec.WRONG_N,   Codec.check("2.0", "0.7", "101"));   // Q5: N_MAX = 100
        assertEquals(Codec.WRONG_R,   Codec.check("NaN", "0.7", "8"));     // NaN: numero, ma non ammesso
    }

    @Test public void valuesHaveTwoDecimals() {                   // Q6, S1
        assertEquals("[0.70,0.42,0.49,0.50,0.50,0.50,0.50,0.50,0.50]", Codec.compute("2", "0.7", "8"));
    }

    @Test public void payloadIgnoresDefaultLocale() {             // Q6: niente virgola decimale
        Locale saved = Locale.getDefault();
        try {
            Locale.setDefault(Locale.ITALY);
            assertEquals("[0.30]", Codec.compute("2", "0.3", "0"));
        } finally {
            Locale.setDefault(saved);
        }
    }
}
