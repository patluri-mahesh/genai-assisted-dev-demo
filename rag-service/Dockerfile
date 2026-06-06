FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/rag-service-1.0.0.jar app.jar
EXPOSE 8095
ENTRYPOINT ["java", "-Dspring.profiles.active=docker", "-jar", "app.jar"]