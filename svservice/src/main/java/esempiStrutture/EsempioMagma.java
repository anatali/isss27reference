package esempiStrutture;

 
import java.util.Objects;

import unibo.basicomm23.utils.CommUtils;

@FunctionalInterface
interface Magma<S> {
    S op(S a, S b);
}

public class EsempioMagma {
    public static void main(String[] args) {
        // S = Double (finito il dominio nel codice: attenzione a NaN/Infinity nei casi limite)
        // * = (a + b) / 2  -> chiusa su S, ma NON associativa
        Magma<Double> media = (a, b) -> (a + b) / 2.0;

        double x = 1.0, y = 2.0, z = 3.0;
        
        double mxy = media.op(x, y); // (1 + 2) / 2 = 1.5
        double myz = media.op(y, z); // (2 + 3) / 2 = 2.5
        CommUtils.outcyan("EsempioMagma | mzy=" + mxy + " myz=" + myz);

        double sinistra = media.op(media.op(x, y), z); // ((1 * 2) * 3) = 2.25
        double destra   = media.op(x, media.op(y, z)); // (1 * (2 * 3)) = 2.0

        System.out.println("(x * y) * z = " + sinistra);
        System.out.println("x * (y * z) = " + destra);
        System.out.println("Associativa? " + Objects.equals(sinistra, destra)); // false
    }
}