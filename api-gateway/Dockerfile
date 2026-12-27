# syntax=docker/dockerfile:1
# Build from repository root:
#   docker build -f api-gateway/Dockerfile -t recruit-crm-api-gateway .

FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /workspace

COPY pom.xml .
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY candidate-service/pom.xml candidate-service/pom.xml

# Cache dependencies first
RUN mvn -B -pl api-gateway -am dependency:go-offline || true

COPY api-gateway/src api-gateway/src
RUN mvn -B -pl api-gateway -am clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /workspace/api-gateway/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
