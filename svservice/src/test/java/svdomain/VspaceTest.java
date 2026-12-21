package svdomain;

import static org.junit.Assert.*;
import java.util.List;
import java.util.Optional;
import org.junit.Test;

public class VspaceTest {
    private final Vspace<R2.Coppia> r2 = new Vspace<>(new R2());
    private final Poli p3 = Poli.di(3);
    private final Vspace<Poli.Polinomio> poli = new Vspace<>(p3);
    private final Vspace<Mat2.Matrice2> mat = new Vspace<>(new Mat2());

    private static List<Q> qs(long... v) { return java.util.Arrays.stream(v).mapToObj(Q::of).toList(); }

    @Test public void dipendenzaConTestimone() {
        List<R2.Coppia> vs = List.of(R2.v(1, 2), R2.v(2, 4), R2.v(0, 1));
        Optional<List<Q>> rel = r2.relazione(vs);
        assertTrue(rel.isPresent());
        //il testimone e' verificabile: la combinazione con quei coefficienti e' il vettore nullo
        assertEquals(new R2().zero(), r2.combina(rel.get(), vs));
        assertEquals(qs(-2, 1, 0), rel.get());
        assertFalse(r2.dipendenti(List.of(R2.v(1, 0), R2.v(1, 1))));
        assertTrue(r2.dipendenti(List.of(R2.v(1, 0), R2.v(0, 1), R2.v(5, 7))));   //tre vettori nel piano
        assertTrue(r2.dipendenti(List.of(new R2().zero())));                   //lo zero e' sempre dipendente
        assertFalse(r2.dipendenti(List.of()));                                  //l'insieme vuoto e' indipendente
    }

    @Test public void spanEDimensione() {
        List<Poli.Polinomio> vs = List.of(p3.p(1, 1), p3.p(0, 1, 1), p3.p(1, 2, 1));   //il terzo e' la somma dei primi due
        assertEquals(2, poli.dimensione(vs));
        assertEquals(List.of(p3.p(1, 1), p3.p(0, 1, 1)), poli.estraiBase(vs));
        assertEquals(Optional.of(qs(1, 1, 0)), poli.comeCombinazione(p3.p(1, 2, 1), vs));
        assertEquals(Optional.empty(), poli.comeCombinazione(p3.p(0, 0, 0, 1), vs));        //x^3 non ci sta
        assertEquals(0, poli.dimensione(List.of()));
        assertEquals(4, mat.dimensione(new Mat2().baseCanonica()));
    }

    /** la base non ortogonale del documento sullo spazio duale: (3,1) = 2 e1 + e2 */
    @Test public void coordinateInBaseNonOrtogonale() {
        assertEquals(qs(2, 1), r2.coordinate(R2.v(3, 1), List.of(R2.v(1, 0), R2.v(1, 1))));
    }

    @Test public void coordinateInUnSottospazio() {
        //le matrici simmetriche hanno dimensione 3; base: [[1,0],[0,0]], [[0,1],[1,0]], [[0,0],[0,1]]
        List<Mat2.Matrice2> sim = List.of(Mat2.m(1, 0, 0, 0), Mat2.m(0, 1, 1, 0), Mat2.m(0, 0, 0, 1));
        assertEquals(qs(2, 5, -3), mat.coordinate(Mat2.m(2, 5, 5, -3), sim));
        try { mat.coordinate(Mat2.m(0, 1, 0, 0), sim); fail("non simmetrica"); }
        catch (IllegalArgumentException e) { assertTrue(e.getMessage().contains("span")); }
    }

    @Test(expected = IllegalArgumentException.class) public void baseDipendente() {
        r2.coordinate(R2.v(1, 1), List.of(R2.v(1, 0), R2.v(2, 0)));
    }

    /** dalla base (1+x)^k alla base dei monomi: il triangolo di Tartaglia */
    @Test public void cambioBaseTartaglia() {
        List<Poli.Polinomio> monomi = p3.baseCanonica();
        List<Poli.Polinomio> potenze = List.of(p3.p(1), p3.p(1, 1), p3.p(1, 2, 1), p3.p(1, 3, 3, 1));
        List<List<Q>> m = poli.cambioBase(potenze, monomi);
        assertEquals(List.of(qs(1, 1, 1, 1), qs(0, 1, 2, 3), qs(0, 0, 1, 3), qs(0, 0, 0, 1)), m);
        //nell'altro verso: Tartaglia con i segni alterni (x = (1+x) - 1, ...)
        List<List<Q>> inv = poli.cambioBase(monomi, potenze);
        assertEquals(List.of(qs(1, -1, 1, -1), qs(0, 1, -2, 3), qs(0, 0, 1, -3), qs(0, 0, 0, 1)), inv);
    }

    @Test(expected = IllegalArgumentException.class) public void cambioBaseSpanDiversi() {
        r2.cambioBase(List.of(R2.v(1, 0)), List.of(R2.v(0, 1)));
    }

    @Test public void conRazionali() {
        List<R2.Coppia> b = List.of(new R2.Coppia(Q.of(1, 2), Q.of(1, 3)), new R2.Coppia(Q.of(1, 4), Q.of(1, 5)));
        R2.Coppia v = new R2.Coppia(Q.UNO, Q.UNO);
        List<Q> c = r2.coordinate(v, b);
        assertEquals(v, r2.combina(c, b));
        assertEquals(List.of(Q.of(-3), Q.of(10)), c);     //-3(1/2,1/3) + 10(1/4,1/5) = (1,1)
    }
}
