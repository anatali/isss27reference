package svdomain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import unibo.basicomm23.utils.CommUtils;

/**
 * Le nozioni di base di uno spazio vettoriale, rese CALCOLABILI per un dominio qualsiasi.
 *
 * Le definizioni dei matematici parlano di vettori; gli algoritmi lavorano sulle coordinate.
 * Ogni operazione mette le coordinate dei vettori come COLONNE di una matrice e la riduce
 * con Gauss. Il passaggio e' lecito perche' coordinate() e' lineare e invertibile
 * (le proprieta' verificate da Assiomi nello sprint 0): una relazione lineare tra vettori
 * vale se e solo se vale tra le loro coordinate.
 *
 *   relazione(vs)          coefficienti non tutti nulli con c1 v1 + ... + ck vk = 0, se esistono
 *   comeCombinazione(v,vs) coefficienti con c1 v1 + ... + ck vk = v, se v sta nello span
 *   dimensione(vs)         dimensione dello span = rango
 *   estraiBase(vs)         una base dello span, scelta tra i vettori dati
 *   coordinate(v, base)    le coordinate di v in una base (anche di un sottospazio)
 *   cambioBase(da, a)      la matrice M con coord_a(v) = M coord_da(v)
 */
public class Vspace<V> {
    private final Dominio<V> d;

    public Vspace(Dominio<V> d) { this.d = d; }
    public Dominio<V> dominio() { return d; }

    /** la combinazione lineare (gia' nel dominio: e' un'operazione derivata) */
    public V combina(List<Q> coeff, List<V> vs) { return d.combina(coeff, vs); }

    /** se i vettori sono dipendenti, una relazione non banale che lo dimostra; vuoto se indipendenti */
    public Optional<List<Q>> relazione(List<V> vs) {
    	CommUtils.outcyan("Vspace | relazione  vs=" + vs);
        Gauss.Ridotta g = Gauss.riduci(colonne(vs, null));
        int k = vs.size();
        for (int j = 0; j < k; j++) {
            if (g.pivot().contains(j)) continue;
            //colonna libera j: c_j = 1, le variabili dei pivot si ricavano, le altre libere valgono 0
            List<Q> c = new ArrayList<>(Collections.nCopies(k, Q.ZERO));
            c.set(j, Q.UNO);
            for (int i = 0; i < g.rango(); i++) c.set(g.pivot().get(i), g.r()[i][j].opposto());
            CommUtils.outcyan("Vspace | relazione  return " + Optional.of(c));
            return Optional.of(c);
        }
        CommUtils.outcyan("Vspace | relazione  return " + Optional.empty());
        return Optional.empty();
    }

    public boolean dipendenti(List<V> vs) { 
    	CommUtils.outmagenta(  "Vspace | dipendenti ? " + vs);
    	return relazione(vs).isPresent(); 
    }

    /** se v sta nello span dei vettori, i coefficienti di una combinazione che lo da'; vuoto altrimenti */
    public Optional<List<Q>> comeCombinazione(V v, List<V> vs) {
        int k = vs.size();
        Gauss.Ridotta g = Gauss.riduci(colonne(vs, v));
        if (g.pivot().contains(k)) return Optional.empty();       //pivot nell'ultima colonna: sistema impossibile
        List<Q> c = new ArrayList<>(Collections.nCopies(k, Q.ZERO));
        for (int i = 0; i < g.rango(); i++) c.set(g.pivot().get(i), g.r()[i][k]);
        return Optional.of(c);
    }

    public int dimensione(List<V> vs) { return Gauss.riduci(colonne(vs, null)).rango(); }

    /** i vettori che corrispondono alle colonne dei pivot: una base dello span, nell'ordine dato */
    public List<V> estraiBase(List<V> vs) {
        List<V> base = new ArrayList<>();
        for (int j : Gauss.riduci(colonne(vs, null)).pivot()) base.add(vs.get(j));
        return base;
    }

    /** le coordinate di v nella base data; errore se la base ha vettori dipendenti o v non sta nel suo span */
    public List<Q> coordinate(V v, List<V> base) {
        Optional<List<Q>> rel = relazione(base);
        if (rel.isPresent())
            throw new IllegalArgumentException("non forma una base: vettori dipendenti, relazione " + rel.get());
        return comeCombinazione(v, base).orElseThrow(() ->
            new IllegalArgumentException("il vettore " + v + " non sta nello span della base"));
    }

    /**
     * La matrice di cambio di base dalla base 'da' alla base 'a' (basi dello stesso sottospazio):
     * la colonna j contiene le coordinate di da_j nella base a, quindi coord_a(v) = M coord_da(v).
     * Restituita per righe.
     */
    public List<List<Q>> cambioBase(List<V> da, List<V> a) {
        if (relazione(da).isPresent()) throw new IllegalArgumentException("la base di partenza ha vettori dipendenti");
        if (da.size() != a.size())
            throw new IllegalArgumentException("basi di dimensione diversa: " + da.size() + " e " + a.size());
        List<List<Q>> colonne = new ArrayList<>();
        for (V v : da) colonne.add(coordinate(v, a));            //verifica anche che a sia una base e che lo span sia lo stesso
        List<List<Q>> righe = new ArrayList<>();
        for (int i = 0; i < a.size(); i++) {
            List<Q> riga = new ArrayList<>();
            for (List<Q> col : colonne) riga.add(col.get(i));
            righe.add(riga);
        }
        return righe;
    }

    /* ------------------------------------------------------------------------------ */

    /** la matrice (dimensione x k[+1]) che ha come colonne le coordinate dei vettori (ed eventualmente di extra) */
    private Q[][] colonne(List<V> vs, V extra) {
        int n = d.dimensione(), k = vs.size() + (extra == null ? 0 : 1);
        Q[][] a = new Q[n][k];
        for (int j = 0; j < k; j++) {
            List<Q> c = d.coordinate(j < vs.size() ? vs.get(j) : extra);
            for (int i = 0; i < n; i++) a[i][j] = c.get(i);
        }
        return a;
    }
}
