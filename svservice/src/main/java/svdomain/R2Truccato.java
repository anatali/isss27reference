package svdomain;

/**
 * Un dominio VOLUTAMENTE SBAGLIATO, per mostrare che gli assiomi si possono violare.
 *
 * Coppie del piano con la somma giusta e un prodotto per scalare "quasi giusto":
 *     c * (x, y) = (c^2 x, c^2 y)
 * Il tipo e' quello di un Dominio, molte proprieta' valgono (1v = v, (ck)v = c(kv),
 * c(u + v) = cu + cv), ma non e' uno spazio vettoriale: Assiomi.verifica trova i controesempi.
 */
public class R2Truccato extends R2 {
    @Override public String nome() { return "R2Truccato"; }
    @Override public Coppia scala(Q c, Coppia a) {
        Q c2 = c.per(c);
        return new Coppia(c2.per(a.x()), c2.per(a.y()));
    }
}
