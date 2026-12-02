# Imagen única para los cinco módulos. Elige el módulo con el argumento MODULE:
#   docker build --build-arg MODULE=eureka-server -t eureka-server .
FROM maven:3.9-eclipse-temurin-21 AS build
ARG MODULE
WORKDIR /app
COPY pom.xml .
COPY eureka-server/pom.xml eureka-server/
COPY api-gateway/pom.xml api-gateway/
COPY estudiante-service/pom.xml estudiante-service/
COPY curso-service/pom.xml curso-service/
COPY matricula-service/pom.xml matricula-service/
COPY eureka-server/src eureka-server/src
COPY api-gateway/src api-gateway/src
COPY estudiante-service/src estudiante-service/src
COPY curso-service/src curso-service/src
COPY matricula-service/src matricula-service/src
RUN mvn -B -q -pl ${MODULE} -am package -DskipTests \
    && cp ${MODULE}/target/${MODULE}-1.0.0.jar /app/app.jar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/app.jar app.jar
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java", "-jar", "app.jar"]
