# ------------------------------------------------------------------
# es01system: immagine del Context ctxes01 (porta 8020)
# Generato dalla qak factory SOLO SE NON ESISTE: si puo' modificare a mano.
#
# Prerequisito (sulla macchina di sviluppo):
#     gradlew distTar
# produce build/distributions/es01system-1.0.tar con:
#     lib/*.jar             servizio, qak e dipendenze (anche pagine qakpages e figure)
#     es01system.pl      descrizione del sistema (Context, attori)
#     sysRules.pl
#
# Costruzione:
#     docker build -t es01system:1.0 .
# Esecuzione:
#     docker run -d -p 8020:8020 -p 8020:8020/udp es01system:1.0
# Pagina del Context: http://localhost:8020/
# ------------------------------------------------------------------
FROM eclipse-temurin:17-jre

# ADD con un archivio tar locale lo estrae nella destinazione
ADD build/distributions/es01system-1.0.tar /

# il Context legge es01system.pl e sysRules.pl dalla cartella corrente
WORKDIR /es01system-1.0

# opzioni della JVM, ad esempio -Dqak.ws.origins=...   (docker run -e JAVA_OPTS="...")
ENV JAVA_OPTS=""

# qak-env-begin  (clausola env del Context ctxes01: blocco riscritto a ogni generazione)
# qak-env-end

# una sola porta per TCP, WebSocket e HTTP; CoAP usa la stessa porta in UDP
EXPOSE 8020/tcp
EXPOSE 8020/udp

CMD ["sh", "-c", "exec java $JAVA_OPTS -cp 'lib/*' it.unibo.ctxes01.MainCtxes01Kt"]
