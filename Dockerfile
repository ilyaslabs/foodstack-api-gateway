FROM eclipse-temurin:25-jre

COPY target/api-gateway-1.0-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "/app.jar"]