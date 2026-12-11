pipeline {
    agent any
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Build & Test') {
            steps {
                sh 'mvn -B clean verify -Pproduction'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                    archiveArtifacts allowEmptyArchive: true, artifacts: 'target/site/jacoco/**'
                }
            }
        }
        stage('Trivy') { steps { sh 'trivy fs --scanners vuln --severity HIGH,CRITICAL --exit-code 1 .' } }
        stage('SonarQube Analysis') {
            steps {
                // Nama server "sonarqube" harus sama dengan konfigurasi Jenkins.
                withSonarQubeEnv('sonarqube') { sh 'sonar-scanner' }
            }
        }
        stage('Quality Gate') {
            steps { timeout(time: 10, unit: 'MINUTES') { waitForQualityGate abortPipeline: true } }
        }
        stage('Package') {
            steps {
                sh '''
                    rm -rf dist latest-app.zip
                    mkdir dist
                    cp target/ifs25022-proyek-pbo2026-springboot-motocare-0.0.1-SNAPSHOT.jar dist/app.jar
                    cd dist && zip ../latest-app.zip app.jar
                '''
            }
        }
        stage('Publish') {
            steps {
                archiveArtifacts artifacts: 'latest-app.zip,dist/app.jar', fingerprint: true
                sh 'echo "ARTIFACT_URL=$ARTIFACT_URL"'
            }
        }
        stage('Deploy') {
            steps {
                // ASUMSI (belum diverifikasi): token Bearer, field website_id,
                // dan respons progres memuat SUCCESS / FAILED.
                sh '''
                    set +x
                    curl -fsS -X POST "$URL_REDEPLOY" \
                        -H "Authorization: Bearer $DEPLOY_TOKEN" \
                        --data-urlencode "website_id=$WEBSITE_ID"
                    for i in $(seq 1 60); do
                        RESULT=$(curl -fsS "$URL_PROGRESS" -H "Authorization: Bearer $DEPLOY_TOKEN")
                        echo "$RESULT"
                        case "$RESULT" in
                            *FAILED*) exit 1 ;;
                            *SUCCESS*) exit 0 ;;
                        esac
                        sleep 10
                    done
                    exit 1
                '''
            }
        }
    }
}
