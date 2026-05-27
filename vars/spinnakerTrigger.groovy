/**
 * Trigger a Spinnaker pipeline after QA gates pass.
 *
 * Usage:
 *   spinnakerTrigger(
 *     application: 'my-app',
 *     pipeline: 'deploy-to-production',
 *     parameters: [env: 'production', version: env.BUILD_TAG]
 *   )
 */
def call(Map config = [:]) {
    def application = config.application
    def pipelineName = config.pipeline
    def parameters  = config.get('parameters', [:])
    def spinnakerUrl = env.SPINNAKER_URL

    def payload = groovy.json.JsonOutput.toJson([
        application: application,
        pipeline:    pipelineName,
        parameters:  parameters,
    ])

    def response = httpRequest(
        url: "${spinnakerUrl}/api/v1/pipelines/${application}/${pipelineName}",
        httpMode: 'POST',
        contentType: 'APPLICATION_JSON',
        requestBody: payload,
        validResponseCodes: '200:202',
    )

    echo "Spinnaker pipeline '${pipelineName}' triggered. Status: ${response.status}"
}
