package svservice;

import alice.tuprolog.Term;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import svdomain.Mat2;
import svdomain.Poli;
import svdomain.Q;
import svdomain.R2;

/** Le codifiche dei tre domini: vec([x,y]), mat([[a,b],[c,d]]), poli([c0,...,cn]). */
public final class Codifiche {
    private Codifiche() { }

    public static final class CodificaR2 implements Codifica<R2.Coppia> {
        @Override public String funtore() { return "vec"; }
        @Override public R2.Coppia vettore(Term t) {
            List<Q> c = Codifica.razionali(Codifica.argomento(t, "vec"));
            if (c.size() != 2) throw new IllegalArgumentException("vec: servono 2 componenti, trovato " + t);
            return new R2.Coppia(c.get(0), c.get(1));
        }
        @Override public String termine(R2.Coppia v) {
            return "vec(" + Codifica.termineRazionali(List.of(v.x(), v.y())) + ")";
        }
    }

    public static final class CodificaMat2 implements Codifica<Mat2.Matrice2> {
        @Override public String funtore() { return "mat"; }
        @Override public Mat2.Matrice2 vettore(Term t) {
            List<Term> righe = Codifica.elementi(Codifica.argomento(t, "mat"));
            if (righe.size() != 2) throw new IllegalArgumentException("mat: servono 2 righe, trovato " + t);
            List<Q> r0 = Codifica.razionali(righe.get(0)), r1 = Codifica.razionali(righe.get(1));
            if (r0.size() != 2 || r1.size() != 2) throw new IllegalArgumentException("mat: righe di 2 elementi, trovato " + t);
            return new Mat2.Matrice2(r0.get(0), r0.get(1), r1.get(0), r1.get(1));
        }
        @Override public String termine(Mat2.Matrice2 m) {
            return "mat([" + Codifica.termineRazionali(List.of(m.a(), m.b())) + ","
                           + Codifica.termineRazionali(List.of(m.c(), m.d())) + "])";
        }
    }

    public static final class CodificaPoli implements Codifica<Poli.Polinomio> {
        private final Poli dominio;
        public CodificaPoli(Poli dominio) { this.dominio = dominio; }
        @Override public String funtore() { return "poli"; }
        @Override public Poli.Polinomio vettore(Term t) {
            List<Q> c = new ArrayList<>(Codifica.razionali(Codifica.argomento(t, "poli")));
            int n = dominio.dimensione();
            if (c.size() > n) throw new IllegalArgumentException(dominio.nome() + ": al massimo " + n + " coefficienti, trovato " + t);
            c.addAll(Collections.nCopies(n - c.size(), Q.ZERO));        //poli([1,2]) = 1 + 2x
            return dominio.daCoordinate(c);
        }
        @Override public String termine(Poli.Polinomio p) {
            return "poli(" + Codifica.termineRazionali(p.coeff()) + ")";
        }
    }
}
