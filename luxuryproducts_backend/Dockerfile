<<<<<<< HEAD
FROM maven AS build
LABEL authors="SamR"

WORKDIR /app
COPY src src/
COPY pom.xml .
RUN ["mvn", "clean", "package", "-DskipTests"]


FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/luxuryproductsholding_backend-0.0.1-SNAPSHOT.jar .
EXPOSE 8080
CMD ["java", "-jar", "luxuryproductsholding_backend-0.0.1-SNAPSHOT.jar"]
=======
FROM openjdk:21-jdk-slim
WORKDIR /app
COPY target/luxuryproductsholding_backend-0.0.1-SNAPSHOT.jar /app/backend.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "backend.jar"]
>>>>>>> origin/dev
