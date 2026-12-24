package svservice;

import alice.tuprolog.Struct;
import alice.tuprolog.Term;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import svdomain.Q;
import unibo.basicomm23.utils.CommUtils;

/**
 * Come i vettori di un dominio viaggiano nei messaggi qak: come termini Prolog.
 *
 *   razionale    3   -2   q(1,3)   q(-5,2)       (anche 0.25: un decimale finito e' un razionale)
 *   R2           vec([3,1])
 *   Mat2         mat([[1,2],[3,4]])
 *   Poli         poli([1,0,2])                     coefficienti dal termine noto; i mancanti valgono 0
 *   liste        [vec([1,0]),vec([1,1])]   [2,q(1,3)]
 *
 * Nessun valore dipende da apici: payloadArg del runtime qak li toglie tutti.
 * La lettura usa tuProlog, lo stesso motore con cui qak legge i messaggi.
 */
public interface Codifica<V> {

    /** il nome del funtore dei vettori: vec, mat, poli */
    String funtore();

    V vettore(Term t);
    String termine(V v);

    /* ------------------------- funzioni comuni a tutte le codifiche ------------------------- */

    static Term leggi(String s) {
        return Term.createTerm(s);
    }

    /** un razionale: un numero Prolog oppure q(N,D) */
    static Q razionale(Term t) {
        Term x = t.getTerm();
        if (x instanceof alice.tuprolog.Number) return Q.parse(x.toString());
        if (x instanceof Struct s && s.getName().equals("q") && s.getArity() == 2)
            return Q.of(new java.math.BigInteger(s.getArg(0).getTerm().toString()),
                        new java.math.BigInteger(s.getArg(1).getTerm().toString()));
        throw new IllegalArgumentException("razionale atteso (3, -2, q(1,3)), trovato " + x);
    }

    static String termine(Q q) {
        return q.den().equals(java.math.BigInteger.ONE) ? q.num().toString() : "q(" + q.num() + "," + q.den() + ")";
    }

    /** gli elementi di una lista Prolog */
    static List<Term> elementi(Term t) {
        Term x = t.getTerm();
        if (!(x instanceof Struct s) || !s.isList()) throw new IllegalArgumentException("lista attesa, trovato " + x);
        List<Term> r = new ArrayList<>();
        Iterator<? extends Term> it = s.listIterator();
        while (it.hasNext()) r.add(it.next().getTerm());
        return r;
    }

    static List<Q> razionali(Term t) {
        return elementi(t).stream().map(Codifica::razionale).collect(Collectors.toList());
    }

    static String termineRazionali(List<Q> qs) {
    	CommUtils.outcyan("Codifica | termineRazionali  qs=" + qs);
    	/*
    	//map(Codifica::termine).collect(Collectors.joining(",", "[", "]");
    	String ss = qs.stream().map(Codifica::termine).collect(Collectors.joining(",", "[", "]"));
    	CommUtils.outcyan("Codifica | termineRazionali  ss=" + ss);
    	//return qs.stream().map(Codifica::termine).collect(Collectors.joining(",", "[", "]"));
        return ss;
        */
    	//Condice equivalente, ma piu' chiara:  
        StringJoiner joiner = new StringJoiner(",", "[", "]");
        for (Q q : qs) {
            joiner.add(Codifica.termine(q));
        }
        String ss = joiner.toString();
    	CommUtils.outcyan("Codifica | termineRazionali  ss=" + ss);
        return ss;
   }
 
    /** l'unico argomento di f(...), controllando il funtore */
    static Term argomento(Term t, String funtore) {
        Term x = t.getTerm();
        if (x instanceof Struct s && s.getName().equals(funtore) && s.getArity() == 1) return s.getArg(0).getTerm();
        throw new IllegalArgumentException(funtore + "(...) atteso, trovato " + x);
    }

    default List<V> vettori(Term t) {
        return elementi(t).stream().map(this::vettore).collect(Collectors.toList());
    }

    default String termineVettori(List<V> vs) {
        return vs.stream().map(this::termine).collect(Collectors.joining(",", "[", "]"));
    }
}
