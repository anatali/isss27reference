package conwaylifeservice;

import java.util.ArrayList;
import java.util.List;

/*
 * LifeInvariants
 * -----------------------------------------------------------------
 * Controllo delle invarianti del livello 4 (deck "Analisi del problema",
 * percorso A) sulla STORIA ricevuta da un osservatore: la sequenza dei
 * lifestate nell'ordine di arrivo. Le invarianti non dipendono dalle
 * regole di Life: parlano solo del contratto.
 *
 *  D13 nessun buco: GEN cresce al piu' di 1 fra due stati consecutivi
 *  I1  GEN non decresce, salvo dopo clear (GEN = 0 e griglia vuota)
 *  I2  le celle cambiano solo: con GEN+1 (una generazione), a gioco fermo
 *      con lo stesso GEN (modifica dell'owner), o con clear
 *  I3  l'owner cambia solo da none a C o da C a none
 *  I4  nessuna generazione a gioco fermo: da uno stato stopped non si
 *      passa direttamente a GEN+1
 *  I5  (fra osservatori) due osservatori ricevono la stessa storia
 *
 * Le invarianti sono proprieta' di SICUREZZA (safety): "non succede mai
 * niente di sbagliato". Un sistema fermo le rispetta tutte. Serve anche
 * una proprieta' di VITALITA' (liveness): "prima o poi succede qualcosa
 * di buono":
 *  L1  finche' il gioco e' in corso, fra due generazioni (o fra l'avvio e
 *      la prima generazione) passano al piu' T + tolleranza millisecondi,
 *      qualunque sia il traffico di messaggi.
 *
 * Ogni metodo restituisce l'elenco delle violazioni (vuoto se tutto va bene).
 * -----------------------------------------------------------------
 */
public final class LifeInvariants {

    private LifeInvariants() { }

    public static List<String> check(String who, List<LifeState> h) {
        List<String> v = new ArrayList<>();
        for (int i = 1; i < h.size(); i++) {
            LifeState p = h.get(i - 1), s = h.get(i);
            String at = who + " #" + i + ": " + p + " -> " + s;
            boolean cleared = s.gen() == 0 && s.vive().isEmpty();
            if (s.gen() > p.gen() + 1)
                v.add("D13 (buco di generazioni) " + at);
            if (s.gen() < p.gen() && !cleared)
                v.add("I1 (GEN decresce) " + at);
            if (!s.vive().equals(p.vive())) {
                boolean generation = s.gen() == p.gen() + 1;
                boolean edit = !p.running() && !s.running() && s.gen() == p.gen();
                if (!generation && !edit && !cleared)
                    v.add("I2 (celle cambiate senza causa ammessa) " + at);
            }
            if (!p.owner().equals(s.owner()) && !"none".equals(p.owner()) && !"none".equals(s.owner()))
                v.add("I3 (owner passato da C a C' senza none) " + at);
            if (!p.running() && s.gen() == p.gen() + 1)
                v.add("I4 (generazione a gioco fermo) " + at);
        }
        return v;
    }

    /* I5: le storie di due osservatori collegati per tutto lo scenario coincidono */
    public static List<String> sameHistory(String w1, List<LifeState> h1, String w2, List<LifeState> h2) {
        List<String> v = new ArrayList<>();
        int n = Math.min(h1.size(), h2.size());
        for (int i = 0; i < n; i++) {
            if (!h1.get(i).equals(h2.get(i))) {
                v.add("I5 (storie diverse) alla posizione " + i + ": " + w1 + " " + h1.get(i)
                      + " / " + w2 + " " + h2.get(i));
                return v;
            }
        }
        if (h1.size() != h2.size())
            v.add("I5 (storie di lunghezza diversa) " + w1 + "=" + h1.size() + " " + w2 + "=" + h2.size());
        return v;
    }

    /* L1: vitalita' del gioco in corso, misurata sugli istanti di arrivo */
    public static List<String> liveness(String who, List<LifeState> h, List<Long> t, long toleranceMs) {
        List<String> v = new ArrayList<>();
        long lastProgress = -1;
        for (int i = 1; i < h.size(); i++) {
            LifeState p = h.get(i - 1), s = h.get(i);
            long now = t.get(i);
            if (!p.running()) {                                  // si entra (forse) in running
                if (s.running()) lastProgress = now;
                continue;
            }
            if (s.gen() == p.gen() + 1) {                        // una generazione: progresso
                if (lastProgress >= 0 && now - lastProgress > p.period() + toleranceMs)
                    v.add("L1 (generazione in ritardo: " + (now - lastProgress) + " ms con T = "
                          + p.period() + ") " + who + " #" + i);
                lastProgress = now;
            } else if (lastProgress >= 0 && now - lastProgress > p.period() + toleranceMs) {
                v.add("L1 (nessuna generazione per " + (now - lastProgress) + " ms con T = "
                      + p.period() + ", a gioco in corso) " + who + " #" + i + ": " + s);
                lastProgress = now;                              // una segnalazione per intervallo
            }
            if (!s.running()) lastProgress = -1;
        }
        return v;
    }

    public static int generations(List<LifeState> h) {
        int g = 0;
        for (int i = 1; i < h.size(); i++) if (h.get(i).gen() == h.get(i - 1).gen() + 1) g++;
        return g;
    }

    public static int ownerChanges(List<LifeState> h) {
        int c = 0;
        for (int i = 1; i < h.size(); i++) if (!h.get(i).owner().equals(h.get(i - 1).owner())) c++;
        return c;
    }
}
