# syntax=docker/dockerfile:1
# Build from repository root:
#   docker build -f candidate-service/Dockerfile -t recruit-crm-candidate-service .

FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /workspace

COPY pom.xml .
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY candidate-service/pom.xml candidate-service/pom.xml

# Cache dependencies first
RUN mvn -B -pl candidate-service -am dependency:go-offline || true

COPY candidate-service/src candidate-service/src
RUN mvn -B -pl candidate-service -am clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /workspace/candidate-service/target/*.jar app.jar

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
