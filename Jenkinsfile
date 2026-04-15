pipeline {
    agent any
    stages {
        stage('Build') {
            steps {
                bat 'mvn clean compile'
            }
        }
        stage('Test') {
            steps {
                bat 'mvn test'
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
                success {
                    echo 'All 14 tests passed.'
                }
                failure {
                    echo 'Tests failed - check surefire report.'
                }
            }
        }
        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }
    }
    post {
        success {
            echo 'Pipeline completed successfully - Member 5 Async Delta Analysis'
        }
        failure {
            echo 'Pipeline failed.'
        }
    }
}