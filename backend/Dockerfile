# Step 1: Build the Spring Boot application using Maven
FROM maven:3.9.9-eclipse-temurin-11 AS build

# Set the working directory
WORKDIR /app

# Copy the pom.xml and install dependencies (without copying the entire project first to leverage caching)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy the rest of the source code
COPY ./src ./src

# Build the project (this will create the JAR file)
RUN mvn clean package -DskipTests

# Step 2: Run the application using OpenJDK
FROM openjdk:21-jdk-slim

# Set the working directory in the container
WORKDIR /app

# Copy the JAR file from the build stage
COPY --from=build /app/target/*.jar ./app.jar

# Expose port 8080 (Spring Boot default)
EXPOSE 8080

# Run the Spring Boot app
CMD ["java", "-jar", "./app.jar"]
