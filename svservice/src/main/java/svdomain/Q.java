package svdomain;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Numero razionale esatto num/den.
 *
 * Invarianti: den > 0 e frazione ridotta ai minimi termini (MCD(num, den) = 1).
 * Grazie agli invarianti due razionali uguali hanno la stessa rappresentazione,
 * quindi equals e hashCode possono confrontare direttamente num e den.
 * Gli oggetti sono immutabili: ogni operazione restituisce un nuovo razionale.
 *
 * Perche' i razionali e non i double: negli spazi vettoriali di svservice le domande
 * "questi vettori sono dipendenti?" o "questo vettore e' nullo?" devono avere una
 * risposta esatta. 
 * Con i double 0.1 + 0.2 != 0.3 e un vettore "quasi nullo" non e'
 * distinguibile da uno nullo. I razionali formano un campo (somma, prodotto, opposto,
 * inverso dei non nulli), che e' tutto cio' che serve agli scalari di uno spazio vettoriale.
 */
public final class Q implements Comparable<Q> {
    public static final Q ZERO    = new Q(BigInteger.ZERO, BigInteger.ONE);
    public static final Q UNO     = new Q(BigInteger.ONE, BigInteger.ONE);
    public static final Q MENOUNO = new Q(BigInteger.ONE.negate(), BigInteger.ONE);

    private final BigInteger num;
    private final BigInteger den;

    //solo per valori gia' normalizzati
    private Q(BigInteger num, BigInteger den) {
        this.num = num;
        this.den = den;
    }

    public static Q of(BigInteger num, BigInteger den) {
        if (den.signum() == 0) throw new ArithmeticException("denominatore nullo: " + num + "/0");
        if (den.signum() < 0) { num = num.negate(); den = den.negate(); }
        BigInteger g = num.gcd(den);                      //gcd(0, d) = d
        if (!g.equals(BigInteger.ONE)) { num = num.divide(g); den = den.divide(g); }
        return new Q(num, den);
    }
    public static Q of(long num, long den) { return of(BigInteger.valueOf(num), BigInteger.valueOf(den)); }
    public static Q of(long n)             { return of(BigInteger.valueOf(n), BigInteger.ONE); }

    /** "3", "-2/5", " 1 / 3 ", "0.25", "-6.28", "1e-3": un decimale finito e' un razionale esatto */
    public static Q parse(String s) {
        String t = s.trim();
        int k = t.indexOf('/');
        if (k >= 0) {
            return of(new BigInteger(t.substring(0, k).trim()), new BigInteger(t.substring(k + 1).trim()));
        }
        BigDecimal d = new BigDecimal(t);
        if (d.scale() <= 0) return of(d.toBigIntegerExact(), BigInteger.ONE);
        return of(d.unscaledValue(), BigInteger.TEN.pow(d.scale()));
    }

    public BigInteger num() { return num; }
    public BigInteger den() { return den; }

    public Q piu(Q o)    { return of(num.multiply(o.den).add(o.num.multiply(den)), den.multiply(o.den)); }
    public Q meno(Q o)   { return of(num.multiply(o.den).subtract(o.num.multiply(den)), den.multiply(o.den)); }
    public Q per(Q o)    { return of(num.multiply(o.num), den.multiply(o.den)); }
    public Q diviso(Q o) {
        if (o.isZero()) throw new ArithmeticException("divisione per zero: " + this + " / 0");
        return of(num.multiply(o.den), den.multiply(o.num));
    }
    public Q opposto()   { return new Q(num.negate(), den); }
    public Q inverso()   { return UNO.diviso(this); }

    public int     segno()   { return num.signum(); }
    public boolean isZero()  { return num.signum() == 0; }
    public double  toDouble(){ return new BigDecimal(num).divide(new BigDecimal(den), java.math.MathContext.DECIMAL64).doubleValue(); }

    @Override public int compareTo(Q o) { return num.multiply(o.den).compareTo(o.num.multiply(den)); }
    @Override public boolean equals(Object o) {
        return o instanceof Q q && num.equals(q.num) && den.equals(q.den);
    }
    @Override public int hashCode() { return 31 * num.hashCode() + den.hashCode(); }

    /** 0, 3, -2/5 */
    @Override public String toString() {
        return den.equals(BigInteger.ONE) ? num.toString() : num + "/" + den;
    }
}
