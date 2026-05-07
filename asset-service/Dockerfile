FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
COPY common-dto/pom.xml common-dto/pom.xml
COPY investor-service/pom.xml investor-service/pom.xml
COPY asset-service/pom.xml asset-service/pom.xml
COPY operation-service/pom.xml operation-service/pom.xml
RUN mvn -pl asset-service -am dependency:go-offline

COPY common-dto/src common-dto/src
COPY asset-service/src asset-service/src
RUN mvn -pl asset-service -am package -DskipTests

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /workspace/asset-service/target/asset-service-*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
