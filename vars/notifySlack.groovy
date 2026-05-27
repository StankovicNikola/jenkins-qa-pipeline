/**
 * Send a Slack notification.
 *
 * Usage:
 *   notifySlack(channel: '#qa-alerts', status: 'success', message: 'Tests passed')
 */
def call(Map config = [:]) {
    def channel = config.get('channel', '#qa-notifications')
    def status  = config.get('status',  'info')
    def message = config.get('message', '')

    def color = [success: 'good', failure: 'danger', warning: 'warning'].get(status, '#439FE0')

    slackSend(
        channel: channel,
        color: color,
        message: "${message}\n_Job: ${env.JOB_NAME} #${env.BUILD_NUMBER}_"
    )
}
