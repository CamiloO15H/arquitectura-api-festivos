# ---------- Etapa 1: compilar el proyecto multimodulo con Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS compilacion
WORKDIR /app
COPY . .
RUN mvn -q -DskipTests clean package

# ---------- Etapa 2: imagen liviana solo con el ejecutable ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
# El ejecutable sale de la capa de presentacion (punto de entrada)
COPY --from=compilacion /app/presentacion/target/presentacion-0.0.1-SNAPSHOT.jar apicalendario.jar
EXPOSE 8080
CMD ["java", "-jar", "apicalendario.jar"]
