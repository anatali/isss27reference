package svservice;

import alice.tuprolog.Struct;
import alice.tuprolog.Term;
import java.util.List;
import java.util.Optional;
import svdomain.Dominio;
import svdomain.Mat2;
import svdomain.Poli;
import svdomain.Q;
import svdomain.R2;
import svdomain.Vspace;
import unibo.basicomm23.utils.CommUtils;

/**
 * Il servizio vspace per UN dominio: riceve il contenuto di una richiesta qak (un termine
 * Prolog) e restituisce il contenuto della risposta.
 *
 * Il servizio non conosce qak: l'attore gli passa currentMsg.msgContent() e rimanda al
 * cliente quello che ottiene. Cosi' la logica si prova con JUnit, senza contesto.
 *
 *   richiesta                         risposta (dentro risposta(...) nel messaggio di reply)
 *   combina(COEFF, VETTORI)           ok(V)
 *   dipendenti(VETTORI)               ok(dipendenti(COEFF))  oppure  ok(indipendenti)
 *   appartiene(V, VETTORI)            ok(si(COEFF))          oppure  ok(no)
 *   base(VETTORI)                     ok(base(VETTORI))
 *   dimensione(VETTORI)               ok(N)
 *   coordinate(V, BASE)               ok(COEFF)
 *   cambiobase(DA, A)                 ok(matrice(RIGHE))     coord_A(v) = M coord_DA(v)
 *   operazioni(X)                     ok(operazioni(dominio(NOME,FUNTORE,DIM), [OPERAZIONI]))
 *   in caso di errore                 errore('motivo')
 */
public class ServizioVspace<V> {
    private final String nome;
    private final Vspace<V> vs;
    private final Codifica<V> cod;
    private String ultima = "ultima(nessuna)";

    public ServizioVspace(String nome, Dominio<V> d, Codifica<V> cod) {
        this.nome = nome;
        this.vs = new Vspace<>(d);
        this.cod = cod;
    }

    public static ServizioVspace<R2.Coppia>       perR2()          { 
    	return new ServizioVspace<>("r2", new R2(), new Codifiche.CodificaR2()); 
    }
    public static ServizioVspace<Mat2.Matrice2>   perMat2()        { 
    	return new ServizioVspace<>("mat2", new Mat2(), new Codifiche.CodificaMat2()); 
    }
    public static ServizioVspace<Poli.Polinomio>  perPoli(int n)   { 
    	Poli p = Poli.di(n); return new ServizioVspace<>("poli" + n, p, new Codifiche.CodificaPoli(p)); 
    }

    public String nome() { return nome; }

    /** l'ultima richiesta servita e la sua risposta, come termine (per updateResource) */
    public String ultima() { return ultima; }

    /** il contratto: le operazioni offerte e il dominio su cui lavorano */
    public String operazioni() {
        return "operazioni(dominio(" + nome + "," + cod.funtore() + "," + vs.dominio().dimensione() + "),"
             + "[combina(coeff,vettori),dipendenti(vettori),appartiene(v,vettori),base(vettori),"
             + "dimensione(vettori),coordinate(v,base),cambiobase(da,a),operazioni(x)])";
    }

    public String esegui(String contenuto) {
        String risposta;
        String op = "?";
        try {
            Term t = Codifica.leggi(contenuto).getTerm();
            if (!(t instanceof Struct s)) throw new IllegalArgumentException("richiesta non riconosciuta: " + contenuto);
            CommUtils.outmagenta("ServizioVspace | esegui " + contenuto + " su " + nome + " s=" + s);
            op = s.getName();
            risposta = "ok(" + calcola(s) + ")";
        } catch (Exception e) {
            String m = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            risposta = "errore('" + m.replace("'", " ").replace("\\", " ") + "')";
        }
        ultima = "ultima(" + op + "," + risposta + ")";
        return risposta;
    }

    private String calcola(Struct s) {
        String op = s.getName();
        int ar    = s.getArity();
        CommUtils.outmagenta("ServizioVspace | calcola " + op + "/" + ar + " su " + nome + " s= " + s);
        switch (op + "/" + ar) {
            case "combina/2": {
                List<Q> c = Codifica.razionali(s.getArg(0));
                return cod.termine(vs.combina(c, cod.vettori(s.getArg(1))));
            }
            case "dipendenti/1": {
                Optional<List<Q>> rel = vs.relazione(cod.vettori(s.getArg(0)));
                CommUtils.outcyan("ServizioVspace | dipendenti  relazione=" + rel);
                return rel.map(c -> "dipendenti(" + Codifica.termineRazionali(c) + ")").orElse("indipendenti");
            }
            case "appartiene/2": {
                Optional<List<Q>> c = vs.comeCombinazione(cod.vettore(s.getArg(0)), cod.vettori(s.getArg(1)));
                return c.map(x -> "si(" + Codifica.termineRazionali(x) + ")").orElse("no");
            }
            case "base/1":
                return "base(" + cod.termineVettori(vs.estraiBase(cod.vettori(s.getArg(0)))) + ")";
            case "dimensione/1":
                return String.valueOf(vs.dimensione(cod.vettori(s.getArg(0))));
            case "coordinate/2":
                return Codifica.termineRazionali(vs.coordinate(cod.vettore(s.getArg(0)), cod.vettori(s.getArg(1))));
            case "cambiobase/2": {
                List<List<Q>> m = vs.cambioBase(cod.vettori(s.getArg(0)), cod.vettori(s.getArg(1)));
                StringBuilder sb = new StringBuilder("matrice([");
                for (int i = 0; i < m.size(); i++) sb.append(i == 0 ? "" : ",").append(Codifica.termineRazionali(m.get(i)));
                return sb.append("])").toString();
            }
            case "operazioni/1":
                return operazioni();
            default:
                throw new IllegalArgumentException("operazione sconosciuta " + op + "/" + ar + " (si veda operazioni(x))");
        }
    }
}
