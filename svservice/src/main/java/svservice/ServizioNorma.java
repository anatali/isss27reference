package svservice;

import alice.tuprolog.Struct;
import alice.tuprolog.Term;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import svdomain.Assiomi;
import svdomain.Dominio;
import svdomain.Q;
import svdomain.R2;

/**
 * Il servizio normato per UN dominio. Divide le operazioni in due gruppi, secondo CHI fa che cosa.
 *
 * Operazioni LOCALI: usano solo la nuova struttura, la norma (esegui):
 *   norma(V,TIPO)            ok(VALORE)                    VALORE razionale oppure radq(Q)
 *   assiominorma(TIPO)       ok(assiomi([...]))            positivita, omogeneita, triangolare su vettori casuali
 *   operazioni(X)            ok(operazioni(...))
 *
 * Operazioni che USANO vspace: hanno bisogno di somme e differenze di vettori, che sono competenza del
 * servizio vspace. Il servizio normato non le calcola: e' un cliente di vspace; prepara le richieste combina(...)
 * (inizia, Calcolo.coeff/vettori), riceve le risposte (Calcolo.ricevi) e combina i risultati con la
 * norma (Calcolo.risultato). Chi invia e riceve i messaggi e' l'attore qak.
 *   distanza(U,V,TIPO)          ok(VALORE)                            ||U - V||
 *   palla(C,R,V,TIPO)           ok(dentro(D)) | ok(bordo(D)) | ok(fuori(D))   D = ||V - C|| confrontata con R
 *   parallelogramma(U,V,TIPO)   ok(vale(L)) | ok(nonvale(L,R))        ||U+V||^2 + ||U-V||^2 = 2||U||^2 + 2||V||^2 ?
 *
 * In caso di errore: errore('motivo').
 *
 * Le operazioni dello sprint 1 (combina, base, ...) non sono di questa classe: l'attore qak normr2 le
 * INOLTRA a vspacer2 con la primitiva delegate, e risponde vspacer2 direttamente al cliente.
 * Il contratto (operazioni) le elenca: operazioni(Map) riceve la tabella delle deleghe dell'attore.
 */
public class ServizioNorma<V> {
    private final String nome;
    private final Dominio<V> d;
    private final Codifica<V> cod;
    private String ultima = "ultima(nessuna)";

    public ServizioNorma(String nome, Dominio<V> d, Codifica<V> cod) {
        this.nome = nome; this.d = d; this.cod = cod;
    }

    public static ServizioNorma<R2.Coppia> perR2() { return new ServizioNorma<>("r2", new R2(), new Codifiche.CodificaR2()); }

    public String nome()   { return nome; }
    public String ultima() { return ultima; }

    public String operazioni() { return operazioni(java.util.Map.of()); }

    /**
     * Il contratto del servizio normato.
     * @param inoltrate  id del messaggio -> attore che lo gestisce (ActorBasic.delegatedMessages() di normr2)
     *  operazioni(dominio(r2,vec,2), norme([...]), locali([...]), convspace([...]), inoltrate([combina(vspacer2), ...]))
     */
    public String operazioni(java.util.Map<String, String> inoltrate) {
        List<String> inol = new ArrayList<>();
        new java.util.TreeMap<>(inoltrate).forEach((id, attore) -> inol.add(id + "(" + attore + ")"));
        return "operazioni(dominio(" + nome + "," + cod.funtore() + "," + d.dimensione() + "),norme([uno,due,inf,quadro]),"
             + "locali([norma(v,tipo),assiominorma(tipo),operazioni(x)]),"
             + "convspace([distanza(u,v,tipo),palla(c,r,v,tipo),parallelogramma(u,v,tipo)]),"
             + "inoltrate([" + String.join(",", inol) + "]))";
    }

    private static String errore(Exception e) {
        String m = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        return "errore('" + m.replace("'", " ").replace("\\", " ") + "')";
    }

    private static Struct struttura(String contenuto) {
        Term t = Codifica.leggi(contenuto).getTerm();
        if (!(t instanceof Struct s)) throw new IllegalArgumentException("richiesta non riconosciuta: " + contenuto);
        return s;
    }

    private static String atomo(Term t) { return t.getTerm().toString(); }

    /* ================================ operazioni locali ================================ */

    public String esegui(String contenuto) { return esegui(contenuto, java.util.Map.of()); }

    /** come esegui(contenuto); per operazioni(X) il contratto riporta anche le richieste inoltrate */
    public String esegui(String contenuto, java.util.Map<String, String> inoltrate) {
        String op = "?", risposta;
        try {
            Struct s = struttura(contenuto);
            op = s.getName();
            switch (op + "/" + s.getArity()) {
                case "norma/2": {
                    V v = cod.vettore(s.getArg(0));
                    risposta = "ok(" + Norma.da(atomo(s.getArg(1))).valore(d.coordinate(v)) + ")";
                    break;
                }
                case "assiominorma/1":
                    risposta = "ok(" + assiomi(Norma.da(atomo(s.getArg(0))), 2027L, 200) + ")";
                    break;
                case "operazioni/1":
                    risposta = "ok(" + operazioni(inoltrate) + ")";
                    break;
                default:
                    throw new IllegalArgumentException("operazione locale sconosciuta " + op + "/" + s.getArity());
            }
        } catch (Exception e) {
            risposta = errore(e);
        }
        ultima = "ultima(" + op + "," + risposta + ")";
        return risposta;
    }

    /** gli assiomi di norma verificati su vettori e scalari casuali, confrontando i quadrati (esatti) */
    public String assiomi(Norma n, long seme, int prove) {
        Random r = new Random(seme);
        List<String> esiti = new ArrayList<>();
        String pos = null, omo = null, tri = null;
        if (!n.quadrato(d.coordinate(d.zero())).isZero()) pos = "norma di zero non nulla";
        for (int i = 0; i < prove && (pos == null || omo == null || tri == null); i++) {
            V u = d.casuale(r), v = d.casuale(r);
            Q c = Assiomi.scalareCasuale(r);
            Q su = n.quadrato(d.coordinate(u)), sv = n.quadrato(d.coordinate(v));
            if (pos == null && !u.equals(d.zero()) && su.segno() <= 0) pos = "v = " + u + " non nullo con norma nulla";
            //omogeneita: ||cv|| = |c| ||v||  <=>  ||cv||^2 = c^2 ||v||^2
            Q scv = n.quadrato(d.coordinate(d.scala(c, v)));
            if (omo == null && !scv.equals(c.per(c).per(sv)))
                omo = "c = " + c + ", v = " + v + ": ||cv||^2 = " + scv + " ma c^2 ||v||^2 = " + c.per(c).per(sv);
            //triangolare: ||u+v|| <= ||u|| + ||v||  <=>  A - su - sv <= 2 radq(su sv), con A = ||u+v||^2
            Q a = n.quadrato(d.coordinate(d.somma(u, v)));
            Q diff = a.meno(su).meno(sv);
            boolean ok = diff.segno() <= 0 || diff.per(diff).compareTo(Q.of(4).per(su).per(sv)) <= 0;
            if (tri == null && !ok)
                tri = "u = " + u + ", v = " + v + ": ||u+v||^2 = " + a + " > (||u|| + ||v||)^2";
        }
        esiti.add(pos == null ? "vale(positivita)" : "violato(positivita,'" + pos + "')");
        esiti.add(omo == null ? "vale(omogeneita)" : "violato(omogeneita,'" + omo + "')");
        esiti.add(tri == null ? "vale(triangolare)" : "violato(triangolare,'" + tri + "')");
        return "assiomi(" + n.nome + ",[" + String.join(",", esiti) + "])";
    }

    /* ======================== operazioni che usano vspace ======================== */

    /** comincia un'operazione che usa vspace: il calcolo dice quali richieste combina(...) inviare a vspace */
    public Calcolo inizia(String contenuto) { return new Calcolo(contenuto); }

    public class Calcolo {
        private String op = "?";
        private Norma n;
        private V u, v;                      //gli argomenti vettoriali (per palla: v e il centro c)
        private Q raggio;
        private final List<String[]> passi = new ArrayList<>();      //{coefficienti, vettori} di ogni combina
        private final List<V> ricevuti = new ArrayList<>();
        private String errore = null;

        Calcolo(String contenuto) {
            try {
                Struct s = struttura(contenuto);
                op = s.getName();
                String coppia;
                switch (op + "/" + s.getArity()) {
                    case "distanza/3":            //U - V
                        u = cod.vettore(s.getArg(0)); v = cod.vettore(s.getArg(1)); n = Norma.da(atomo(s.getArg(2)));
                        passi.add(new String[]{"[1,-1]", lista(u, v)});
                        break;
                    case "palla/4":               //V - C
                        u = cod.vettore(s.getArg(2)); v = cod.vettore(s.getArg(0));
                        raggio = Codifica.razionale(s.getArg(1)); n = Norma.da(atomo(s.getArg(3)));
                        if (raggio.segno() < 0) throw new IllegalArgumentException("raggio negativo " + raggio);
                        passi.add(new String[]{"[1,-1]", lista(v, u)});
                        break;
                    case "parallelogramma/3":     //U + V, poi U - V
                        u = cod.vettore(s.getArg(0)); v = cod.vettore(s.getArg(1)); n = Norma.da(atomo(s.getArg(2)));
                        coppia = lista(u, v);
                        passi.add(new String[]{"[1,1]", coppia});
                        passi.add(new String[]{"[1,-1]", coppia});
                        break;
                    default:
                        throw new IllegalArgumentException("operazione sconosciuta (con vspace) " + op + "/" + s.getArity());
                }
            } catch (Exception e) {
                errore = ServizioNorma.errore(e);
            }
        }

        private String lista(V a, V b) { return "[" + cod.termine(a) + "," + cod.termine(b) + "]"; }

        public String op()        { return op; }
        /** c'e' ancora una richiesta da inviare a vspace? */
        public boolean inCorso()  { return errore == null && ricevuti.size() < passi.size(); }
        /** gli argomenti della prossima richiesta  combina(COEFF,VETTORI) */
        public String coeff()     { return passi.get(ricevuti.size())[0]; }
        public String vettori()   { return passi.get(ricevuti.size())[1]; }

        /** la risposta di vspace:  risposta(ok(V))  oppure  risposta(errore(M)) */
        public void ricevi(String risposta) {
            try {
                Struct r = struttura(risposta);
                Struct esito = (Struct) (r.getName().equals("risposta") ? r.getArg(0).getTerm() : r);
                if (esito.getName().equals("ok")) ricevuti.add(cod.vettore(esito.getArg(0)));
                else errore = "errore('vspace: " + atomo(esito.getArg(0)).replace("'", " ") + "')";
            } catch (Exception e) {
                errore = ServizioNorma.errore(e);
            }
        }

        /** vspace non ha risposto in tempo */
        public void assente() { errore = "errore('il servizio vspace non risponde')"; }

        /** il Context di vspace ha rifiutato la richiesta (reply requestfailed(REQID,CAUSA)) */
        public void rifiutata(String reqId, String causa) {
            errore = "errore('vspace ha rifiutato " + reqId + ": " + causa.replace("'", "") + "')";
        }

        public String risultato() {
            String r;
            if (errore != null) r = errore;
            else switch (op) {
                case "distanza":
                    r = "ok(" + n.valore(d.coordinate(ricevuti.get(0))) + ")";
                    break;
                case "palla": {
                    List<Q> dc = d.coordinate(ricevuti.get(0));
                    int cmp = n.quadrato(dc).compareTo(raggio.per(raggio));
                    r = "ok(" + (cmp < 0 ? "dentro" : cmp == 0 ? "bordo" : "fuori") + "(" + n.valore(dc) + "))";
                    break;
                }
                case "parallelogramma": {
                    Q l = n.quadrato(d.coordinate(ricevuti.get(0))).piu(n.quadrato(d.coordinate(ricevuti.get(1))));
                    Q rr = Q.of(2).per(n.quadrato(d.coordinate(u))).piu(Q.of(2).per(n.quadrato(d.coordinate(v))));
                    r = "ok(" + (l.equals(rr) ? "vale(" + Codifica.termine(l) + ")"
                                              : "nonvale(" + Codifica.termine(l) + "," + Codifica.termine(rr) + ")") + ")";
                    break;
                }
                default:
                    r = "errore('operazione " + op + "')";
            }
            ultima = "ultima(" + op + "," + r + ")";
            return r;
        }
    }
}
