package svdomain;

import static org.junit.Assert.*;
import java.util.List;
import org.junit.Test;

public class PolinomioTest {
    private final Poli p3 = Poli.di(3);

    @Test public void scrittura() {
        assertEquals("1 + 2x^2", p3.p(1, 0, 2).toString());
        assertEquals("-x + x^3", p3.p(0, -1, 0, 1).toString());
        assertEquals("0", p3.zero().toString());
        Poli.Polinomio q = p3.daCoordinate(List.of(Q.of(1, 2), Q.ZERO, Q.ZERO, Q.of(-1, 3)));
        assertEquals("1/2 - (1/3)x^3", q.toString());
    }

    @Test public void valutaEGrado() {
        Poli.Polinomio p = p3.p(1, 2, 1);                  //(1 + x)^2
        assertEquals(Q.of(9), p.valuta(Q.of(2)));
        assertEquals(Q.of(9, 4), p.valuta(Q.of(1, 2)));
        assertEquals(2, p.grado());
        assertEquals(-1, p3.zero().grado());
    }

    /** la combinazione 1*1 - 2*(1 + x) + (1 + x)^2 vale x^2 */
    @Test public void combinazione() {
        Poli.Polinomio r = p3.combina(List.of(Q.of(1), Q.of(-2), Q.of(1)), List.of(p3.p(1), p3.p(1, 1), p3.p(1, 2, 1)));
        assertEquals(p3.p(0, 0, 1), r);
    }

    @Test(expected = IllegalArgumentException.class) public void gradoTroppoAlto() { p3.p(1, 2, 3, 4, 5); }
}
