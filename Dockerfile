FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy the fat JAR built by Maven
COPY target/expense-tracker.jar app.jar

EXPOSE 5050

ENTRYPOINT ["java", "-jar", "app.jar"]