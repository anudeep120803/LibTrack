# Stage 1: Build the Spring Boot application
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

# Copy Maven Wrapper and project configuration
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Prepare Maven Wrapper
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

# Download project dependencies
RUN ./mvnw dependency:go-offline -B

# Copy application source code
COPY src/ src/

# Build executable JAR
RUN ./mvnw clean package -DskipTests -B

# Stage 2: Run the Spring Boot application
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy the executable JAR from the build stage
COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar app.jar

# Run as a non-root user
RUN groupadd --system libtrack && \
    useradd --system --gid libtrack libtrack

USER libtrack

# Application port
EXPOSE 8080

# Start Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]