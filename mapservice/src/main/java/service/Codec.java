package service;

import java.util.Locale;
import java.util.stream.Collectors;

import domain.LogisticMap;
import domain.LogisticParams;
import domain.Trajectory;

/**
 * Sprint1 · Progetto. Il confine fra il SISTEMA (testo dei messaggi qak) e il
 * DOMINIO (tipi Java). Gli attori del modello qak chiamano solo questi metodi:
 * la logica resta fuori dal codice Kotlin del modello.
 */
public final class Codec {

    private Codec() { }

    /** Cause di fallimento (Q4). Il testo e' un atomo Prolog: va nel payload failed(CAUSE). */
    public static final String MALFORMED = "malformed";
    public static final String WRONG_R   = "wrongr";
    public static final String WRONG_X0  = "wrongx0";
    public static final String WRONG_N   = "wrongn";

    /** "" se la terna testuale e' una richiesta valida, altrimenti la causa del fallimento (Q4). */
    public static String check(String r, String x0, String n) {
        double dr, dx0;
        int in;
        try {
            dr  = Double.parseDouble(r.trim());
            dx0 = Double.parseDouble(x0.trim());
            in  = Integer.parseInt(n.trim());
        } catch (RuntimeException e) {               // NumberFormatException, NullPointerException
            return MALFORMED;
        }
        if (!LogisticParams.validR(dr))   return WRONG_R;
        if (!LogisticParams.validX0(dx0)) return WRONG_X0;
        if (!LogisticParams.validN(in))   return WRONG_N;
        return "";
    }

    /** Calcola la traiettoria (dominio) e la rende come lista Prolog (sistema). Parametri gia' controllati. */
    public static String compute(String r, String x0, String n) {
        LogisticParams p = new LogisticParams(Double.parseDouble(r.trim()),
                                              Double.parseDouble(x0.trim()),
                                              Integer.parseInt(n.trim()));
        return toPayload(LogisticMap.orbit(p));
    }

    /**
     * Q6: valori arrotondati a due cifre decimali, SOLO nella rappresentazione.
     * Il calcolo resta in doppia precisione: un valore arrotondato non rientra mai nella mappa.
     * Locale.ROOT: con la lingua italiana %.2f scriverebbe 0,64, e la virgola romperebbe la lista.
     */
    public static String toPayload(Trajectory t) {
        return t.xs().stream()
                .map(x -> String.format(Locale.ROOT, "%.2f", x))
                .collect(Collectors.joining(",", "[", "]"));
    }
}
