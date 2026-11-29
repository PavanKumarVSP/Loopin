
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
                        artifacts: 'services/identity-service/target/*.jar',
                        allowEmptyArchive: false
                )
            }
        }

        // Stage 4: Build the Docker image using the generated JAR.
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
                        -f services/identity-service/Dockerfile \
                        -t loopin/identity-service:1.0.${BUILD_NUMBER} \
                        -t loopin/identity-service:latest \
                        .
                '''
            }
        }

        // Stage 5: Verify that the Docker image exists.
        stage('Verify Docker Image') {

            // Execute only when Service is selected instead of none.
            when {
                expression {
                    params.SERVICE_TO_DEPLOY != 'none'
                }
            }

            steps {
                sh '''
                    docker image inspect loopin/identity-service:1.0.${BUILD_NUMBER}
                    docker images loopin/identity-service
                '''
            }
        }
        //step 6: the newly built Identify Service Container
        stage('Deploy the Identify Service'){

            // Execute only when Service is selected instead of none.
            when {
                expression {
                    params.SERVICE_TO_DEPLOY != 'none'
                }
            }

            steps{
             withCredentials([
                     usernamePassword(
                             credentialsId:'loopin-db-credentials',
                             usernameVariable:'DB_USERNAME',
                             passwordVariable:'DB_PASSWORD'
                     ),
                     string(
                             credentialsId: 'loopin-jwt-secret',
                             variable: 'JWT_SECRET'
                     )
             ]){
                 // Replace the existing container with the new version.
                 sh '''
                        docker rm -f loopin-identity-service || true

                        docker run -d \
                            --name loopin-identity-service \
                            --restart unless-stopped \
                            -p 8081:8081 \
                            -e DB_URL="jdbc:mysql://host.docker.internal:3306/loopin_identity" \
                            -e DB_USERNAME="$DB_USERNAME" \
                            -e DB_PASSWORD="$DB_PASSWORD" \
                            -e JWT_SECRET="$JWT_SECRET" \
                            loopin/identity-service:1.0.${BUILD_NUMBER}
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
