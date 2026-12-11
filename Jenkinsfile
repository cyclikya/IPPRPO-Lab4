pipeline {
    agent any

    parameters {
        choice(
            name: 'APP_ENV',
            choices: ['dev', 'test'],
            description: 'Configuration environment to validate'
        )
    }

    stages {
        stage('Build') {
            steps {
                bat 'mvn compile'
            }
        }

        stage('Static Analysis') {
            steps {
                bat 'mvn checkstyle:check'
            }
        }

        stage('Test') {
            steps {
                bat 'mvn test'
            }
        }

        stage('Dependencies') {
            steps {
                bat 'mvn dependency:tree'
            }
        }

        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }

        stage('Configuration Check') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'music-account-settings-token',
                        variable: 'ACCOUNT_SETTINGS_TOKEN'
                    )
                ]) {
                    bat '"%JAVA_HOME%/bin/java.exe" -Dapp.config=config/%APP_ENV%.properties -cp target/music-service-1.0-SNAPSHOT.jar music.config.ConfigurationCheck'
                }
            }
        }
    }
}
