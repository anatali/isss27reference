package svdomain;

import java.util.ArrayList;
import java.util.List;

import unibo.basicomm23.utils.CommUtils;

/**
 * Eliminazione di Gauss-Jordan su matrici di razionali: l'UNICO algoritmo su cui poggiano
 * tutte le operazioni di Vspace (dipendenza, span, base, dimensione, coordinate, cambio di base).
 *
 * Con i razionali il calcolo e' esatto: un elemento e' nullo oppure no, senza tolleranze.
 */
public final class Gauss {
    private Gauss() { }

    /**
     * La forma ridotta a scala per righe (RREF) di una matrice e le colonne dei pivot.
     * In ogni colonna pivot c'e' un 1 nella riga del pivot e 0 altrove.
     */
    public record Ridotta(Q[][] r, List<Integer> pivot) {
        public int rango() { return pivot.size(); }
    }

    /** riduce una COPIA di a (righe x colonne); a non viene modificata */
    public static Ridotta riduci(Q[][] a) {
    	showMatrix("m iniziale",a);
        int m = a.length, n = m == 0 ? 0 : a[0].length;
        Q[][] r = new Q[m][];
        for (int i = 0; i < m; i++) r[i] = a[i].clone();
        List<Integer> pivot = new ArrayList<>();
        int riga = 0;
        for (int col = 0; col < n && riga < m; col++) {
            int p = riga;
            while (p < m && r[p][col].isZero()) p++;
            if (p == m) continue;                                   //nessun pivot in questa colonna
            Q[] t = r[p]; r[p] = r[riga]; r[riga] = t;             //scambio di righe
            Q piv = r[riga][col];
            for (int j = col; j < n; j++) r[riga][j] = r[riga][j].diviso(piv);      //pivot = 1
            for (int i = 0; i < m; i++) {                           //zeri sopra e sotto il pivot
                if (i == riga || r[i][col].isZero()) continue;
                Q f = r[i][col];
                for (int j = col; j < n; j++) r[i][j] = r[i][j].meno(f.per(r[riga][j]));
            }
            pivot.add(col);
            riga++;
        }
        Ridotta res = new Ridotta(r, pivot);
        showMatrix("m ridotta",res.r());
        return res;
    }//riduci
    
    public static void showMatrix(String logo, Q[][] a) {
    	CommUtils.outgreen("---- " + logo + " ----");
		for (int i = 0; i < a.length; i++) {
			StringBuilder sb = new StringBuilder();
			for (int j = 0; j < a[i].length; j++) {
				sb.append(a[i][j]).append("\t");
			}
			CommUtils.outgreen(sb.toString());
		}
		
	}	

}

