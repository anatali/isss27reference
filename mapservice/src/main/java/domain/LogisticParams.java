package domain;

/**
 * Glossario come codice: i parametri di una richiesta.
 * Ogni vincolo dichiara la decisione da cui viene. I predicati validR, validX0,
 * validN sono conoscenza del dominio: il sistema li usa per indicare il tipo di
 * fallimento (Q4) senza ripetere i vincoli.
 *
 * Le condizioni sono scritte in forma positiva (a < v && v <= b): la forma
 * negata v <= a || v > b lascerebbe passare NaN.
 */
public record LogisticParams(double r, double x0, int n) {   // parametri forniti a ogni richiesta (D4)

    /** N <= N_MAX (D10). Valore deciso nello Sprint1 (Q5): dipende dal dominio. */
    public static final int N_MAX = 100;

    public static boolean validR(double r)   { return r > 0.0 && r <= 4.0; }     // D11
    public static boolean validX0(double x0) { return x0 >= 0.0 && x0 <= 1.0; }  // D11
    public static boolean validN(int n)      { return n >= 0 && n <= N_MAX; }    // D10, Q5

    public LogisticParams {
        if (!validN(n))   throw new IllegalArgumentException("n: D10, atteso 0 <= n <= " + N_MAX + ", ricevuto " + n);
        if (!validR(r))   throw new IllegalArgumentException("r: D11, atteso 0 < r <= 4, ricevuto " + r);
        if (!validX0(x0)) throw new IllegalArgumentException("x0: D11, atteso 0 <= x0 <= 1, ricevuto " + x0);
    }
}
