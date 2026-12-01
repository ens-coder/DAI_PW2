# image de base : une JRE Java 25
FROM eclipse-temurin:25-jre

# relie l'image au dépôt GitHub (visible sur la page du package GHCR)
LABEL org.opencontainers.image.source="https://github.com/ens-coder/DAI_PW2"
LABEL org.opencontainers.image.description="Enchères en direct : serveur et client du protocole AMP"

WORKDIR /app

# jar exécutable produit par ./mvnw clean package
COPY target/DAI_PW2-1.0-SNAPSHOT.jar app.jar

# fichiers lus au démarrage avec un chemin relatif : ils doivent être à côté du jar, dans /app
COPY config/ config/
COPY graphics/ graphics/

# port par défaut du serveur : documentation seulement, il est publié avec docker run -p
EXPOSE 6436

# les arguments de docker run
ENTRYPOINT ["java", "-jar", "app.jar"]
