
pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
    }

    tools {
        maven 'Maven-3.9'
    }

    environment {
        DOCKER_USER = "dockershubhampatil"
        DOCKER_TAG = "${BUILD_NUMBER}"
        KUBECONFIG = 'C:\\Users\\TCS\\.kube\\config'
    }

    stages {

        // 1. Git Checkout
        stage('Checkout') {
            steps {
                echo 'Checking out Banking Microservices'
                checkout scm
            }
        }

        // 2. Environment Check
        stage('Check Environment') {
            steps {
                bat 'java -version'
                bat 'mvn -version'
                bat 'docker --version'
                bat 'kubectl get nodes'
            }
        }

        // 3. Code Review Approval
        stage('Code Review Approval') {
            steps {
                input message: 'Approve build for all four microservices?',
                      ok: 'Approve and Continue'
            }
        }

        // 4. Maven Build
        stage('Maven Build') {
            steps {
                script {
                    def services = [
                        'account-service',
                        'customer-service',
                        'service-registry',
                        'Api-Gateway-Service'
                    ]

                    for (service in services) {
                        echo "Building ${service}"

                        dir(service) {
                            bat 'mvn clean package'
                        }
                    }
                }
            }
        }

        // 5. Docker Build
        stage('Docker Build') {
            steps {
                script {
                    def services = [
                        [
                            path: 'account-service',
                            image: 'nbc-account-creation'
                        ],
                        [
                            path: 'customer-service',
                            image: 'nbc-customer-creation'
                        ],
                        [
                            path: 'service-registry',
                            image: 'nbc-service-registry'
                        ],
                        [
                            path: 'Api-Gateway-Service',
                            image: 'nbc-api-gateway'
                        ]
                    ]

                    for (service in services) {
                        echo "Building Docker image: ${service.image}"

                        dir(service.path) {
                            bat """
                                docker build -t %DOCKER_USER%/${service.image}:%DOCKER_TAG% .
                            """
                        }
                    }
                }
            }
        }

        // 6. Docker Hub Push
        stage('Docker Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {

                    // Docker Login using PowerShell
                    bat '''
                        @echo off
                        powershell -NoProfile -NonInteractive -Command "$env:DOCKER_PASSWORD | docker login --username $env:DOCKER_USERNAME --password-stdin"
                        if errorlevel 1 exit /b 1
                    '''

                    script {
                        def images = [
                            'nbc-account-creation',
                            'nbc-customer-creation',
                            'nbc-service-registry',
                            'nbc-api-gateway'
                        ]

                        // Push all Docker images
                        for (img in images) {
                            echo "Pushing Docker image: ${img}"

                            bat """
                                docker push %DOCKER_USERNAME%/${img}:%DOCKER_TAG%
                            """
                        }
                    }

                    // Docker Logout
                    bat 'docker logout'
                }
            }
        }

        // 7. Kubernetes Deployment Approval
        stage('Kubernetes Deployment Approval') {
            steps {
                input message: 'Approve deployment of all four microservices?',
                      ok: 'Approve Deployment'
            }
        }

        // 8. Kubernetes Deployment
        stage('Deploy to Kubernetes') {
            steps {
                script {
                    def services = [
                        [
                            manifest: 'kubernetes/account-creation.yml',
                            deployment: 'account-creation',
                            container: 'account-creation',
                            image: 'nbc-account-creation'
                        ],
                        [
                            manifest: 'kubernetes/customer-creation.yml',
                            deployment: 'customer-creation',
                            container: 'customer-creation',
                            image: 'nbc-customer-creation'
                        ],
                        [
                            manifest: 'kubernetes/service-registry.yml',
                            deployment: 'service-registry',
                            container: 'service-registry',
                            image: 'nbc-service-registry'
                        ],
                        [
                            manifest: 'kubernetes/api-gateway.yml',
                            deployment: 'api-gateway',
                            container: 'api-gateway',
                            image: 'nbc-api-gateway'
                        ]
                    ]

                    for (service in services) {
                        echo "Deploying ${service.deployment}"

                        bat """
                            kubectl apply -f ${service.manifest}

                            kubectl set image deployment/${service.deployment} ${service.container}=%DOCKER_USER%/${service.image}:%DOCKER_TAG%

                            kubectl rollout status deployment/${service.deployment} --timeout=180s
                        """
                    }

                    bat 'kubectl get pods'
                    bat 'kubectl get services'
                }
            }
        }
    }

    post {
        success {
            echo 'All four Banking Microservices CI/CD completed successfully!'
        }

        failure {
            echo 'Banking Microservices CI/CD failed. Check Console Output.'
        }

        always {
            echo 'Banking Microservices pipeline execution completed.'
        }
    }
}
