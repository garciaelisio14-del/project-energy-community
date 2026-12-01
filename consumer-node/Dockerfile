FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY . .
RUN mvn -B -q -pl consumer-node -am -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/consumer-node/target/*.jar app.jar
EXPOSE 2006
ENTRYPOINT ["java", "-jar", "app.jar"]