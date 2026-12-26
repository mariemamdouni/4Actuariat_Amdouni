pipeline {
    agent any
    tools { jdk 'JAVA_HOME'; maven 'M2_HOME' }
    environment {
        DOCKER_USER = 'mariemamdouni'
        IMAGE = 'amdounimariem_4actuariat_appgestiondesprojets'
    }
    stages {
        stage('GIT') { steps { checkout scm } }
        stage('Build') { steps { dir('backend') { sh 'mvn clean compile' } } }
        stage('Tests') { steps { dir('backend') { sh 'mvn test' } } }
        stage('SonarQube') { steps { dir('backend') { withSonarQubeEnv('SonarQube') {
            sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.0.0.4389:sonar -Dsonar.projectKey=AppGestionDesProjets' } } } }
        stage('Quality Gate') { steps { timeout(time: 5, unit: 'MINUTES') { waitForQualityGate abortPipeline: false } } }
        stage('Package') { steps { dir('backend') { sh 'mvn package -DskipTests' } } }
        stage('Docker Build') { steps { dir('backend') {
            sh 'docker build -t $DOCKER_USER/$IMAGE:$BUILD_NUMBER -t $DOCKER_USER/$IMAGE:latest .' } } }
        stage('Docker Push') { steps {
            withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'DH_USER', passwordVariable: 'DH_PASS')]) {
                sh '''
                    echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin
                    docker push $DOCKER_USER/$IMAGE:$BUILD_NUMBER
                    docker push $DOCKER_USER/$IMAGE:latest
                    docker logout
                '''
            } } }
    }
    post {
        success {
            mail to: 'mariemamdouni555@gmail.com',
                 subject: "SUCCES - ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: "Le build est reussi.\nDetails : ${env.BUILD_URL}"
        }
        failure {
            mail to: 'mariemamdouni555@gmail.com',
                 subject: "ECHEC - ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: "Le build a echoue.\nConsole : ${env.BUILD_URL}console"
        }
    }
}
