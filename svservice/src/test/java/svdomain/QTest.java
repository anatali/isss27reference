package svdomain;

import static org.junit.Assert.*;
import org.junit.Test;

public class QTest {

    @Test public void normalizzazione() {
        assertEquals(Q.of(1, 2), Q.of(2, 4));
        assertEquals(Q.of(-1, 2), Q.of(1, -2));
        assertEquals("-1/2", Q.of(3, -6).toString());
        assertEquals("0", Q.of(0, 7).toString());
        assertEquals(Q.ZERO, Q.of(0, -5));
        assertEquals(Q.of(2, 4).hashCode(), Q.of(1, 2).hashCode());
    }

    @Test public void operazioni() {
        assertEquals(Q.of(5, 6), Q.of(1, 2).piu(Q.of(1, 3)));
        assertEquals(Q.of(1, 6), Q.of(1, 2).meno(Q.of(1, 3)));
        assertEquals(Q.of(1, 6), Q.of(1, 2).per(Q.of(1, 3)));
        assertEquals(Q.of(3, 2), Q.of(1, 2).diviso(Q.of(1, 3)));
        assertEquals(Q.of(-3, 2), Q.of(2, -3).inverso());
        assertEquals(Q.of(3, 10), Q.parse("0.1").piu(Q.parse("0.2")));     //con i double: 0.30000000000000004
    }

    @Test public void parse() {
        assertEquals(Q.of(-2, 5), Q.parse(" -2 / 5 "));
        assertEquals(Q.of(-157, 25), Q.parse("-6.28"));
        assertEquals(Q.of(1, 1000), Q.parse("1e-3"));
        assertEquals(Q.of(1200), Q.parse("1.2e3"));
        assertEquals(Q.of(7), Q.parse("7"));
    }

    @Test public void confronto() {
        assertTrue(Q.of(1, 3).compareTo(Q.of(1, 2)) < 0);
        assertTrue(Q.of(-1, 2).compareTo(Q.of(-1, 3)) < 0);
        assertEquals(0, Q.of(2, 4).compareTo(Q.of(1, 2)));
    }

    @Test(expected = ArithmeticException.class) public void denominatoreNullo() { Q.of(1, 0); }
    @Test(expected = ArithmeticException.class) public void divisionePerZero()  { Q.UNO.diviso(Q.ZERO); }
}
