# =========================================================================
# Stage 1: Build the application
# =========================================================================
# Use official Maven or Gradle image depending on your project
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copy configuration files first to leverage Docker layer caching
COPY pom.xml .
COPY openapi.yaml .
COPY --from=contracts . /openapi-contracts/
# Download dependencies without building the source code
RUN mvn dependency:go-offline -B

# Copy source code and build the application package
COPY src ./src
RUN mvn clean package -DskipTests

# =========================================================================
# Stage 2: Create the runtime production image
# =========================================================================
# Use lightweight JRE image instead of full JDK for production
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create a non-root user for security purposes
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the built JAR from the builder stage
COPY --from=build /app/target/*.jar app.jar

# Expose default Spring Boot web port
EXPOSE 86

# Configure JVM parameters and runtime entrypoint
ENTRYPOINT ["java", "-jar", "app.jar"]
