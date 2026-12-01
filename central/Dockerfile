# Fase 1: compilar (o contexto é a raiz do repositório, por causa do common-contracts)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY . .
RUN mvn -B -q -pl central -am -DskipTests package

# Fase 2: imagem final, só com o JRE
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/central/target/*.jar app.jar
EXPOSE 2005
ENTRYPOINT ["java", "-jar", "app.jar"]