package svdomain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * I polinomi di grado al piu' n:  p(x) = c0 + c1 x + ... + cn x^n,  uno spazio di dimensione n+1.
 * Base canonica: 1, x, x^2, ..., x^n (i monomi); le coordinate sono i coefficienti.
 *
 * Poli.di(3) e' lo spazio Poli3 della proposta. Il grado massimo e' un parametro del dominio:
 * lo spazio di TUTTI i polinomi ha dimensione infinita e resta fuori da svservice.
 */
public class Poli implements Dominio<Poli.Polinomio> {

    /** un polinomio, dato dai coefficienti c0, c1, ..., cn (dal termine noto al grado massimo) */
    public record Polinomio(List<Q> coeff) {
        public Polinomio { coeff = List.copyOf(coeff); }

        /** valore in x, con lo schema di Horner */
        public Q valuta(Q x) {
            Q r = Q.ZERO;
            for (int i = coeff.size() - 1; i >= 0; i--) r = r.per(x).piu(coeff.get(i));
            return r;
        }

        /** grado effettivo (-1 per il polinomio nullo) */
        public int grado() {
            for (int i = coeff.size() - 1; i >= 0; i--) if (!coeff.get(i).isZero()) return i;
            return -1;
        }

        /** 1 + 2x - (1/3)x^3 */
        @Override public String toString() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < coeff.size(); i++) {
                Q c = coeff.get(i);
                if (c.isZero()) continue;
                String mon = i == 0 ? "" : (i == 1 ? "x" : "x^" + i);
                Q abs = c.segno() < 0 ? c.opposto() : c;
                String num = (abs.equals(Q.UNO) && i > 0) ? ""
                           : (i > 0 && !abs.den().equals(java.math.BigInteger.ONE)) ? "(" + abs + ")"   //(1/3)x, non 1/3x
                           : abs.toString();
                if (sb.length() == 0) sb.append(c.segno() < 0 ? "-" : "");
                else sb.append(c.segno() < 0 ? " - " : " + ");
                sb.append(num).append(mon);
            }
            return sb.length() == 0 ? "0" : sb.toString();
        }
    }

    private final int n;

    public Poli(int gradoMassimo) {
        if (gradoMassimo < 0) throw new IllegalArgumentException("grado massimo negativo: " + gradoMassimo);
        this.n = gradoMassimo;
    }
    public static Poli di(int gradoMassimo) { return new Poli(gradoMassimo); }

    public int gradoMassimo() { return n; }

    /** p(1, 0, 2) = 1 + 2x^2, completato con zeri fino al grado massimo */
    public Polinomio p(long... coeff) {
        if (coeff.length > n + 1) throw new IllegalArgumentException(nome() + ": troppi coefficienti (" + coeff.length + ")");
        List<Q> c = new ArrayList<>(Collections.nCopies(n + 1, Q.ZERO));
        for (int i = 0; i < coeff.length; i++) c.set(i, Q.of(coeff[i]));
        return new Polinomio(c);
    }

    @Override public String    nome()       { return "Poli" + n; }
    @Override public int       dimensione() { return n + 1; }
    @Override public Polinomio zero()       { return new Polinomio(Collections.nCopies(n + 1, Q.ZERO)); }
    @Override public Polinomio somma(Polinomio a, Polinomio b) {
        List<Q> c = new ArrayList<>();
        for (int i = 0; i <= n; i++) c.add(a.coeff().get(i).piu(b.coeff().get(i)));
        return new Polinomio(c);
    }
    @Override public Polinomio scala(Q k, Polinomio a) {
        List<Q> c = new ArrayList<>();
        for (Q x : a.coeff()) c.add(k.per(x));
        return new Polinomio(c);
    }
    @Override public List<Q>   coordinate(Polinomio v)   { return v.coeff(); }
    @Override public Polinomio daCoordinate(List<Q> c)   {
        if (c.size() != n + 1) throw new IllegalArgumentException(nome() + ": servono " + (n + 1) + " coordinate, non " + c.size());
        return new Polinomio(c);
    }
}
