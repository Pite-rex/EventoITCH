# Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Run stage
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/eventoitch-0.0.1-SNAPSHOT.jar app.jar

# Crear directorios para datos
RUN mkdir -p /data/imagenes /data/constancias

# Configurar volúmenes y puerto
VOLUME /data
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
