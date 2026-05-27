@Library('qa-pipeline') _

qaTestPipeline(
    testSuite:    'cypress',
    environment:  params.ENVIRONMENT ?: 'staging',
    browser:      params.BROWSER     ?: 'chrome',
    slackChannel: '#qa-notifications'
)
