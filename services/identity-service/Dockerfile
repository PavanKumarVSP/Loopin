
# Use Java 21 JRE (Java Runtime Environment).
# JRE is sufficient to run the application; a full JDK is not required.
FROM eclipse-temurin:21-jre

# Set /app as the working directory inside the container.
# All subsequent relative paths will be resolved from this directory.
WORKDIR /app

# Copy the executable Spring Boot JAR from the host build output
# into the container and rename it to app.jar.
COPY services/identity-service/target/identity-service-1.0.0-SNAPSHOT.jar app.jar

# Document that the application listens on port 8081.
# This does not automatically publish the port to the host.
EXPOSE 8081

# Define the command that starts the Spring Boot application
# whenever a container is created from this image.
ENTRYPOINT ["java", "-jar", "app.jar"]
