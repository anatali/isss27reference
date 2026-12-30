# ------------------------------------------------------------------
# demoprologqak: immagine del Context ctxfdemoprolog (porta 8220)
# Generato dalla qak factory SOLO SE NON ESISTE: si puo' modificare a mano.
#
# Prerequisito (sulla macchina di sviluppo):
#     gradlew distTar
# produce build/distributions/demoprologqak-1.0.tar con:
#     lib/*.jar             servizio, qak e dipendenze (anche pagine qakpages e figure)
#     demoprologqak.pl      descrizione del sistema (Context, attori)
#     sysRules.pl
#
# Costruzione:
#     docker build -t demoprologqak:1.0 .
# Esecuzione:
#     docker run -d -p 8220:8220 -p 8220:8220/udp demoprologqak:1.0
# Pagina del Context: http://localhost:8220/
# ------------------------------------------------------------------
FROM eclipse-temurin:17-jre

# ADD con un archivio tar locale lo estrae nella destinazione
ADD build/distributions/demoprologqak-1.0.tar /

# il Context legge demoprologqak.pl e sysRules.pl dalla cartella corrente
WORKDIR /demoprologqak-1.0

# opzioni della JVM, ad esempio -Dqak.ws.origins=...   (docker run -e JAVA_OPTS="...")
ENV JAVA_OPTS=""

# qak-env-begin  (clausola env del Context ctxfdemoprolog: blocco riscritto a ogni generazione)
# qak-env-end
# una sola porta per TCP, WebSocket e HTTP; CoAP usa la stessa porta in UDP
EXPOSE 8220/tcp
EXPOSE 8220/udp

CMD ["sh", "-c", "exec java $JAVA_OPTS -cp 'lib/*' it.unibo.ctxfdemoprolog.MainCtxfdemoprologKt"]
