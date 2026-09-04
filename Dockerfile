FROM maven:3.8.8-eclipse-temurin-8 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:8-jre
WORKDIR /app
COPY --from=build /build/target/mock-spdata-1.0.0.jar /app/mock-spdata.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/mock-spdata.jar"]
