# ---- Build-Stage ----
FROM eclipse-temurin:17-jdk AS build
WORKDIR /opt/app
COPY Server.java .
RUN javac Server.java

# ---- Runtime-Stage ----
FROM eclipse-temurin:17-jre
# Standard-Port und optionale JVM-Flags
ENV PORT=8080 \
    JAVA_OPTS=""

# App-Verzeichnis
WORKDIR /opt/app
# Class-Datei aus Build-Stage übernehmen
COPY --from=build /opt/app/Server.class /opt/app/

# OpenShift: Arbitrary-UID-freundliche Rechte
# - Gruppe auf 0 (root group) setzen
# - g=u: Gruppenrechte = Nutzerrechte
RUN chgrp -R 0 /opt/app && chmod -R g=u /opt/app

# Exponierter Port (informativ)
EXPOSE 8080

# Kein USER gesetzt -> OpenShift kann mit zufälliger, nicht-root UID starten
# Startkommando; JAVA_OPTS kann zur Laufzeit gesetzt werden
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS Server"]