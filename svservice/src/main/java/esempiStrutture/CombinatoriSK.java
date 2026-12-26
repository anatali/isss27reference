package esempiStrutture;
import java.util.function.Function;
import unibo.basicomm23.utils.CommUtils;

public class CombinatoriSK {
/*
Dettagli extra rispetto a ML

Chiamata esplicita .apply(...): in Java non esiste l'applicazione di funzione per semplice giustapposizione (p r), 
quindi p r (q r) diventa p.apply(r).apply(q.apply(r)).

Tipi generici espliciti su S(): a differenza del type inference di Hindley–Milner usato da ML, 
Java a volte non riesce a inferire tutti i parametri di tipo 
quando si annidano più lambda generiche nella stessa espressione. 
Per questo nella chiamata S() è utile specificare <String, Function<String, String>, String> 
(o assegnare K() a una variabile tipizzata).

 */
	
	
    // K : forall A, B. A -> B -> A
    public static <A, B> Function<A, Function<B, A>> K() {
        return x -> y -> x;
        
/*
 La riga `return x -> y -> x;` dentro `K()` restituisce una **funzione currificata** (una lambda annidata): 
 prende un argomento `x` e restituisce un'altra funzione che prende un argomento `y` e restituisce sempre `x`.

In Java la freccia `->` è **associativa a destra**, quindi:

x -> y -> x

è equivalente a:
 
x -> (y -> x)
 

### Come si lega alla firma di `K()`

Nella versione:

public static <A, B> Function<A, Function<B, A>> K() {
    return x -> y -> x;
}

- `x -> ...` corrisponde al primo `Function<A, ...>`: riceve `x` di tipo `A`.
- `y -> x` corrisponde al `Function<B, A>` interno: riceve `y` di tipo `B` e restituisce `x` di tipo `A`.

### Cosa succede a runtime (passo passo)

Se chiami `K().apply("ciao").apply(42)`:

1. `K()` crea e restituisce la funzione esterna `x -> (y -> x)`.
2. `.apply("ciao")` lega `x = "ciao"` e restituisce una **nuova funzione** specializzata: `y -> "ciao"`.
3. `.apply(42)` lega `y = 42` e restituisce `"ciao"` (ignorando `42`).

### Differenza rispetto a una funzione a due argomenti

- Currificata (x -> y -> x): puoi fare applicazione parziale 
	(`Function<Integer, String> sempreCiao = K().apply("ciao");`), 
  esattamente come in ML (`fun K x y = x;`).
- Non currificata ((x, y) -> x, cioè `BiFunction<A, B, A>`): 
  richiede entrambi gli argomenti insieme e non si comporta in modo nativo come 
  `K` in `S K K a`.

### Dettaglio di scoping (closure)

y -> x è una closure: "cattura" il parametro `x` della lambda esterna. 
In Java `x` è *effectively final* (non viene riassegnato), quindi è perfettamente valido e sicuro.        
 */        
    }

    // S : forall A, B, C. (A -> B -> C) -> (A -> B) -> A -> C
    public static <A, B, C>
    Function<Function<A, Function<B, C>>,
             Function<Function<A, B>,
                      Function<A, C>>> S() {
        return p -> q -> r -> p.apply(r).apply(q.apply(r));
    }

    
    public static void variante() {
    	/*
    	 * se dichiari prima i combinatori con tipi concreti, la chiamata diventa identica alla logica di ML:
    	 */
    	var k1 = CombinatoriSK.<String, Function<String, String>>K();
    	var k2 = CombinatoriSK.<String, String>K();
    	var id = CombinatoriSK.<String, Function<String, String>, String>S()
    	            .apply(k1)
    	            .apply(k2);

    	CommUtils.outblue(id.apply("ciaociao")); // ciaociao    	
    }
    
    public static void main(String[] args) {
        String a = "ciao";

        // Equivalente di: S K K a
        String risultato =
            CombinatoriSK.<String, Function<String, String>, String>S()
                .apply(K())
                .apply(K())
                .apply(a);

        System.out.println(risultato); // ciao
        
        
        CombinatoriSK.variante();
    }
}

/*
fun K x y = x;
fun S p q r = p r (q r);
val a = ...;

Vorrei sapere il risultato di S K K a e i passaggi per ottenerlo in ML

---

Per valutare l'espressione `S K K a`, in ML l'applicazione di funzione è 
**associativa a sinistra**, quindi `S K K a` si legge come:

$$(((S\; K)\; K)\; a)$$

Inoltre, in ML le funzioni sono automaticamente **currificate** (accettano un argomento alla volta):

* `K` prende `x` e `y`, e restituisce il primo argomento `x` (scartando `y`).
* `S` prende `p`, `q` e `r`, e calcola `p r (q r)`.

### Passaggi di riduzione

1. **Applicazione della definizione di `S`**
Sostituiamo `p = K`, `q = K` e `r = a` in `S p q r = p r (q r)`:

S K K a
= K a (K a)


2. **Applicazione della definizione di `K`**
La funzione `K` più esterna ha come primo argomento `x = a` e come secondo argomento `y = (K a)`.
Per definizione (`K x y = x`), `K` restituisce il primo argomento e scarta il secondo:

K a (K a)
= a



(Nota: poiché ML usa una valutazione **eager** / *call-by-value*, nella pratica l'espressione 
`K a` viene prima ridotta a una funzione parzialmente applicata `fn y => a`, 
che poi viene passata come secondo argomento a `K a` e immediatamente scartata. 
Il risultato finale è comunque `a`.)

### Risultato finale

Il risultato di `S K K a` è **`a`**.

Questo è un classico della logica combinatoria (il sistema **SKI**): 
la combinazione `S K K` si comporta esattamente come il **combinatore identità** `I` 
(definito come `fun I x = x`), perché per qualsiasi valore `a` restituisce `a` stesso.
*/
