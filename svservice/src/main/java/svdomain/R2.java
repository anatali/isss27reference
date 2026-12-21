package svdomain;

import java.util.List;

/**
 * Il piano: coppie (x, y) con la somma e il prodotto per scalare componente per componente.
 * Base canonica: (1, 0), (0, 1).
 */
public class R2 implements Dominio<R2.Coppia> {

    /** un vettore del piano */
    public record Coppia(Q x, Q y) {
        @Override public String toString() { return "(" + x + ", " + y + ")"; }
    }

    public static Coppia v(long x, long y) { return new Coppia(Q.of(x), Q.of(y)); }

    @Override public String nome()       { return "R2"; }
    @Override public int    dimensione() { return 2; }
    @Override public Coppia zero()       { return new Coppia(Q.ZERO, Q.ZERO); }
    @Override public Coppia somma(Coppia a, Coppia b) { return new Coppia(a.x().piu(b.x()), a.y().piu(b.y())); }
    @Override public Coppia scala(Q c, Coppia a)      { return new Coppia(c.per(a.x()), c.per(a.y())); }
    @Override public List<Q> coordinate(Coppia v)     { return List.of(v.x(), v.y()); }
    @Override public Coppia daCoordinate(List<Q> c)   {
        if (c.size() != 2) throw new IllegalArgumentException("R2: servono 2 coordinate, non " + c.size());
        return new Coppia(c.get(0), c.get(1));
    }
}
