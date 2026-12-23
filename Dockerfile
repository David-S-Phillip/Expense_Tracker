#This is a multi stage dockerfile, we need it because the cloud server needs a way to access the .jar file, since we dont upload out /target file to github
# Stage 1: Build the fat JAR with Maven + JDK 21
# As build, just gives us a way to refer to it in stage 2, meaning the container name  so we state from build stage copy the following files inside this specific directory
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run the JAR in a lightweight JRE 21 image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# we copy the already build .jar from stage one, the location is in /app/target/.jar name and we rename it to app.jar
RUN mkdir -p /app/data
COPY --from=build /app/target/expense-tracker.jar app.jar
EXPOSE 5050
ENTRYPOINT ["java", "-jar", "app.jar"]