/*
 * Security Scan Step for Jenkins
 *
 * This pipeline step runs Trivy security scans.
 * Full usage instructions, configuration options, and examples are in the README.
 */
void call(String imageReference = null) {
    try {
        trivy('fs --scanners vuln,misconfig,secret .', 'fs')
        if (imageReference) {
            trivy("image --scanners vuln,misconfig,secret --image-config-scanners misconfig,secret '${imageReference}'", 'image')
        }
        recordIssues(
            tool: trivy(pattern: 'trivy-*.json'),
            qualityGates: [[threshold: 1, type: 'TOTAL', criticality: 'UNSTABLE']]
        )
    } finally {
        sh script: 'rm -f trivy-*.json'
    }
}

private void trivy(String command, String scanName) {
    withEnv(['TRIVY_DISABLE_VEX_NOTICE=true']) {
        sh script: "trivy ${command} --disable-telemetry --no-progress --format json --output 'trivy-${scanName}.json'"
    }
}
