package svservice;

import java.math.BigInteger;
import java.util.List;
import svdomain.Q;

/**
 * Le norme che il servizio normato sa calcolare, a partire dalle coordinate di un vettore.
 *
 *   uno     ||v|| = |x| + |y|            somma dei moduli
 *   due     ||v|| = radq(x^2 + y^2)      euclidea
 *   inf     ||v|| = max(|x|, |y|)        del massimo
 *   quadro  ||v|| = x^2 + y^2            NON e' una norma: serve a mostrare che gli assiomi la smascherano
 *
 * Aritmetica esatta. Il QUADRATO di ogni norma e' razionale, e tutti i confronti
 * (palla, disuguaglianza triangolare, parallelogramma) si fanno sui quadrati.
 * Il valore della norma euclidea e' razionale solo se la somma dei quadrati e' un quadrato
 * perfetto: altrimenti si restituisce il termine radq(Q), cioe' la radice quadrata di Q.
 *
 * Le formule usano le coordinate nella base canonica: cambiando base cambierebbe la norma.
 */
public enum Norma {
    UNO("uno", "somma dei moduli |x| + |y|"),
    DUE("due", "euclidea radq(x^2 + y^2)"),
    INF("inf", "del massimo max(|x|,|y|)"),
    QUADRO("quadro", "x^2 + y^2 (non e una norma)");

    public final String nome, descrizione;
    Norma(String nome, String descrizione) { this.nome = nome; this.descrizione = descrizione; }

    public static Norma da(String nome) {
        for (Norma n : values()) if (n.nome.equals(nome)) return n;
        throw new IllegalArgumentException("norma sconosciuta " + nome + " (uno, due, inf, quadro)");
    }

    private static Q abs(Q q) { return q.segno() < 0 ? q.opposto() : q; }

    /** il quadrato della norma: sempre razionale */
    public Q quadrato(List<Q> c) {
        switch (this) {
            case DUE: {
                Q s = Q.ZERO;
                for (Q x : c) s = s.piu(x.per(x));
                return s;
            }
            default: {
                Q v = valoreRazionale(c);
                return v.per(v);
            }
        }
    }

    /** il valore, per le norme il cui valore e' sempre razionale (uno, inf, quadro) */
    private Q valoreRazionale(List<Q> c) {
        Q r = Q.ZERO;
        for (Q x : c) {
            switch (this) {
                case UNO:    r = r.piu(abs(x)); break;
                case INF:    if (abs(x).compareTo(r) > 0) r = abs(x); break;
                case QUADRO: r = r.piu(x.per(x)); break;
                default:     throw new IllegalStateException();
            }
        }
        return r;
    }

    /** il valore della norma come termine: un razionale, oppure radq(Q) */
    public String valore(List<Q> c) {
        return this == DUE ? radice(quadrato(c)) : Codifica.termine(valoreRazionale(c));
    }

    /** la radice quadrata esatta di q >= 0: razionale se num e den sono quadrati perfetti, altrimenti radq(q) */
    public static String radice(Q q) {
        BigInteger n = q.num().sqrt(), d = q.den().sqrt();
        if (n.multiply(n).equals(q.num()) && d.multiply(d).equals(q.den())) return Codifica.termine(Q.of(n, d));
        return "radq(" + Codifica.termine(q) + ")";
    }
}
