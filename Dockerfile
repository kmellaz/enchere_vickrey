
# Étape 1 : récupération des dépendances et compilation
FROM maven:3.9.11-eclipse-temurin-21 AS build

WORKDIR /build

COPY pom.xml .
RUN mvn -q dependency:go-offline

COPY src ./src

# Étape 2 : tests
FROM build AS tests
RUN mvn test

# Étape 3 : construction de l'application
FROM build AS package
RUN mvn clean package

# Étape 4 : image finale
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=package /build/target/classes ./classes
COPY --from=package /build/target/dependency ./lib

COPY entrees.csv ./entrees.csv

ENTRYPOINT ["java", "-cp", "/app/classes:/app/lib/*", "EnchereVickrey"]

CMD ["/app/entrees.csv"]
