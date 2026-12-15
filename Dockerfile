# Dockerfile único para todos los módulos. Uso: --build-arg SERVICE_MODULE=auth-service
FROM maven:3.9-eclipse-temurin-21 AS build
ARG SERVICE_MODULE
WORKDIR /workspace
COPY pom.xml .
COPY security-commons/pom.xml security-commons/
COPY discovery-server/pom.xml discovery-server/
COPY api-gateway/pom.xml api-gateway/
COPY auth-service/pom.xml auth-service/
COPY product-service/pom.xml product-service/
COPY order-service/pom.xml order-service/
RUN mvn -B -q -pl ${SERVICE_MODULE} -am dependency:go-offline
COPY . .
RUN mvn -B -q -pl ${SERVICE_MODULE} -am package -DskipTests \
    && cp ${SERVICE_MODULE}/target/${SERVICE_MODULE}-*.jar /workspace/application.jar

FROM eclipse-temurin:21-jre
RUN useradd --system --uid 1001 applicationuser
WORKDIR /application
COPY --from=build /workspace/application.jar application.jar
USER applicationuser
ENTRYPOINT ["java", "-jar", "application.jar"]
