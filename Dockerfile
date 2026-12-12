# Etapa 1: build com Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package -DskipTests

# Etapa 2: imagem final só com o JRE e o JAR
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/monitoramento-maquinas.jar app.jar
# O Render define a variável PORT (padrão 10000); a aplicação lê via server.port=${PORT:8080}
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
