package esempiStrutture;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BinaryOperator;

import svdomain.Q;


/*
 * A livello di sistema di tipi Java non può verificare automaticamente l'associatività 
 * (è una proprietà semantica/matematica, non sintattica), quindi la convenzione è documentarla 
 * $$(a * b) * c = a * (b * c) \qquad \forall\, a, b, c \in S$$
 * nel contratto dell'interfaccia e, se utile, aggiungere un helper per verificarla su un campione o nei test.
 * 
 */

/*
 * Cosa cambia davvero rispetto a Magma<S>
 * - Niente parentesi obbligate: puoi scrivere reduce / fold senza dover specificare una strategia di raggruppamento.
 * - Parallelismo sicuro: in uno stream parallelo (o MapReduce), dividere la sequenza in blocchi 
 *   e combinare i risultati parziali produce lo stesso valore finale (a patto che 
 *   non ci siano effetti collaterali o arrotondamenti in virgola mobile che rompano l'uguaglianza esatta).
 *  - Ancora niente elemento neutro: a differenza di un monoide, a un semigruppo non serve 
 *    un valore empty()/identity() (per esempio i numeri interi positivi $\{1, 2, 3, \dots\}$ 
 *    con la somma formano un semigruppo, non un monoide).
 * 
 */
@FunctionalInterface
interface Semigroup<S> extends Magma<S> {
    // Contratto: per ogni a, b, c in S deve valere
    // op(op(a, b), c).equals(op(a, op(b, c)))

    static <S> boolean verificaAssociativita(
            Semigroup<S> sg, S a, S b, S c) {
        S sinistra = sg.op(sg.op(a, b), c);
        S destra   = sg.op(a, sg.op(b, c));
        return Objects.equals(sinistra, destra);
    }
}

@FunctionalInterface
interface SemigroupOther<S> extends Magma<S>, BinaryOperator<S> {
    @Override
    default S apply(S a, S b) {
        return op(a, b);
    }
    static <S> boolean verificaAssociativita(
            Semigroup<S> sg, S a, S b, S c) {
        S sinistra = sg.op(sg.op(a, b), c);
        S destra   = sg.op(a, sg.op(b, c));
        return Objects.equals(sinistra, destra);
    }
}

public class EsempioSemigroup {
    public static void main(String[] args) {
        // Esempio 1: concatenazione di stringhe (associativa, senza neutro necessario)
        Semigroup<String> concat = (a, b) -> a + b;

        System.out.println("Concat associativa: " +
                Semigroup.verificaAssociativita(concat, "a", "b", "c"));

// --------------------------------------------------        
        // Esempio 2: massimo su interi (associativo e commutativo)
        Semigroup<Integer> maxInt = Math::max;

        System.out.println("Max associativo: " +
                Semigroup.verificaAssociativita(maxInt, 3, 1, 7));

     // --------------------------------------------------        
        
        // Esempio 3: composizione di trasformazioni lineari / matrici 2x2
        // (già vista nel contesto delle matrici: (AB)C = A(BC))
        record Mat2(double a, double b, double c, double d) {}
        
        Semigroup<Mat2> mulMat2 = (X, Y) -> new Mat2(
            X.a * Y.a + X.b * Y.c,  X.a * Y.b + X.b * Y.d,
            X.c * Y.a + X.d * Y.c,  X.c * Y.b + X.d * Y.d
        );
 
        Mat2 m1 = new Mat2(1, 2, 0, 1);
        Mat2 m2 = new Mat2(2, 0, 1, 1);
        Mat2 m3 = new Mat2(0, 1, 1, 2);
        System.out.println("Mat2 associativa: " +
            Semigroup.verificaAssociativita(mulMat2, m1, m2, m3));

      // -----------------------------------------------------
        //Esempio 4:
        
        Semigroup<Integer> intsum = (a, b) -> a + b;
        System.out.println("intsum associativo: " +
                Semigroup.verificaAssociativita(intsum, 3, 1, 7));
          
     // --------------------------------------------------
        //Semigroup<T> sg = ...; // definizione del semigruppo
        List<String> ls = List.of("10", "20", "30");
        Optional<String> totaleStr = ls.stream().reduce( concat::op );
        System.out.println(""+totaleStr.orElse("vuoto")); // Output: 102030

        BinaryOperator<Integer> sum = (a, b) -> a + b;
        
        List<Integer> numeri = List.of(10, 20, 30);
        Optional<Integer> totaleNumeri = numeri.stream().reduce( sum ); //sum::apply, (a, b) -> a + b.toString()
        System.out.println(""+totaleNumeri ); // Output: Optional[60]

        
//        List<Integer> vuota = List.of();
//        Optional<Integer> totaleVuoto = vuota.stream().reduce(somma.op());
//        System.out.println(totaleVuoto.isEmpty()); // true
        
    }
}