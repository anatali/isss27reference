# ------------------------------------------------------------------
# es03system: immagine del Context ctxes03 (porta 8040)
# Generato dalla qak factory SOLO SE NON ESISTE: si puo' modificare a mano.
#
# Prerequisito (sulla macchina di sviluppo):
#     gradlew distTar
# produce build/distributions/es03system-1.0.tar con:
#     lib/*.jar             servizio, qak e dipendenze (anche pagine qakpages e figure)
#     es03system.pl      descrizione del sistema (Context, attori)
#     sysRules.pl
#
# Il modello dichiara un broker MQTT (mqttBroker): da solo il Context non lo trova, perche'
# dentro il contenitore localhost e' il contenitore stesso. Si avvia tutto con docker compose
# (docker-compose.yml: servizi broker ed es03system), che imposta MQTTBROKER=broker.
#
# Costruzione ed esecuzione:
#     docker compose up -d --build
# Pagina del Context: http://localhost:8040/
# ------------------------------------------------------------------
FROM eclipse-temurin:17-jre

# ADD con un archivio tar locale lo estrae nella destinazione
ADD build/distributions/es03system-1.0.tar /

# il Context legge es03system.pl e sysRules.pl dalla cartella corrente
WORKDIR /es03system-1.0

# opzioni della JVM, ad esempio -Dqak.ws.origins=...   (docker run -e JAVA_OPTS="...")
ENV JAVA_OPTS=""

# qak-env-begin  (clausola env del Context ctxes03: blocco riscritto a ogni generazione)
# MQTTBROKER: host del broker MQTT; con docker compose: broker
ENV MQTTBROKER="localhost"
# qak-env-end

# una sola porta per TCP, WebSocket e HTTP; CoAP usa la stessa porta in UDP
EXPOSE 8040/tcp
EXPOSE 8040/udp

CMD ["sh", "-c", "exec java $JAVA_OPTS -cp 'lib/*' it.unibo.ctxes03.MainCtxes03Kt"]
