pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'rajesh3399/java-cicd-app'
        DOCKER_TAG = 'latest'
        DOCKER_CREDENTIALS = credentials('dockerhub')
        KUBECONFIG = ''
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Cloning the repository...'
                git branch: 'main',
                    url: 'https://github.com/kadiyala3/java-cicd-app.git'
            }
        }

        stage('Build with Maven') {
            steps {
                echo 'Building the application with Maven...'
                sh 'mvn clean package -DskipTests -B'
                echo 'Build completed successfully!'
            }
        }

        stage('Run Tests') {
            steps {
                echo 'Running unit tests...'
                sh 'mvn test -B'
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                    echo 'Tests completed.'
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                echo 'Building Docker image...'
                sh "docker build -t ${DOCKER_IMAGE}:${DOCKER_TAG} ."
                sh "docker tag ${DOCKER_IMAGE}:${DOCKER_TAG} ${DOCKER_IMAGE}:${BUILD_NUMBER}"
            }
        }

        stage('Login and Push to DockerHub') {
            steps {
                echo 'Logging in to DockerHub and pushing image...'
                sh "echo ${DOCKER_CREDENTIALS_PSW} | docker login -u ${DOCKER_CREDENTIALS_USR} --password-stdin"
                sh "docker push ${DOCKER_IMAGE}:${DOCKER_TAG}"
                sh "docker push ${DOCKER_IMAGE}:${BUILD_NUMBER}"
                echo 'Image pushed to DockerHub successfully!'
            }
        }

        stage('Deploy to Minikube') {
            steps {
                echo 'Deploying to Minikube Kubernetes cluster...'
                sh '''
                    export HOME=/var/lib/jenkins
                    export MINIKUBE_HOME=/var/lib/jenkins
                    export KUBECONFIG=/var/lib/jenkins/.kube/config

                    # Start minikube if not running
                    if ! minikube status 2>/dev/null | grep -q "Running"; then
                        minikube start --driver=docker --force
                    fi

                    # Configure docker to use minikube's docker daemon
                    eval $(minikube docker-env)

                    # Build image inside minikube
                    docker build -t rajesh3399/java-cicd-app:latest .

                    # Apply kubernetes deployment
                    kubectl apply -f k8s-deployment.yaml

                    # Wait for deployment to be ready
                    kubectl rollout status deployment/java-cicd-app --timeout=120s

                    echo 'Deployment to Kubernetes successful!'
                    kubectl get pods
                    kubectl get services
                '''
            }
        }

        stage('Verify Deployment') {
            steps {
                echo 'Verifying deployment...'
                sh '''
                    export HOME=/var/lib/jenkins
                    export MINIKUBE_HOME=/var/lib/jenkins
                    export KUBECONFIG=/var/lib/jenkins/.kube/config
                    kubectl get pods -l app=java-cicd-app
                    kubectl get svc java-cicd-app-service
                    echo "Application accessible at: $(minikube service java-cicd-app-service --url 2>/dev/null || echo 'http://localhost:30080')"
                '''
            }
        }
    }

    post {
        success {
            echo 'Pipeline completed successfully! Application is running on Kubernetes.'
        }
        failure {
            echo 'Pipeline failed. Please check the logs.'
        }
        always {
            sh 'docker logout || true'
        }
    }
}
