FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
COPY common-dto/pom.xml common-dto/pom.xml
COPY investor-service/pom.xml investor-service/pom.xml
COPY asset-service/pom.xml asset-service/pom.xml
COPY operation-service/pom.xml operation-service/pom.xml
RUN mvn -pl operation-service -am dependency:go-offline

COPY common-dto/src common-dto/src
COPY operation-service/src operation-service/src
RUN mvn -pl operation-service -am package -DskipTests

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /workspace/operation-service/target/operation-service-*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
