package svdomain;

import static org.junit.Assert.*;
import java.util.List;
import org.junit.Test;

public class DominiTest {

    private static <V> List<Assiomi.Esito> verifica(Dominio<V> d) { return Assiomi.verifica(d, 42L, 300); }

    private static String violati(List<Assiomi.Esito> esiti) {
        return esiti.stream().filter(e -> !e.ok()).map(Assiomi.Esito::assioma).toList().toString();
    }

    @Test public void r2SpazioVettoriale()   { List<Assiomi.Esito> e = verifica(new R2());    assertTrue(violati(e), Assiomi.tuttiValidi(e)); }
    @Test public void mat2SpazioVettoriale() { List<Assiomi.Esito> e = verifica(new Mat2());  assertTrue(violati(e), Assiomi.tuttiValidi(e)); }
    @Test public void poli3SpazioVettoriale(){ List<Assiomi.Esito> e = verifica(Poli.di(3)); assertTrue(violati(e), Assiomi.tuttiValidi(e)); }
    @Test public void poli0SpazioVettoriale(){ List<Assiomi.Esito> e = verifica(Poli.di(0)); assertTrue(violati(e), Assiomi.tuttiValidi(e)); }

    /** il dominio truccato viene smascherato, e proprio sugli assiomi che il suo prodotto per scalare viola */
    @Test public void truccatoSmascherato() {
        List<Assiomi.Esito> e = verifica(new R2Truccato());
        assertFalse(Assiomi.tuttiValidi(e));
        assertEquals("[v + (-1)v = 0, (c + k)v = cv + kv, coordinate(cv) = c coordinate(v)]", violati(e));
    }

    @Test public void dimensioniEBasiCanoniche() {
        assertEquals(2, new R2().dimensione());
        assertEquals(4, new Mat2().dimensione());
        assertEquals(4, Poli.di(3).dimensione());
        assertEquals("[(1, 0), (0, 1)]", new R2().baseCanonica().toString());
        assertEquals("[[[1, 0], [0, 0]], [[0, 1], [0, 0]], [[0, 0], [1, 0]], [[0, 0], [0, 1]]]", new Mat2().baseCanonica().toString());
        assertEquals("[1, x, x^2, x^3]", Poli.di(3).baseCanonica().toString());
    }

    @Test public void combinazioneLineare() {
        R2 r2 = new R2();
        //base non ortogonale e1 = (1,0), e2 = (1,1): 2 e1 + e2 = (3,1)  (l'esempio del documento sullo spazio duale)
        assertEquals(R2.v(3, 1), r2.combina(List.of(Q.of(2), Q.of(1)), List.of(R2.v(1, 0), R2.v(1, 1))));
        Mat2 m = new Mat2();
        assertEquals(Mat2.m(3, -1, 1, 3), m.combina(List.of(Q.of(3), Q.of(-1)), List.of(Mat2.m(1, 0, 0, 1), Mat2.m(0, 1, -1, 0))));
        //la combinazione vuota e' lo zero
        assertEquals(r2.zero(), r2.combina(List.of(), List.of()));
    }

    @Test(expected = IllegalArgumentException.class) public void coordinateSbagliate() { new R2().daCoordinate(List.of(Q.UNO)); }
}
