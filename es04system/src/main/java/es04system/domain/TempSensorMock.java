package es04system.domain;

/*
 * ============================================================================
 * TempSensorMock - il sensore di temperatura della stanza, SIMULATO (mock object)
 * ----------------------------------------------------------------------------
 * Un POJO (Plain Old Java Object): una classe Java qualsiasi, senza dipendenze da qak.
 * Racchiude la logica di dominio "leggere la temperatura", che in Es02 era scritta nel modello.
 *
 * La temperatura oscilla lentamente fra 18,5 e 21,5 gradi Celsius in funzione del tempo (la stessa
 * formula di Es02), cosi' che letture fatte in momenti diversi diano valori diversi.
 *
 * Un sensore reale (ad esempio un DHT22 su un Raspberry Pi, in prospettiva IoT) offrirebbe lo stesso
 * metodo readCelsius(): sostituire il mock con il sensore vero non tocca ne' il modello ne' gli attori,
 * basta cambiare la classe nella clausola withobj.
 *
 * Senza stato modificabile: puo' essere usato da piu' attori senza problemi di concorrenza.
 * ============================================================================
 */
public class TempSensorMock {

    /* la temperatura corrente, in gradi Celsius, non arrotondata */
    public double readCelsius() {
        return 20.0 + 1.5 * Math.sin(System.currentTimeMillis() / 5000.0);
    }
}
