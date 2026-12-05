def serviceConfigs = [
        'identity-service': [
                dockerfile: 'services/identity-service/Dockerfile',
                containerName: 'loopin-identity-service',
                jarFile: 'services/identity-service/target/identity-service-1.0.0-SNAPSHOT.jar',
                imageName: 'loopin/identity-service',
                hostPort: '8081',
                containerPort: '8081',
                dbName: 'loopin_identity'
        ]
]

pipeline {

    // Run the pipeline on any available Jenkins agent.
    agent any

    // Allow users to select which microservice to deploy.
    parameters {
        choice(
                name: 'SERVICE_TO_DEPLOY',
                choices: [
                        'identity-service',
                        'none'
                ],
                description: 'Select the microservice to deploy. Choose none for CI only.'
        )
    }

    // Use the Maven installation configured in Jenkins.
    tools {
        maven 'Maven-3.9.11'
    }

    // Configure pipeline execution options.
    options {
        timestamps()
        timeout(time: 20, unit: 'MINUTES')
    }

    stages {

        // Stage 1: Fetch source code from GitHub.
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        // Stage 2: Compile, test and package all required Maven modules.
        stage('Build and Test') {
            steps {
                sh 'mvn -B clean verify'
            }
        }

        // Stage 4 :Fetches the configuration (Dockerfile, ports, image/container names, DB) for the selected service
        // and sets them as global environment variables for downstream build/deploy stages.
        stage('Resolve Service Configuration') {
            when {
                expression {
                    params.SERVICE_TO_DEPLOY != 'none'
                }
            }

            steps {
                script {
                    def config = serviceConfigs[params.SERVICE_TO_DEPLOY]

                    if (config == null) {
                        error "Unknown service: ${params.SERVICE_TO_DEPLOY}"
                    }

                    env.SERVICE_DOCKERFILE = config.dockerfile
                    env.CONTAINER_NAME = config.containerName
                    env.IMAGE_NAME = config.imageName
                    env.HOST_PORT = config.hostPort
                    env.CONTAINER_PORT = config.containerPort
                    env.DB_NAME = config.dbName
                    env.SERVICE_JAR_FILE = config.jarFile
                }
            }
        }


        stage('Pre-Deployment Validation') {

            when {
                expression {
                    params.SERVICE_TO_DEPLOY != 'none'
                }
            }

            steps {
                script {

                    echo "Starting pre-deployment validation..."

                    // Validate required service configuration.
                    if (!env.SERVICE_DOCKERFILE?.trim()) {
                        error "Dockerfile path is missing."
                    }

                    if (!env.SERVICE_JAR_FILE?.trim()) {
                        error "JAR file path is missing."
                    }

                    if (!env.CONTAINER_NAME?.trim()) {
                        error "Container name is missing."
                    }

                    if (!env.IMAGE_NAME?.trim()) {
                        error "Docker image name is missing."
                    }

                    if (!env.HOST_PORT?.trim() || !env.CONTAINER_PORT?.trim()) {
                        error "Host port or container port is missing."
                    }

                    // Validate required files generated or checked out.
                    if (!fileExists(env.SERVICE_DOCKERFILE)) {
                        error "Dockerfile not found: ${env.SERVICE_DOCKERFILE}"
                    }

                    if (!fileExists(env.SERVICE_JAR_FILE)) {
                        error "JAR file not found: ${env.SERVICE_JAR_FILE}"
                    }

                    // Validate port values.
                    if (!(env.HOST_PORT ==~ /^[0-9]+$/) ||
                            !(env.CONTAINER_PORT ==~ /^[0-9]+$/)) {
                        error "Invalid port configuration."
                    }

                    def hostPort = env.HOST_PORT.toInteger()
                    def containerPort = env.CONTAINER_PORT.toInteger()

                    if (hostPort < 1 || hostPort > 65535 ||
                            containerPort < 1 || containerPort > 65535) {
                        error "Ports must be between 1 and 65535."
                    }

                    echo "Pre-deployment validation completed successfully."
                }
            }
        }

        // Stage 3: Archive the executable Identity Service JAR.
        stage('Archive JAR') {

            // Execute only when Service is selected instead of none.
            when {
                expression {
                    params.SERVICE_TO_DEPLOY != 'none'
                }
            }

            steps {
                archiveArtifacts(
                        artifacts: "${env.SERVICE_JAR_FILE}",
                        fingerprint: true,//lets Jenkins track the artifact across builds.
                        allowEmptyArchive: false //archives the selected service's JAR.
                )
            }
        }


        // Stage 5: Build the Docker image using the generated JAR.
        stage('Docker Image Build') {

            // Execute only when Service is selected instead of none.
            when {
                expression {
                    params.SERVICE_TO_DEPLOY != 'none'
                }
            }

            steps {
                sh '''
                    docker build \
                    -f "$SERVICE_DOCKERFILE" \
                    -t "$IMAGE_NAME:1.0.${BUILD_NUMBER}" \
                    -t "$IMAGE_NAME:latest" \
                    .
                '''
            }
        }

        // Stage 6: Verify that the Docker image exists.
        stage('Verify Docker Image') {

            // Execute only when Service is selected instead of none.
            when {
                expression {
                    params.SERVICE_TO_DEPLOY != 'none'
                }
            }

            steps {
                sh '''
                    echo "Verifying Docker image..."

                    docker image inspect "$IMAGE_NAME:1.0.${BUILD_NUMBER}"

                    echo "Docker image verification successful."
                '''
            }
        }
        //step 7: the newly built Selected Service Container

        stage('Deploy Selected Service') {

            // Execute only when a service is selected.
            when {
                expression {
                    params.SERVICE_TO_DEPLOY != 'none'
                }
            }

            steps {

                // Identity Service credentials.
                withCredentials([
                        usernamePassword(
                                credentialsId: 'loopin-db-credentials',
                                usernameVariable: 'DB_USERNAME',
                                passwordVariable: 'DB_PASSWORD'
                        ),
                        string(
                                credentialsId: 'loopin-jwt-secret',
                                variable: 'JWT_SECRET'
                        )
                ]) {

                    sh '''
                # Capture the previously deployed image.
                PREVIOUS_IMAGE=$(docker inspect \
                    --format='{{.Config.Image}}' \
                    "$CONTAINER_NAME" 2>/dev/null || true)

                # Log previous deployment.
                if [ -n "$PREVIOUS_IMAGE" ]; then
                    echo "Previous image: $PREVIOUS_IMAGE"
                else
                    echo "No previous deployment found."
                fi

                # Remove existing container.
                docker rm -f "$CONTAINER_NAME" || true

                # Deploy the selected service.
                DEPLOYMENT_STARTED=false

                if docker run -d \
                    --name "$CONTAINER_NAME" \
                    --restart unless-stopped \
                    -p "$HOST_PORT:$CONTAINER_PORT" \
                    -e DB_URL="jdbc:mysql://host.docker.internal:3306/$DB_NAME" \
                    -e DB_USERNAME="$DB_USERNAME" \
                    -e DB_PASSWORD="$DB_PASSWORD" \
                    -e JWT_SECRET="$JWT_SECRET" \
                    "$IMAGE_NAME:1.0.${BUILD_NUMBER}"; then

                    DEPLOYMENT_STARTED=true
                    echo "Container started successfully."

                else
                    echo "ERROR: Docker container startup failed."
                fi

                # Wait for the new service to become healthy.
                MAX_ATTEMPTS=18
                ATTEMPT=0
                HEALTH_STATUS="missing"

                if [ "$DEPLOYMENT_STARTED" = "true" ]; then

                    HEALTH_STATUS="starting"

                    echo "Waiting for $CONTAINER_NAME to become healthy..."

                    while [ "$ATTEMPT" -lt "$MAX_ATTEMPTS" ]; do

                        HEALTH_STATUS=$(docker inspect \
                            --format='{{.State.Health.Status}}' \
                            "$CONTAINER_NAME" 2>/dev/null || echo "missing")

                        echo "Health status: $HEALTH_STATUS"

                        if [ "$HEALTH_STATUS" = "healthy" ]; then
                            echo "$CONTAINER_NAME is healthy!"
                            break
                        fi

                        if [ "$HEALTH_STATUS" = "unhealthy" ] || \
                           [ "$HEALTH_STATUS" = "missing" ]; then
                            echo "Deployment health check failed."
                            break
                        fi

                        ATTEMPT=$((ATTEMPT + 1))
                        sleep 10
                    done
                fi

                # Check deployment result.
                if [ "$HEALTH_STATUS" != "healthy" ]; then

                    echo "ERROR: New deployment failed."
                    echo "Starting automatic rollback..."

                    # Remove failed container.
                    docker rm -f "$CONTAINER_NAME" || true

                    # Check whether previous deployment exists.
                    if [ -z "$PREVIOUS_IMAGE" ]; then
                        echo "No previous image available for rollback."
                        echo "This was probably the first deployment."
                        exit 1
                    fi

                    echo "Restoring previous image: $PREVIOUS_IMAGE"

                    # Start previous version.
                    if ! docker run -d \
                        --name "$CONTAINER_NAME" \
                        --restart unless-stopped \
                        -p "$HOST_PORT:$CONTAINER_PORT" \
                        -e DB_URL="jdbc:mysql://host.docker.internal:3306/$DB_NAME" \
                        -e DB_USERNAME="$DB_USERNAME" \
                        -e DB_PASSWORD="$DB_PASSWORD" \
                        -e JWT_SECRET="$JWT_SECRET" \
                        "$PREVIOUS_IMAGE"; then

                        echo "CRITICAL: Failed to start previous container."
                        exit 1
                    fi

                    # Verify restored deployment.
                    echo "Verifying restored deployment..."

                    ROLLBACK_ATTEMPTS=18
                    ROLLBACK_COUNT=0
                    ROLLBACK_STATUS="starting"

                    while [ "$ROLLBACK_COUNT" -lt "$ROLLBACK_ATTEMPTS" ]; do

                        ROLLBACK_STATUS=$(docker inspect \
                            --format='{{.State.Health.Status}}' \
                            "$CONTAINER_NAME" 2>/dev/null || echo "missing")

                        echo "Rollback health status: $ROLLBACK_STATUS"

                        if [ "$ROLLBACK_STATUS" = "healthy" ]; then
                            break
                        fi

                        if [ "$ROLLBACK_STATUS" = "unhealthy" ] || \
                           [ "$ROLLBACK_STATUS" = "missing" ]; then
                            break
                        fi

                        ROLLBACK_COUNT=$((ROLLBACK_COUNT + 1))
                        sleep 10
                    done

                    # Confirm rollback result.
                    if [ "$ROLLBACK_STATUS" = "healthy" ]; then
                        echo "Rollback successful. Previous version is running."
                    else
                        echo "CRITICAL: Rollback failed. Previous version is unhealthy."
                        exit 1
                    fi

                    # Fail Jenkins because the new deployment failed.
                    exit 1
                fi

                echo "Deployment successful. $CONTAINER_NAME is healthy."
            '''
                }
            }
        }

    }

    // Execute these actions after the pipeline finishes.
    post {

        success {
            echo "Loopin pipeline completed successfully. Selected option: ${params.SERVICE_TO_DEPLOY}"
        }

        failure {
            echo 'Loopin CI failed. Check the Jenkins console output.'
        }
    }
}
