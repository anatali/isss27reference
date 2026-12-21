package svdomain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

/**
 * Gli assiomi di spazio vettoriale come PROPRIETA' VERIFICABILI.
 *
 * Il sistema dei tipi garantisce che un Dominio abbia le operazioni giuste (zero, somma,
 * scala, ...), ma non che si comportino come in uno spazio vettoriale. verifica() prova
 * ogni assioma su vettori e scalari casuali e, se trova un caso che lo viola, lo riporta
 * come controesempio. Un controesempio prova che il dominio NON e' uno spazio vettoriale;
 * nessun controesempio dopo molte prove non e' una dimostrazione, ma un buon indizio.
 *
 * Oltre agli 8 assiomi si verifica che la rappresentazione in coordinate sia coerente:
 * coordinate e daCoordinate sono l'una l'inversa dell'altra e coordinate e' lineare.
 * E' cio' che permettera' ai servizi di calcolare con le coordinate al posto dei vettori.
 */
public final class Assiomi {
    private Assiomi() { }

    /** l'esito della verifica di un assioma; controesempio e' null se l'assioma ha retto */
    public record Esito(String assioma, boolean ok, int prove, String controesempio) {
        @Override public String toString() {
            return (ok ? "  ok    " : "  VIOLATO ") + assioma + (ok ? "   (" + prove + " prove)" : "\n          controesempio: " + controesempio);
        }
    }

    /** razionale casuale con numeratore in [-9, 9] e denominatore in [1, 6] */
    public static Q scalareCasuale(Random r) {
        return Q.of(r.nextInt(19) - 9, r.nextInt(6) + 1);
    }

    public static <V> List<Esito> verifica(Dominio<V> d, long seme, int prove) {
        Random r = new Random(seme);
        List<Esito> esiti = new ArrayList<>();
        //ciascun assioma: dato un "caso" (vettori u, v, w e scalari c, k) restituisce null se vale,
        //oppure la descrizione del controesempio
        esiti.add(prova("(u + v) + w = u + (v + w)", prove, r, d, x -> {
            V a = d.somma(d.somma(x.u, x.v), x.w), b = d.somma(x.u, d.somma(x.v, x.w));
            return a.equals(b) ? null : x.uvw() + "  ->  " + a + "  !=  " + b;
        }));
        esiti.add(prova("u + v = v + u", prove, r, d, x -> {
            V a = d.somma(x.u, x.v), b = d.somma(x.v, x.u);
            return a.equals(b) ? null : x.uv() + "  ->  " + a + "  !=  " + b;
        }));
        esiti.add(prova("v + 0 = v", prove, r, d, x -> {
            V a = d.somma(x.v, d.zero());
            return a.equals(x.v) ? null : "v = " + x.v + "  ->  " + a;
        }));
        esiti.add(prova("v + (-1)v = 0", prove, r, d, x -> {
            V a = d.somma(x.v, d.scala(Q.MENOUNO, x.v));
            return a.equals(d.zero()) ? null : "v = " + x.v + "  ->  " + a;
        }));
        esiti.add(prova("c(u + v) = cu + cv", prove, r, d, x -> {
            V a = d.scala(x.c, d.somma(x.u, x.v)), b = d.somma(d.scala(x.c, x.u), d.scala(x.c, x.v));
            return a.equals(b) ? null : "c = " + x.c + ", " + x.uv() + "  ->  " + a + "  !=  " + b;
        }));
        esiti.add(prova("(c + k)v = cv + kv", prove, r, d, x -> {
            V a = d.scala(x.c.piu(x.k), x.v), b = d.somma(d.scala(x.c, x.v), d.scala(x.k, x.v));
            return a.equals(b) ? null : "c = " + x.c + ", k = " + x.k + ", v = " + x.v + "  ->  " + a + "  !=  " + b;
        }));
        esiti.add(prova("(ck)v = c(kv)", prove, r, d, x -> {
            V a = d.scala(x.c.per(x.k), x.v), b = d.scala(x.c, d.scala(x.k, x.v));
            return a.equals(b) ? null : "c = " + x.c + ", k = " + x.k + ", v = " + x.v + "  ->  " + a + "  !=  " + b;
        }));
        esiti.add(prova("1v = v", prove, r, d, x -> {
            V a = d.scala(Q.UNO, x.v);
            return a.equals(x.v) ? null : "v = " + x.v + "  ->  " + a;
        }));
        //coerenza della rappresentazione in coordinate
        esiti.add(prova("daCoordinate(coordinate(v)) = v", prove, r, d, x -> {
            V a = d.daCoordinate(d.coordinate(x.v));
            return a.equals(x.v) ? null : "v = " + x.v + "  ->  " + a;
        }));
        esiti.add(prova("coordinate(u + v) = coordinate(u) + coordinate(v)", prove, r, d, x -> {
            List<Q> a = d.coordinate(d.somma(x.u, x.v)), cu = d.coordinate(x.u), cv = d.coordinate(x.v);
            List<Q> b = new ArrayList<>();
            for (int i = 0; i < cu.size(); i++) b.add(cu.get(i).piu(cv.get(i)));
            return a.equals(b) ? null : x.uv() + "  ->  " + a + "  !=  " + b;
        }));
        esiti.add(prova("coordinate(cv) = c coordinate(v)", prove, r, d, x -> {
            List<Q> a = d.coordinate(d.scala(x.c, x.v)), b = new ArrayList<>();
            for (Q q : d.coordinate(x.v)) b.add(x.c.per(q));
            return a.equals(b) ? null : "c = " + x.c + ", v = " + x.v + "  ->  " + a + "  !=  " + b;
        }));
        return esiti;
    }

    public static <V> boolean tuttiValidi(List<Esito> esiti) {
        return esiti.stream().allMatch(Esito::ok);
    }

    /* ---------------------------------------------------------------------------------- */

    /** un caso di prova: tre vettori e due scalari casuali */
    private static final class Caso<V> {
        final V u, v, w; final Q c, k;
        Caso(Dominio<V> d, Random r) {
            u = d.casuale(r); v = d.casuale(r); w = d.casuale(r);
            c = scalareCasuale(r); k = scalareCasuale(r);
        }
        String uv()  { return "u = " + u + ", v = " + v; }
        String uvw() { return uv() + ", w = " + w; }
    }

    private static <V> Esito prova(String nome, int prove, Random r, Dominio<V> d, Function<Caso<V>, String> controllo) {
        for (int i = 0; i < prove; i++) {
            String controesempio = controllo.apply(new Caso<>(d, r));
            if (controesempio != null) return new Esito(nome, false, i + 1, controesempio);
        }
        return new Esito(nome, true, prove, null);
    }
}
