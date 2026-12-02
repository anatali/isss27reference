package domain;

import static org.junit.Assert.assertEquals;

import java.util.Collections;
import java.util.List;
import org.junit.Test;

/**
 * Test dei vincoli che i requisiti pongono sui tipi del glossario (D10, D11).
 * Non sono test del dominio: non dicono nulla sui valori calcolati, che
 * verranno verificati dopo l'analisi del comportamento della mappa (D8, Sprint1).
 */
public class LogisticParamsTest {

    @Test public void validParamsAreAccepted() {                 // scenario S1
        assertEquals(8, new LogisticParams(2.0, 0.7, 8).n());
    }

    @Test public void boundsAreAccepted() {                      // D10, D11: estremi inclusi
        new LogisticParams(4.0, 0.0, 0);
        new LogisticParams(4.0, 1.0, LogisticParams.N_MAX);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rZeroIsRejected()      { new LogisticParams(0.0, 0.7, 8); }    // D11: 0 < r

    @Test(expected = IllegalArgumentException.class)
    public void negativeRIsRejected()  { new LogisticParams(-2.0, 0.7, 8); }   // D11, scenario S2

    @Test(expected = IllegalArgumentException.class)
    public void rAboveFourIsRejected() { new LogisticParams(5.0, 0.7, 8); }    // D11

    @Test(expected = IllegalArgumentException.class)
    public void x0AboveOneIsRejected() { new LogisticParams(2.0, 1.5, 8); }    // D11

    @Test(expected = IllegalArgumentException.class)
    public void nanIsRejected()        { new LogisticParams(Double.NaN, 0.7, 8); }

    @Test(expected = IllegalArgumentException.class)
    public void nAboveMaxIsRejected()  { new LogisticParams(2.0, 0.7, LogisticParams.N_MAX + 1); } // D10

    @Test public void trajectoryHasNPlusOneValues() {            // D10
        LogisticParams p = new LogisticParams(2.0, 0.7, 8);
        assertEquals(9, new Trajectory(p, Collections.nCopies(9, 0.5)).xs().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void trajectoryWithNValuesIsRejected() {              // D10: N+1, non N
        new Trajectory(new LogisticParams(2.0, 0.7, 8), Collections.nCopies(8, 0.5));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void trajectoryIsImmutable() {
        new Trajectory(new LogisticParams(2.0, 0.7, 1), new java.util.ArrayList<>(List.of(0.7, 0.42))).xs().add(0.0);
    }
}
