package svdomain;

import java.util.List;

/**
 * Sprint 0: i tre domini, le loro basi canoniche, una combinazione lineare e la verifica
 * degli assiomi; per ultimo un dominio truccato, che la verifica smaschera.
 *
 * Esecuzione:  gradlew run   (oppure Run As > Java Application in Eclipse)
 */
public class DemoSprint0 {

    public static void main(String[] args) {
        R2 r2 = new R2();
        presenta(r2, List.of(R2.v(1, 0), R2.v(1, 1)), List.of(Q.of(2), Q.of(1)));

        Mat2 m2 = new Mat2();
        presenta(m2, List.of(Mat2.m(1, 0, 0, 1), Mat2.m(0, 1, -1, 0)), List.of(Q.of(3), Q.of(-1, 2)));

        Poli p3 = Poli.di(3);
        presenta(p3, List.of(p3.p(1), p3.p(1, 1), p3.p(1, 2, 1)), List.of(Q.of(1), Q.of(-2), Q.of(1)));

        presenta(new R2Truccato(), List.of(R2.v(1, 0), R2.v(0, 1)), List.of(Q.of(2), Q.of(3)));
    }

    static <V> void presenta(Dominio<V> d, List<V> vettori, List<Q> coeff) {
        System.out.println("==== " + d.nome() + "   (dimensione " + d.dimensione() + ")");
        System.out.println("base canonica: " + d.baseCanonica());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vettori.size(); i++) {
            Q c = coeff.get(i);
            String v = vettori.get(i).toString();
            if (v.contains(" ") && !v.startsWith("(") && !v.startsWith("[")) v = "(" + v + ")";   //1 + x  ->  (1 + x)
            if (i > 0) sb.append(c.segno() < 0 ? " - " : " + ");
            else if (c.segno() < 0) sb.append("-");
            sb.append(c.segno() < 0 ? c.opposto() : c).append("*").append(v);
        }
        V c = d.combina(coeff, vettori);
        System.out.println("combinazione:  " + sb + "  =  " + c + "   coordinate " + d.coordinate(c));
        List<Assiomi.Esito> esiti = Assiomi.verifica(d, 2027L, 200);
        esiti.forEach(System.out::println);
        System.out.println(Assiomi.tuttiValidi(esiti) ? "-> nessun controesempio: si comporta da spazio vettoriale"
                                                      : "-> NON e' uno spazio vettoriale");
        System.out.println();
    }
}
