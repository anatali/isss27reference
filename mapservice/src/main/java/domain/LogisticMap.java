package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Sprint1 · Analisi del dominio (bozza). La mappa logistica come funzione pura:
 * nessuna rete, nessun messaggio, nessun attore (pensiero OO per il dominio).
 *
 *   x(n+1) = r * x(n) * (1 - x(n))
 *
 * La rappresentazione dei valori nei messaggi (testo, cifre) NON e' qui:
 * e' una questione del sistema (Q6), non del dominio.
 */
public final class LogisticMap {

    private LogisticMap() { }

    /** Un passo della mappa. L'ordine delle operazioni conta nel regime caotico (slide 10). */
    public static double step(double r, double x) {
        return r * x * (1.0 - x);
    }

    /** La traiettoria x0 ... xN: N+1 valori (D10), per parametri gia' validati (D11). */
    public static Trajectory orbit(LogisticParams p) {
        List<Double> xs = new ArrayList<>(p.n() + 1);
        double x = p.x0();
        xs.add(x);
        for (int i = 0; i < p.n(); i++) {
            x = step(p.r(), x);
            xs.add(x);
        }
        return new Trajectory(p, xs);
    }
}
