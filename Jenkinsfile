pipeline {
    agent any
    tools { jdk 'JAVA_HOME'; maven 'M2_HOME' }
    parameters {
        booleanParam(name: 'RUN_SONAR', defaultValue: true, description: 'Lancer SonarQube et le Quality Gate')
        booleanParam(name: 'DEPLOY_K8S', defaultValue: false, description: 'Deployer sur Kubernetes (Minikube doit tourner)')
    }
    environment {
        DOCKER_USER = 'mariemamdouni'
        IMAGE = 'amdounimariem_4actuariat_appgestiondesprojets'
    }
    stages {
        stage('GIT') { steps { checkout scm } }
        stage('Build') { steps { dir('backend') { sh 'mvn clean compile' } } }
        stage('Tests') { steps { dir('backend') { sh 'mvn test' } } }
        stage('SonarQube') {
            when { expression { params.RUN_SONAR } }
            steps { dir('backend') { withSonarQubeEnv('SonarQube') {
                sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.0.0.4389:sonar -Dsonar.projectKey=AppGestionDesProjets' } } }
        }
        stage('Quality Gate') {
            when { expression { params.RUN_SONAR } }
            steps { timeout(time: 5, unit: 'MINUTES') { waitForQualityGate abortPipeline: false } }
        }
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
        stage('Deploy to Kubernetes') {
            when { expression { params.DEPLOY_K8S } }
            steps {
                sh '''
                    kubectl apply -f k8s/
                    kubectl set image deployment/spring spring=$DOCKER_USER/$IMAGE:$BUILD_NUMBER -n devops
                    kubectl rollout status deployment/spring -n devops --timeout=300s
                    kubectl get pods -n devops
                '''
            }
        }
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
