/**
 * Reusable QA pipeline for running automated test suites.
 *
 * Usage in a project Jenkinsfile:
 *
 *   @Library('qa-pipeline') _
 *   qaTestPipeline(
 *     testSuite: 'cypress',
 *     environment: 'staging',
 *     browser: 'chrome',
 *     slackChannel: '#qa-alerts'
 *   )
 */
def call(Map config = [:]) {
    def testSuite   = config.get('testSuite',   'cypress')
    def environment = config.get('environment', 'staging')
    def browser     = config.get('browser',     'chrome')
    def slackChannel = config.get('slackChannel', '#qa-notifications')
    def baseUrl     = config.get('baseUrl',     env."${environment.toUpperCase()}_BASE_URL")

    pipeline {
        agent { label 'qa-runner' }

        options {
            timeout(time: 60, unit: 'MINUTES')
            disableConcurrentBuilds()
            buildDiscarder(logRotator(numToKeepStr: '30'))
        }

        environment {
            BASE_URL    = "${baseUrl}"
            API_URL     = credentials("${environment}-api-url")
            TEST_ENV    = "${environment}"
        }

        stages {
            stage('Checkout') {
                steps {
                    checkout scm
                }
            }

            stage('Install') {
                steps {
                    sh 'npm ci'
                }
            }

            stage('Run Tests') {
                steps {
                    script {
                        if (testSuite == 'cypress') {
                            sh "npx cypress run --browser ${browser} --reporter mochawesome"
                        } else if (testSuite == 'playwright') {
                            sh "npx playwright install --with-deps ${browser}"
                            sh "npx playwright test --project=${browser}"
                        } else {
                            error("Unknown testSuite: ${testSuite}. Use 'cypress' or 'playwright'.")
                        }
                    }
                }
            }

            stage('Publish Report') {
                steps {
                    script {
                        if (testSuite == 'cypress') {
                            publishHTML([
                                reportDir: 'cypress/reports',
                                reportFiles: 'index.html',
                                reportName: 'Cypress Report',
                                keepAll: true,
                            ])
                        } else {
                            publishHTML([
                                reportDir: 'playwright-report',
                                reportFiles: 'index.html',
                                reportName: 'Playwright Report',
                                keepAll: true,
                            ])
                        }
                    }
                }
            }
        }

        post {
            success {
                notifySlack(channel: slackChannel, status: 'success',
                    message: "✅ ${testSuite} tests passed on *${environment}* (${browser})")
            }
            failure {
                notifySlack(channel: slackChannel, status: 'failure',
                    message: "❌ ${testSuite} tests FAILED on *${environment}* (${browser}) — <${env.BUILD_URL}|View build>")
                archiveArtifacts artifacts: '**/screenshots/**,**/videos/**', allowEmptyArchive: true
            }
            always {
                cleanWs()
            }
        }
    }
}
