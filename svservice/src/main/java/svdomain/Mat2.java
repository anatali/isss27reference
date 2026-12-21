package svdomain;

import java.util.List;

/**
 * Le matrici 2x2 | a b |
 *                | c d |
 * con la somma e il prodotto per scalare elemento per elemento: uno spazio di dimensione 4.
 * Base canonica: le quattro matrici con un solo 1, nell'ordine a, b, c, d.
 *
 * Il prodotto tra matrici NON fa parte della struttura di spazio vettoriale:
 * qui non compare. Comparira' (come composizione di applicazioni lineari) in uno sprint successivo.
 */
public class Mat2 implements Dominio<Mat2.Matrice2> {

    /** una matrice 2x2 */
    public record Matrice2(Q a, Q b, Q c, Q d) {
        @Override public String toString() { return "[[" + a + ", " + b + "], [" + c + ", " + d + "]]"; }
    }

    public static Matrice2 m(long a, long b, long c, long d) {
        return new Matrice2(Q.of(a), Q.of(b), Q.of(c), Q.of(d));
    }

    @Override public String   nome()       { return "Mat2"; }
    @Override public int      dimensione() { return 4; }
    @Override public Matrice2 zero()       { return new Matrice2(Q.ZERO, Q.ZERO, Q.ZERO, Q.ZERO); }
    @Override public Matrice2 somma(Matrice2 x, Matrice2 y) {
        return new Matrice2(x.a().piu(y.a()), x.b().piu(y.b()), x.c().piu(y.c()), x.d().piu(y.d()));
    }
    @Override public Matrice2 scala(Q k, Matrice2 x) {
        return new Matrice2(k.per(x.a()), k.per(x.b()), k.per(x.c()), k.per(x.d()));
    }
    @Override public List<Q> coordinate(Matrice2 x) { return List.of(x.a(), x.b(), x.c(), x.d()); }
    @Override public Matrice2 daCoordinate(List<Q> c) {
        if (c.size() != 4) throw new IllegalArgumentException("Mat2: servono 4 coordinate, non " + c.size());
        return new Matrice2(c.get(0), c.get(1), c.get(2), c.get(3));
    }
}
