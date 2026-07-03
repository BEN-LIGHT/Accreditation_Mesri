# ============================================
# Dockerfile pour DGRI Accreditations Backend
# ============================================

FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests -B -q

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN apk add --no-cache netcat-openbsd curl

RUN addgroup -g 1001 -S dgri && \
    adduser -u 1001 -S dgri -G dgri

RUN mkdir -p /app/accreditations/uploads && \
    chown -R dgri:dgri /app

COPY --from=build /app/target/*.jar app.jar

USER dgri

EXPOSE 8083

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
