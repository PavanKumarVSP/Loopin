
# Start with the official Jenkins image containing Java 21.
FROM jenkins/jenkins:lts-jdk21

# Switch to root temporarily to install Docker CLI.
USER root

# Install only Docker CLI.
# We don't need another Docker Engine because Docker Desktop
# already provides the Docker Engine.
RUN apt-get update \
    && apt-get install -y --no-install-recommends docker-cli \
    && rm -rf /var/lib/apt/lists/*

# Switch back to the non-root Jenkins user.
USER jenkins
