# ------------------------------------------------------------------
# conwaylifedomain: immagine del Context ctxconwaylifedomain (porta 8945)
# Generato dalla qak factory SOLO SE NON ESISTE: si puo' modificare a mano.
#
# Prerequisito (sulla macchina di sviluppo):
#     gradlew distTar
# produce build/distributions/conwaylifedomain-1.0.tar con:
#     lib/*.jar             servizio, qak e dipendenze (anche pagine qakpages e figure)
#     conwaylifedomain.pl      descrizione del sistema (Context, attori)
#     sysRules.pl
#
# Costruzione:
#     docker build -t conwaylifedomain:1.0 .
# Esecuzione:
#     docker run -d -p 8945:8945 -p 8945:8945/udp conwaylifedomain:1.0
# Pagina del Context: http://localhost:8945/
# ------------------------------------------------------------------
FROM eclipse-temurin:17-jre

# ADD con un archivio tar locale lo estrae nella destinazione
ADD build/distributions/conwaylifedomain-1.0.tar /

# il Context legge conwaylifedomain.pl e sysRules.pl dalla cartella corrente
WORKDIR /conwaylifedomain-1.0

# opzioni della JVM, ad esempio -Dqak.ws.origins=...   (docker run -e JAVA_OPTS="...")
ENV JAVA_OPTS=""

# qak-env-begin  (clausola env del Context ctxconwaylife: blocco riscritto a ogni generazione)
# qak-env-end
# una sola porta per TCP, WebSocket e HTTP; CoAP usa la stessa porta in UDP
EXPOSE 8945/tcp
EXPOSE 8945/udp

CMD ["sh", "-c", "exec java $JAVA_OPTS -cp 'lib/*' it.unibo.ctxconwaylifedomain.MainCtxconwaylifedomainKt"]
