# Stage 1: Build
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/ src/

RUN sed -i 's/\r$//' mvnw \
    && chmod +x mvnw \
    && ./mvnw -B -ntp -DskipTests package

# Stage 2: Runtime
FROM eclipse-temurin:21-jre

WORKDIR /app

RUN groupadd --system resolvehub \
    && useradd --system --gid resolvehub resolvehub

COPY --from=build /app/target/*.jar app.jar

USER resolvehub

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]