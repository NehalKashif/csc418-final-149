pipeline {
    agent any

    triggers {
        pollSCM('H/2 * * * *')
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t shopcalc-149:${BUILD_NUMBER} .'
            }
        }

        stage('Approval') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    input message: 'Approve deployment of shopcalc-149?'
                }
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    set -eu
                    container_id=$(docker ps -aq --filter 'name=^/shopcalc-149$')
                    if [ -n "$container_id" ]; then
                        docker rm -f "$container_id"
                    fi
                    docker run -d --name shopcalc-149 -e REG_NO=FA23-BSE-149 -p 8149:8080 "shopcalc-149:${BUILD_NUMBER}"
                '''
            }
            post {
                always {
                    sh 'docker image prune -f'
                }
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    set -eu
                    attempt=1
                    score5=unavailable
                    score10=unavailable
                    while [ "$attempt" -le 30 ]; do
                        score5=$(curl --fail --silent --show-error --max-time 3 "http://localhost:8149/score?x=5" 2>/dev/null) || score5=unavailable
                        score10=$(curl --fail --silent --show-error --max-time 3 "http://localhost:8149/score?x=10" 2>/dev/null) || score10=unavailable
                        if [ "$score5" = "41" ] && [ "$score10" = "76" ]; then
                            echo "Smoke test succeeded: x=5 returned 41 and x=10 returned 76."
                            exit 0
                        fi
                        sleep 2
                        attempt=$((attempt + 1))
                    done
                    echo "Smoke test failed: expected x=5 to return 41 and x=10 to return 76; got x=5=$score5 and x=10=$score10." >&2
                    exit 1
                '''
            }
        }
    }

    post {
        success {
            echo 'Pipeline succeeded: deployment and smoke tests completed.'
        }
        failure {
            echo 'Pipeline failed. Check the stage logs for details.'
        }
        aborted {
            echo 'Pipeline was aborted or timed out before completion.'
        }
    }
}
