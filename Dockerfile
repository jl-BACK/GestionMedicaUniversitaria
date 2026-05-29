FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copia solo el pom primero para cachear dependencias
COPY pom.xml .
RUN mvn dependency:go-offline -q

# copia el código y compila
COPY src ./src
RUN mvn package -DskipTests -q

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]