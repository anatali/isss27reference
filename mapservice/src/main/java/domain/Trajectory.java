package domain;

import java.util.List;

/**
 * Glossario come codice (Sprint0, slide 32): la traiettoria restituita al client.
 * N+1 valori, da x0 a xN (D10); sono nella risposta (D2 (a), assunzione).
 * Che i valori siano CORRETTI (D8) non e' verificato qui: richiede l'analisi del dominio.
 */
public record Trajectory(LogisticParams p, List<Double> xs) {

    public Trajectory {
        if (p == null || xs == null)
            throw new IllegalArgumentException("p e xs obbligatori");
        if (xs.size() != p.n() + 1)
            throw new IllegalArgumentException("N+1: D10, attesi " + (p.n() + 1) + " valori, ricevuti " + xs.size());
        xs = List.copyOf(xs);   // il record resta immutabile
    }
}
