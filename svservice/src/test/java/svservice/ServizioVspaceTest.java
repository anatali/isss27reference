package svservice;

import static org.junit.Assert.*;
import org.junit.Test;

/** Il servizio provato come lo usera' l'attore: testo della richiesta -> testo della risposta. */
public class ServizioVspaceTest {
    private final ServizioVspace<?> r2   = ServizioVspace.perR2();
    private final ServizioVspace<?> mat2 = ServizioVspace.perMat2();
    private final ServizioVspace<?> p3   = ServizioVspace.perPoli(3);

    @Test public void combina() {
        assertEquals("ok(vec([3,1]))", r2.esegui("combina([2,1],[vec([1,0]),vec([1,1])])"));
        assertEquals("ok(vec([q(1,2),q(-1,3)]))", r2.esegui("combina([q(1,2)],[vec([1,q(-2,3)])])"));
        assertEquals("ok(poli([0,0,1,0]))", p3.esegui("combina([1,-2,1],[poli([1]),poli([1,1]),poli([1,2,1])])"));
        assertEquals("ok(vec([q(1,4),0]))", r2.esegui("combina([0.25],[vec([1,0])])"));
    }

    @Test public void dipendentiEAppartiene() {
        assertEquals("ok(dipendenti([-2,1,0]))", r2.esegui("dipendenti([vec([1,2]),vec([2,4]),vec([0,1])])"));
        assertEquals("ok(indipendenti)", r2.esegui("dipendenti([vec([1,0]),vec([1,1])])"));
        assertEquals("ok(si([1,1,0]))", p3.esegui("appartiene(poli([1,2,1]),[poli([1,1]),poli([0,1,1]),poli([1,2,1])])"));
        assertEquals("ok(no)", p3.esegui("appartiene(poli([0,0,0,1]),[poli([1,1]),poli([0,1,1])])"));
    }

    @Test public void baseDimensioneCoordinate() {
        assertEquals("ok(base([poli([1,1,0,0]),poli([0,1,1,0])]))", p3.esegui("base([poli([1,1]),poli([0,1,1]),poli([1,2,1])])"));
        assertEquals("ok(2)", p3.esegui("dimensione([poli([1,1]),poli([0,1,1]),poli([1,2,1])])"));
        assertEquals("ok([2,1])", r2.esegui("coordinate(vec([3,1]),[vec([1,0]),vec([1,1])])"));
        assertEquals("ok([2,5,-3])", mat2.esegui("coordinate(mat([[2,5],[5,-3]]),[mat([[1,0],[0,0]]),mat([[0,1],[1,0]]),mat([[0,0],[0,1]])])"));
    }

    @Test public void cambioBase() {
        assertEquals("ok(matrice([[1,1,1,1],[0,1,2,3],[0,0,1,3],[0,0,0,1]]))",
            p3.esegui("cambiobase([poli([1]),poli([1,1]),poli([1,2,1]),poli([1,3,3,1])],[poli([1]),poli([0,1]),poli([0,0,1]),poli([0,0,0,1])])"));
    }

    @Test public void errori() {
        assertTrue(r2.esegui("coordinate(vec([1,1]),[vec([1,0]),vec([2,0])])").startsWith("errore('non forma una base"));
        assertTrue(r2.esegui("combina([1],[vec([1,2,3])])").startsWith("errore('vec: servono 2 componenti"));
        assertTrue(r2.esegui("ruota(vec([1,0]))").startsWith("errore('operazione sconosciuta ruota/1"));
        assertTrue(p3.esegui("dimensione([poli([1,2,3,4,5])])").startsWith("errore('Poli3: al massimo 4 coefficienti"));
        assertTrue(r2.esegui("combina([1,2],[vec([1,0])])").startsWith("errore('2 coefficienti per 1 vettori"));
        //la risposta d'errore e' a sua volta un termine Prolog leggibile
        assertNotNull(Codifica.leggi(r2.esegui("coordinate(vec([1,1]),[vec([1,0]),vec([2,0])])")));
    }

    @Test public void operazioniEUltima() {
        assertTrue(mat2.esegui("operazioni(x)").startsWith("ok(operazioni(dominio(mat2,mat,4),[combina(coeff,vettori)"));
        r2.esegui("dimensione([vec([1,0])])");
        assertEquals("ultima(dimensione,ok(1))", r2.ultima());
    }
}
