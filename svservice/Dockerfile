# ------------------------------------------------------------------
# svservicenormato: immagine del Context ctxsvnormato (porta 8131)
# Generato dalla qak factory SOLO SE NON ESISTE: si puo' modificare a mano.
#
# Prerequisito (sulla macchina di sviluppo):
#     gradlew distTar
# produce build/distributions/svservicenormato-1.0.tar con:
#     lib/*.jar             servizio, qak e dipendenze (anche pagine qakpages e figure)
#     svservicenormato.pl      descrizione del sistema (Context, attori)
#     sysRules.pl
#
# Costruzione:
#     docker build -t svservicenormato:1.0 .
# Esecuzione:
#     docker run -d -p 8131:8131 -p 8131:8131/udp svservicenormato:1.0
# Pagina del Context: http://localhost:8131/
# ------------------------------------------------------------------
FROM eclipse-temurin:17-jre

# ADD con un archivio tar locale lo estrae nella destinazione
ADD build/distributions/svservicenormato-1.0.tar /

# il Context legge svservicenormato.pl e sysRules.pl dalla cartella corrente
WORKDIR /svservicenormato-1.0

# opzioni della JVM, ad esempio -Dqak.ws.origins=...   (docker run -e JAVA_OPTS="...")
ENV JAVA_OPTS=""

# qak-env-begin  (clausola env del Context ctxsvnormato: blocco riscritto a ogni generazione)
# qak-env-end
# una sola porta per TCP, WebSocket e HTTP; CoAP usa la stessa porta in UDP
EXPOSE 8131/tcp
EXPOSE 8131/udp

CMD ["sh", "-c", "exec java $JAVA_OPTS -cp 'lib/*' it.unibo.ctxsvnormato.MainCtxsvnormatoKt"]
