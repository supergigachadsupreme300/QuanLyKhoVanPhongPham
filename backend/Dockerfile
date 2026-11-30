# Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
# parent pom
COPY pom.xml .
# module poms (parent references both modules)
COPY backend/pom.xml backend/
COPY frontend/pom.xml frontend/
RUN --mount=type=cache,target=/root/.m2 mvn -q -N install -DskipTests
# source
COPY backend/src backend/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -pl backend -am package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/backend/target/backend-1.0.0.jar app.jar
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=docker
ENTRYPOINT ["java","-jar","/app/app.jar"]