pipeline {
    agent any
    
    environment {
        SEPT_SERVER = 'ec2-user@172.31.31.102'
        COMPOSE_PROJECT_NAME = 'rentmate'
        DEPLOY_DIR = '/home/ec2-user/rentmate-deploy'
        GIT_REPO = 'https://github.com/RMIT-SEPT-2025/team-project-group-7.git' // Update this
        GIT_BRANCH = 'main'
    }
    
    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out code from GitHub...'
                checkout scm
            }
        }
        
        stage('Deploy Code to SEPT Server') {
            steps {
                echo 'Copying code to SEPT server...'
                script {
                    // Create deployment directory on SEPT
                    sh """
                        ssh ${SEPT_SERVER} 'mkdir -p ${DEPLOY_DIR}'
                    """
                    
                    // Copy all necessary files to SEPT server
                    sh """
                        scp -r ${WORKSPACE}/* ${SEPT_SERVER}:${DEPLOY_DIR}/
                    """
                }
            }
        }
        
        stage('Build Images on SEPT') {
            steps {
                echo 'Building Docker images on SEPT server...'
                script {
                    sh """
                        ssh ${SEPT_SERVER} '
                            cd ${DEPLOY_DIR}
                            
                            # Build backend image
                            echo "Building backend image..."
                            docker build -t rentmate-backend:${BUILD_NUMBER} .
                            docker tag rentmate-backend:${BUILD_NUMBER} rentmate-backend:latest
                            
                            # Build frontend image
                            echo "Building frontend image..."
                            docker build -t rentmate-frontend:${BUILD_NUMBER} -f client/Dockerfile ./client
                            docker tag rentmate-frontend:${BUILD_NUMBER} rentmate-frontend:latest
                            
                            echo "Images built successfully!"
                        '
                    """
                }
            }
        }
        
        stage('Deploy to Swarm') {
            steps {
                echo 'Deploying to Docker Swarm from PROXY (Manager Node)...'
                script {
                    // Copy compose.yaml to PROXY /tmp
                    sh """
                        cp ${WORKSPACE}/compose.yaml /tmp/rentmate-compose.yaml
                    """
                    
                    // Force clean removal and redeploy
                    sh """
                        echo "=== Force removing all existing services ==="
                        docker service rm ${COMPOSE_PROJECT_NAME}_backend ${COMPOSE_PROJECT_NAME}_frontend ${COMPOSE_PROJECT_NAME}_db 2>/dev/null || true
                        
                        echo "=== Removing stack ==="
                        docker stack rm ${COMPOSE_PROJECT_NAME} 2>/dev/null || true
                        
                        echo "=== Waiting 30 seconds for complete cleanup ==="
                        sleep 30
                        
                        echo "=== Removing any leftover networks ==="
                        docker network rm ${COMPOSE_PROJECT_NAME}_rentmate-network 2>/dev/null || true
                        
                        echo "=== Current state ==="
                        docker service ls
                        docker network ls | grep ${COMPOSE_PROJECT_NAME} || echo "No networks found"
                        
                        echo "=== Deploying new stack ==="
                        docker stack deploy -c /tmp/rentmate-compose.yaml ${COMPOSE_PROJECT_NAME}
                        
                        echo "Stack deployed successfully!"
                    """
                }
            }
        }
        
        stage('Verify Deployment') {
            steps {
                echo 'Verifying deployment...'
                sh """
                    echo "Waiting for services to start..."
                    sleep 20
                    
                    echo "=== Docker Services ==="
                    docker service ls
                    
                    echo "=== Stack Status ==="
                    docker stack ps ${COMPOSE_PROJECT_NAME}
                    
                    echo "=== Backend Service Logs (last 20 lines) ==="
                    docker service logs --tail 20 ${COMPOSE_PROJECT_NAME}_backend || true
                    
                    echo "=== Frontend Service Logs (last 20 lines) ==="
                    docker service logs --tail 20 ${COMPOSE_PROJECT_NAME}_frontend || true
                """
            }
        }
    }
    
    post {
        success {
            echo '🎉 Pipeline completed successfully! ✅'
            echo "Application deployed at http://172.31.31.102"
            echo "Backend API: http://172.31.31.102:8080"
        }
        failure {
            echo '❌ Pipeline failed!'
            echo 'Check the console output for errors.'
        }
        always {
            echo 'Cleaning up Jenkins workspace...'
            cleanWs()
        }
    }
}
