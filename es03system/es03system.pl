%====================================================================================
% es03system description   
%====================================================================================
system(es03system).   %%[Claude, Nov 2026] CONTEXT INFO
mqttBroker("localhost", "1883", "es03events").
event( temperature, temperature(T,N) ). %N-esima lettura del termometro: T gradi Celsius
event( mean, mean(M,K) ). %media M delle prime K letture (flusso dell'accumulatore)
%%--- CONTEXT INFO: msgdoc/2 replyfor/2 internalmsg/1
msgdoc( temperature, 'N-esima lettura del termometro: T gradi Celsius' ).
msgdoc( mean, 'media M delle prime K letture (flusso dell`accumulatore)' ).
%====================================================================================
context(ctxes03, "localhost",  "TCP", "8040").
env( ctxes03, 'MQTTBROKER', 'localhost', 'host del broker MQTT; con docker compose: broker' ).   %%[Claude, Dec 2026] ENV
 qactor( thermometer, ctxes03, "it.unibo.thermometer.Thermometer").
 static(thermometer).
  qactor( accumulator, ctxes03, "it.unibo.accumulator.Accumulator").
 static(accumulator).
  qactor( display, ctxes03, "it.unibo.display.Display").
 static(display).
  qactor( slowobs, ctxes03, "it.unibo.slowobs.Slowobs").
 static(slowobs).
  qactor( laggard, ctxes03, "it.unibo.laggard.Laggard").
 static(laggard).
