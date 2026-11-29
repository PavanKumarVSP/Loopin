pipeline {
    agent any // Run on any available Jenkins agent

    tools {
        maven 'Maven-3.9.11' // Use configured Maven installation
    }

    options {
        timestamps() // Add timestamps to build logs
        timeout(time: 20, unit: 'MINUTES') // Stop pipeline after 20 minutes
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm // Fetch source code from configured Git repository
            }
        }

        stage('Build and Test') {
            steps {
                sh 'mvn -B clean verify' // Clean, compile, test and verify Maven modules
            }
        }

        stage('Archive JAR') {
            steps {
                archiveArtifacts(
                    artifacts: 'services/identity-service/target/*.jar', // Select generated JAR files
                    allowEmptyArchive: true // Do not fail if no JAR is found
                )
            }
        }
    }

    post {
        success {
            echo 'Loopin backend build successful!' // Log successful build
        }

        failure {
            echo 'Loopin backend build failed. Check the console output.' // Log build failure
        }
    }
}
