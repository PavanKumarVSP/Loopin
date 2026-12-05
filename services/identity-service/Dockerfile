
# Use Java 21 JRE (Java Runtime Environment).
# JRE is sufficient to run the application; a full JDK is not required.
FROM eclipse-temurin:21-jre

# Install curl for Docker container health monitoring.
# Remove package lists afterwards to reduce image size.
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Set /app as the working directory inside the container.
# All subsequent relative paths will be resolved from this directory.
WORKDIR /app

# Copy the executable Spring Boot JAR from the host build output
# into the container and rename it to app.jar.
COPY services/identity-service/target/identity-service-1.0.0-SNAPSHOT.jar app.jar

# Document that the application listens on port 8081.
# This does not automatically publish the port to the host.
EXPOSE 8081

# Check the Spring Boot Actuator health endpoint.
# curl exits with a non-zero status if the service is unhealthy.
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD ["curl", "--fail", "--silent", "--show-error", "--max-time", "5", "http://127.0.0.1:8081/actuator/health"]


# Define the command that starts the Spring Boot application
# whenever a container is created from this image.
ENTRYPOINT ["java", "-jar", "app.jar"]
