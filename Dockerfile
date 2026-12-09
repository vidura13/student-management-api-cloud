
# Stage 1: Build the Spring Boot application
FROM maven:3-eclipse-temurin-17 AS build

WORKDIR /workspace

# Copy Maven configuration first for dependency caching
COPY pom.xml .

RUN mvn -B -ntp dependency:go-offline

# Copy application source code
COPY src ./src

# Build the executable Spring Boot JAR
# Tests run separately in the DevSecOps pipeline
RUN mvn -B -ntp clean package -DskipTests


# Stage 2: Create the production runtime image
FROM eclipse-temurin:17-jre-noble

WORKDIR /app

# Create a dedicated non-root user
RUN groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app \
       --no-create-home app

# Copy the executable JAR from the build stage
COPY --from=build --chown=10001:10001 \
    /workspace/target/student-management-0.0.1-SNAPSHOT.jar \
    /app/app.jar

# Run as a non-root user
USER 10001:10001

# Application port
EXPOSE 8080

# Start the Spring Boot application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
