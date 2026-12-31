# ------------------------------------------------------------------
# es02system: immagine del Context ctxes02 (porta 8030)
# Generato dalla qak factory SOLO SE NON ESISTE: si puo' modificare a mano.
#
# Prerequisito (sulla macchina di sviluppo):
#     gradlew distTar
# produce build/distributions/es02system-1.0.tar con:
#     lib/*.jar             servizio, qak e dipendenze (anche pagine qakpages e figure)
#     es02system.pl      descrizione del sistema (Context, attori)
#     sysRules.pl
#
# Costruzione:
#     docker build -t es02system:1.0 .
# Esecuzione:
#     docker run -d -p 8030:8030 -p 8030:8030/udp es02system:1.0
# Pagina del Context: http://localhost:8030/
# ------------------------------------------------------------------
FROM eclipse-temurin:17-jre

# ADD con un archivio tar locale lo estrae nella destinazione
ADD build/distributions/es02system-1.0.tar /

# il Context legge es02system.pl e sysRules.pl dalla cartella corrente
WORKDIR /es02system-1.0

# opzioni della JVM, ad esempio -Dqak.ws.origins=...   (docker run -e JAVA_OPTS="...")
ENV JAVA_OPTS=""

# qak-env-begin  (clausola env del Context ctxes02: blocco riscritto a ogni generazione)
# qak-env-end

# una sola porta per TCP, WebSocket e HTTP; CoAP usa la stessa porta in UDP
EXPOSE 8030/tcp
EXPOSE 8030/udp

CMD ["sh", "-c", "exec java $JAVA_OPTS -cp 'lib/*' it.unibo.ctxes02.MainCtxes02Kt"]
