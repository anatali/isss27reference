package domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

/**
 * Sprint1 · Test del DOMINIO. N <= N_MAX = 100 (Q5): un test per ogni comportamento della mappa
 * individuato nell'analisi del dominio (slide 5-6) e proposto al committente
 * negli scenari S3-S10 (docs/scenari.md). Non usano rete ne' attori.
 *
 * Il criterio di correttezza (D8) e' ancora un'assunzione: qui si confrontano
 * valori con una tolleranza dove la matematica fornisce un valore esatto, e
 * proprieta' (intervallo, periodo) dove non lo fornisce.
 */
public class LogisticMapTest {

    static final double EPS = 1e-6;

    private static List<Double> xs(double r, double x0, int n) {
        return LogisticMap.orbit(new LogisticParams(r, x0, n)).xs();
    }
    private static double last(List<Double> xs) { return xs.get(xs.size() - 1); }

    @Test public void nZeroGivesOnlyX0() {                           // S9 · D10
        assertEquals(List.of(0.3), xs(2.0, 0.3, 0));
    }

    @Test public void superstableFixedPoint() {                      // S1 · r = 2
        assertEquals(0.5, last(xs(2.0, 0.7, 8)), EPS);
    }

    @Test public void extinctionForRUpToOne() {                      // S3 · 0 < r <= 1
        assertEquals(0.0, last(xs(0.5, 0.5, 20)), EPS);
    }

    @Test public void convergenceToFixedPoint() {                    // S4 · 1 < r <= 3
        double r = 2.8;
        assertEquals(1 - 1 / r, last(xs(r, 0.2, 100)), EPS);
    }

    @Test public void periodTwo() {                                  // S5 · 3 < r < 1+sqrt(6)
        double r = 3.2, s = Math.sqrt((r - 3) * (r + 1));
        List<Double> v = xs(r, 0.2, 100);
        double lo = (r + 1 - s) / (2 * r), hi = (r + 1 + s) / (2 * r);
        double a = last(v), b = v.get(v.size() - 2);
        assertEquals(Math.min(a, b), lo, EPS);
        assertEquals(Math.max(a, b), hi, EPS);
    }

    @Test public void periodFour() {                                 // S6 · r = 3.5
        List<Double> v = xs(3.5, 0.2, 100);
        int n = v.size() - 1;
        assertEquals(v.get(n), v.get(n - 4), EPS);
        assertTrue("non di periodo 2", Math.abs(v.get(n) - v.get(n - 2)) > 0.01);
    }

    @Test public void periodThreeWindow() {                          // S7 · r = 3.83, dentro il caos
        List<Double> v = xs(3.83, 0.2, 100);
        int n = v.size() - 1;
        assertEquals(v.get(n), v.get(n - 3), EPS);
    }

    @Test public void chaosStaysInUnitInterval() {                   // S8 · r = 4
        for (double x : xs(4.0, 0.2, LogisticParams.N_MAX))
            assertTrue("fuori da [0,1]: " + x, 0.0 <= x && x <= 1.0);
    }

    @Test public void degenerateStartingPoints() {                   // S10
        assertEquals(0.0, last(xs(3.7, 0.0, 5)), 0.0);
        assertEquals(0.0, last(xs(3.7, 1.0, 5)), 0.0);
        assertEquals(List.of(0.5, 1.0, 0.0, 0.0), xs(4.0, 0.5, 3)); // r=4: 0.5 -> 1 -> 0
    }

    /** Dominio e sistema si toccano: nel caos un errore di 1e-15 diventa dell'ordine dei valori. */
    @Test public void sensitivityToInitialConditions() {             // slide 10 · D8
        List<Double> a = xs(4.0, 0.2, 60), b = xs(4.0, 0.2 + 1e-15, 60);
        assertTrue(Math.abs(a.get(10) - b.get(10)) < 1e-9);
        assertTrue(Math.abs(a.get(60) - b.get(60)) > 1e-2);
    }

    /** Vicino a una biforcazione la convergenza e' lentissima: incide su N_max e sull'oracolo. */
    @Test public void slowConvergenceAtROfThree() {                  // slide 6 · D10, D8
        List<Double> v = xs(3.0, 0.2, LogisticParams.N_MAX);
        assertTrue(Math.abs(last(v) - 2.0 / 3.0) > 1e-3);
    }
}
