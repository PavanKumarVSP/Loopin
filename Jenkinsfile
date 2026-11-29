
pipeline {

    // Run the pipeline on any available Jenkins agent.
    agent any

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
            steps {
                archiveArtifacts(
                        artifacts: 'services/identity-service/target/*.jar',
                        allowEmptyArchive: false
                )
            }
        }

        // Stage 4: Build the Docker image using the generated JAR.
        stage('Docker Image Build') {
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
            steps {
                sh '''
                    docker image inspect loopin/identity-service:1.0.${BUILD_NUMBER}
                    docker images loopin/identity-service
                '''
            }
        }
    }

    // Execute these actions after the pipeline finishes.
    post {

        success {
            echo 'Loopin CI successful! Docker image created.'
        }

        failure {
            echo 'Loopin CI failed. Check the Jenkins console output.'
        }
    }
}
