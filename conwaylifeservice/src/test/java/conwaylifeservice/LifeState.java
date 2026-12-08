package conwaylifeservice;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * LifeState
 * -----------------------------------------------------------------
 * Il termine pubblicato da conwaylifeappl con updateResource:
 *     lifestate(N,GEN,STATO,OWNER,T,VIVE)
 * gia' interpretato. VIVE e' l'insieme degli indici k = r*N + c.
 * Il test lavora su questi campi, non sul testo del messaggio.
 * -----------------------------------------------------------------
 */
public final class LifeState {

    private static final Pattern TERM = Pattern.compile(
        "lifestate\\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*,\\s*(\\w+)\\s*,\\s*(\\w+)\\s*,"
      + "\\s*(\\d+)\\s*,\\s*\\[([^\\]]*)\\]\\s*\\)");

    private final int n;
    private final int gen;
    private final String stato;
    private final String owner;
    private final long period;
    private final Set<Integer> vive;

    private LifeState(int n, int gen, String stato, String owner, long period, Set<Integer> vive) {
        this.n = n;
        this.gen = gen;
        this.stato = stato;
        this.owner = owner;
        this.period = period;
        this.vive = Collections.unmodifiableSet(vive);
    }

    /* Cerca il termine lifestate(...) in un testo qualunque
       (ad es. msg(id,dispatch,attore,client,changed(lifestate(...)),N)).
       Restituisce null se il testo non lo contiene. */
    public static LifeState parse(String text) {
        if (text == null) return null;
        Matcher m = TERM.matcher(text);
        if (!m.find()) return null;
        Set<Integer> vive = new TreeSet<>();
        String list = m.group(6).trim();
        if (!list.isEmpty()) {
            for (String k : list.split(",")) vive.add(Integer.parseInt(k.trim()));
        }
        return new LifeState(
            Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)),
            m.group(3), m.group(4), Long.parseLong(m.group(5)), vive);
    }

    public int n()           { return n; }
    public int gen()         { return gen; }
    public String stato()    { return stato; }
    public String owner()    { return owner; }
    public long period()     { return period; }
    public Set<Integer> vive() { return vive; }

    public boolean running()  { return "running".equals(stato); }
    public int index(int r, int c) { return r * n + c; }
    public boolean isAlive(int r, int c) { return vive.contains(index(r, c)); }

    /* due stati sono uguali se tutti i campi coincidono (serve a confrontare le storie) */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LifeState)) return false;
        LifeState s = (LifeState) o;
        return n == s.n && gen == s.gen && period == s.period && stato.equals(s.stato)
            && owner.equals(s.owner) && vive.equals(s.vive);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(n, gen, stato, owner, period, vive);
    }

    @Override
    public String toString() {
        return "lifestate(" + n + "," + gen + "," + stato + "," + owner + ","
             + period + "," + vive + ")";
    }
}
