# Sprint1 · Primo deployment di mapservice (bozza): il core business, senza visualizzazione.
# Prima: ./gradlew installDist   (produce build/install/mapservice)
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY build/install/mapservice/ /app/
# il runtime qak legge la descrizione del sistema dalla directory di lavoro
COPY mapservice.pl sysRules.pl /app/
# 8333: TCP e WS; CoAP usa UDP sulla stessa porta
EXPOSE 8333/tcp 8333/udp
CMD ["/app/bin/mapservice"]
