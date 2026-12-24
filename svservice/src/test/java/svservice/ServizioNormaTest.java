package svservice;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Il servizio normato provato senza qak. Per le operazioni che usano vspace il ruolo di vspacer2
 * lo fa un ServizioVspace: il test esegue lo stesso scambio di messaggi dell'attore.
 */
public class ServizioNormaTest {
    private final ServizioNorma<?> norma = ServizioNorma.perR2();
    private final ServizioVspace<?> vspace = ServizioVspace.perR2();

    /** come l'attore normr2: chiede a vspace finche' serve, poi calcola */
    private String convspace(String richiesta) {
        ServizioNorma<?>.Calcolo c = norma.inizia(richiesta);
        while (c.inCorso()) {
            String req = "combina(" + c.coeff() + "," + c.vettori() + ")";
            c.ricevi("risposta(" + vspace.esegui(req) + ")");
        }
        return c.risultato();
    }

    @Test public void norme() {
        assertEquals("ok(7)", norma.esegui("norma(vec([3,-4]),uno)"));
        assertEquals("ok(5)", norma.esegui("norma(vec([3,-4]),due)"));
        assertEquals("ok(4)", norma.esegui("norma(vec([3,-4]),inf)"));
        assertEquals("ok(radq(2))", norma.esegui("norma(vec([1,1]),due)"));
        assertEquals("ok(q(5,6))", norma.esegui("norma(vec([q(1,2),q(2,3)]),due)"));   //1/4 + 4/9 = 25/36
        assertEquals("ok(radq(q(5,4)))", norma.esegui("norma(vec([1,q(1,2)]),due)"));
        assertEquals("ok(25)", norma.esegui("norma(vec([3,-4]),quadro)"));
    }

    @Test public void assiomi() {
        for (String t : new String[]{"uno", "due", "inf"})
            assertEquals("ok(assiomi(" + t + ",[vale(positivita),vale(omogeneita),vale(triangolare)]))", norma.esegui("assiominorma(" + t + ")"));
        String q = norma.esegui("assiominorma(quadro)");
        assertTrue(q, q.startsWith("ok(assiomi(quadro,[vale(positivita),violato(omogeneita,"));
        assertTrue(q, q.contains("violato(triangolare,"));
        assertNotNull(Codifica.leggi(q));                         //resta un termine Prolog leggibile
    }

    @Test public void distanza() {
        assertEquals("ok(5)", convspace("distanza(vec([4,6]),vec([1,2]),due)"));
        assertEquals("ok(7)", convspace("distanza(vec([4,6]),vec([1,2]),uno)"));
        assertEquals("ok(4)", convspace("distanza(vec([4,6]),vec([1,2]),inf)"));
    }

    @Test public void palla() {
        //centro (0,0), raggio 1: il punto (1,1) e' fuori dal cerchio (due), sul bordo del quadrato (inf), fuori dal rombo (uno)
        assertEquals("ok(fuori(radq(2)))", convspace("palla(vec([0,0]),1,vec([1,1]),due)"));
        assertEquals("ok(bordo(1))",       convspace("palla(vec([0,0]),1,vec([1,1]),inf)"));
        assertEquals("ok(fuori(2))",       convspace("palla(vec([0,0]),1,vec([1,1]),uno)"));
        assertEquals("ok(dentro(q(1,2)))", convspace("palla(vec([1,1]),1,vec([q(3,2),1]),due)"));
    }

    @Test public void parallelogramma() {
        assertEquals("ok(vale(4))",      convspace("parallelogramma(vec([1,0]),vec([0,1]),due)"));
        assertEquals("ok(nonvale(8,4))", convspace("parallelogramma(vec([1,0]),vec([0,1]),uno)"));
        assertEquals("ok(nonvale(2,4))", convspace("parallelogramma(vec([1,0]),vec([0,1]),inf)"));
        assertEquals("ok(vale(q(193,18)))", convspace("parallelogramma(vec([q(1,2),2]),vec([q(-1,3),1]),due)"));   //325/36 + 61/36 = 17/2 + 20/9
    }

    @Test public void errori() {
        assertTrue(norma.esegui("norma(vec([1,1]),p3)").startsWith("errore('norma sconosciuta p3"));
        assertTrue(convspace("palla(vec([0,0]),-1,vec([1,1]),due)").startsWith("errore('raggio negativo"));
        ServizioNorma<?>.Calcolo c = norma.inizia("distanza(vec([1,0]),vec([0,1]),due)");
        c.ricevi("risposta(errore('qualcosa'))");
        assertEquals("errore('vspace: qualcosa')", c.risultato());
        ServizioNorma<?>.Calcolo c2 = norma.inizia("distanza(vec([1,0]),vec([0,1]),due)");
        c2.assente();
        assertEquals("errore('il servizio vspace non risponde')", c2.risultato());
    }

    @Test
    public void contrattoConInoltrate() {
        ServizioNorma<?> s = ServizioNorma.perR2();
        String r = s.esegui("operazioni(x)", java.util.Map.of("combina", "vspacer2", "base", "vspacer2"));
        assertTrue(r, r.contains("convspace([distanza(u,v,tipo),palla(c,r,v,tipo),parallelogramma(u,v,tipo)])"));
        assertTrue(r, r.endsWith("inoltrate([base(vspacer2),combina(vspacer2)])))"));
    }
}
