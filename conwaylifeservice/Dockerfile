# ------------------------------------------------------------------
# conwaylifeservice: immagine del microservizio conwaylifeappl
#
# Prerequisito (sulla macchina di sviluppo):
#     gradlew distTar
# produce build/distributions/conwaylifeservice-1.0.tar con:
#     bin/conwaylifeservice      script di avvio (generato da Gradle)
#     lib/*.jar                  servizio, qak, dominio e dipendenze
#     conwaylifeservice.pl       descrizione del sistema (Context, attori)
#     sysRules.pl
#
# Costruzione:
#     docker build -t conwaylifeservice:1.0 .
# Esecuzione:
#     docker run -d --name conwaylife
#         -p 8945:8945 -p 8945:8945/udp
#         -e LIFE_N=30
#         conwaylifeservice:1.0
# Pagina: http://localhost:8945/conwaylifegui.html
# ------------------------------------------------------------------
FROM eclipse-temurin:17-jre

# ADD con un archivio tar locale lo estrae nella destinazione
ADD build/distributions/conwaylifeservice-1.0.tar /

# il Context legge conwaylifeservice.pl e sysRules.pl dalla cartella corrente
WORKDIR /conwaylifeservice-1.0

# D1: dimensione della griglia scelta all'avvio (3..100)
ENV LIFE_N=20

# una sola porta per TCP, WebSocket e HTTP; CoAP usa la stessa porta in UDP
EXPOSE 8945/tcp
EXPOSE 8945/udp

CMD ["./bin/conwaylifeservice"]
