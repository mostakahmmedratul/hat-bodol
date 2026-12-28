FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY src src
RUN mvn -B -ntp -Pproduction -DskipTests package
FROM eclipse-temurin:21-jre
RUN groupadd -r hatbodol && useradd -r -g hatbodol hatbodol
WORKDIR /app
COPY --from=build /src/target/hat-bodol-1.0.0-SNAPSHOT.jar /app/hat-bodol.jar
USER hatbodol
EXPOSE 8080
ENTRYPOINT ["java","-Djava.awt.headless=true","-jar","/app/hat-bodol.jar"]
