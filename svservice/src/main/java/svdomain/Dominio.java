package svdomain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Il contratto di uno spazio vettoriale di dimensione finita sui razionali.
 *
 * Un Dominio e' un MODELLO della struttura "spazio vettoriale": dice che cosa sono i
 * vettori (il tipo V) e come si sommano e si moltiplicano per uno scalare.
 * La struttura e' la stessa per tutti i domini (R2, Mat2, Poli); cambiano gli oggetti.
 *
 * Operazioni PRIMITIVE (le fornisce ogni dominio):
 *   zero, somma, scala            - la struttura di spazio vettoriale
 *   coordinate, daCoordinate      - la rappresentazione: il passaggio da V a Q^n e ritorno
 *                                   nella base canonica del dominio
 * Operazioni DERIVATE (definite qui, una volta per tutti i domini):
 *   opposto, differenza, combina, baseCanonica, casuale
 *
 * Gli assiomi che le primitive devono rispettare non si possono esprimere nel sistema
 * dei tipi di Java: sono verificati, su vettori casuali, da Assiomi.verifica.
 *
 * NB: gli scalari sono razionali (Q), quindi R2 e' in realta' Q^2. Tutte le nozioni di
 * combinazione lineare, base, dimensione e coordinate restano identiche.
 */
public interface Dominio<V> {

    /** nome del dominio, ad esempio "R2", "Mat2", "Poli3" */
    String nome();

    /** numero delle coordinate della rappresentazione = dimensione dello spazio */
    int dimensione();

    V zero();
    V somma(V a, V b);
    V scala(Q c, V a);

    /** coordinate di v nella base canonica del dominio (lista di dimensione() razionali) */
    List<Q> coordinate(V v);

    /** il vettore che ha le coordinate date nella base canonica */
    V daCoordinate(List<Q> c);

    /* ------------------------------ operazioni derivate ------------------------------ */

    default V opposto(V a)           { return scala(Q.MENOUNO, a); }
    default V differenza(V a, V b)   { return somma(a, opposto(b)); }

    /** la combinazione lineare c1*v1 + ... + ck*vk */
    default V combina(List<Q> coefficienti, List<V> vettori) {
        if (coefficienti.size() != vettori.size())
            throw new IllegalArgumentException(coefficienti.size() + " coefficienti per " + vettori.size() + " vettori");
        V r = zero();
        for (int i = 0; i < vettori.size(); i++) r = somma(r, scala(coefficienti.get(i), vettori.get(i)));
        return r;
    }

    /** e_i ha coordinata 1 in posizione i e 0 altrove */
    default List<V> baseCanonica() {
        List<V> base = new ArrayList<>();
        for (int i = 0; i < dimensione(); i++) {
            List<Q> c = new ArrayList<>(Collections.nCopies(dimensione(), Q.ZERO));
            c.set(i, Q.UNO);
            base.add(daCoordinate(c));
        }
        return base;
    }

    /** un vettore con coordinate razionali piccole e casuali (per verificare gli assiomi) */
    default V casuale(Random r) {
        List<Q> c = new ArrayList<>();
        for (int i = 0; i < dimensione(); i++) c.add(Assiomi.scalareCasuale(r));
        return daCoordinate(c);
    }
}
