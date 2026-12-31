package es04system.domain;

import java.util.List;

/*
 * ============================================================================
 * TempConverter - la conversione di una temperatura da gradi Celsius a un'altra unita'
 * ----------------------------------------------------------------------------
 * Un POJO che racchiude un ALGORITMO: in Es02 la conversione era un blocco when(...) nel modello.
 *
 *   fahrenheit = C * 9/5 + 32        kelvin = C + 273.15        celsius = C
 *
 * Il risultato e' arrotondato a un decimale, come la risposta di Es02.
 *
 * E' una FUNZIONE PURA: il risultato dipende solo dagli argomenti, e l'oggetto non ha stato che si
 * modifica. Per questo lo stesso oggetto (o due copie) puo' essere usato da piu' attori insieme senza
 * alcun problema di concorrenza (scheda, sezione 7). Nel sistema e' usato in due modi:
 *   - direttamente, con una chiamata di metodo, da roomtemp (withobj conv);
 *   - attraverso il nanoservizio converter (CodedQActor), con una request convert(C,U).
 * ============================================================================
 */
public class TempConverter {

    /* le unita' ammesse: le stesse della regola unita/1 di CheckRules */
    public static final List<String> UNITS = List.of("celsius", "fahrenheit", "kelvin");

    public boolean isUnit(String unit) {
        return UNITS.contains(unit);
    }

    /* il valore in gradi Celsius 'c', espresso nell'unita' 'unit' e arrotondato a un decimale */
    public double fromCelsius(double c, String unit) {
        double v;
        switch (unit) {
            case "celsius":    v = c; break;
            case "fahrenheit": v = c * 9 / 5 + 32; break;
            case "kelvin":     v = c + 273.15; break;
            default: throw new IllegalArgumentException("unita' sconosciuta: " + unit);
        }
        return Math.round(v * 10) / 10.0;
    }
}
