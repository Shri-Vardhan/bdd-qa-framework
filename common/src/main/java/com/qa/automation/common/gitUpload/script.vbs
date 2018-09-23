import java.text.SimpleDateFormat

node('linux') {
    def resultDetails = ""    
	def 
    resultHTMLFile = 'Result.html'

    try {
        echo "Build number"
        echo "${env.BUILD_NUMBER}"
        sh "rm ${env.WORKSPACE}/* -fr"
        checkout changelog: false, poll: false, scm: [$class: 'GitSCM', branches: [[name: '*/${GIT_BRANCH_NAME}']], doGenerateSubmoduleConfigurations: false, extensions: [], submoduleCfg: [], userRemoteConfigs: [[credentialsId: 'a30d8231-1c4e-4085-aade-3a5ac3bc3bfa', url: 'git@github.discoverfinancial.com:pymtsrv-org/cpp-sit-disputes-qa.git']]]
        echo "Build okay"
        currentBuild.displayName = "#" + "${env.BUILD_ID}" + " - ${SPECIFIC_TEST}"

        try {
            downloadPRSE();
        }
        catch (all) {
            currentBuild.result = 'FAILURE'
        }

        resultDetails = "<div><h3>-------------------------------------------------------------------------------------------------------------------------------------------------------------------------</h3></div>"
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        testFound = true
        resultDetails = "<div><h3> Validating report : '" + colValuesMap['REPORT_NAME'] + "'</h3></div>"
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)


    } catch (all) {
        currentBuild.result = 'FAILURE'
    }
    finally {
        publishHTML([allowMissing: false, alwaysLinkToLastBuild: true, keepAll: true, reportDir: '', reportFiles: 'Result.html', reportName: 'Execution summary', reportTitles: 'Execution summary'])
    }
}



def createResultSummary(runTitle, buildObject, addCucumberPath) {
    def colorValue = "#b3ff66"
    if (buildObject.currentResult == "FAILURE") {
        currentBuild.result = 'FAILURE'
        colorValue = "#ff9999"
    }
    if (buildObject.currentResult == "ABORTED") {
        currentBuild.result = 'ABORTED'
        colorValue = "#e0e0e0"
    }
    def resultDetails = ""
    if (buildObject != null) {
        resultDetails = resultDetails + "<div><h3>" + runTitle + "</h3></div>"
        if (addCucumberPath) {
            resultDetails = resultDetails + "<table><tr><td style='width: 1000px' bgcolor='" + colorValue + "'>Build Number : '" + buildObject.number + "', Status : '" + buildObject.currentResult + "', Execution duration : '" + buildObject.durationString + "', Current build log : <a href=\"" + buildObject.absoluteUrl + "console\" target=\"_blank\">Click Here</a>,    <a href=\"" + buildObject.absoluteUrl + "cucumber-html-reports/overview-features.html\" target=\"_blank\">Cucumber Report</a></td></tr></table>"
        } else {
            resultDetails = resultDetails + "<table><tr><td style='width: 1000px' bgcolor='" + colorValue + "'>Build Number : '" + buildObject.number + "', Status : '" + buildObject.currentResult + "', Execution duration : '" + buildObject.durationString + "', Current build log : <a href=\"" + buildObject.absoluteUrl + "console\" target=\"_blank\">Click Here</a> </td></tr></table>"
        }
    }
    return resultDetails
}




def mysh(cmd) {
    sh('#!/bin/sh -e\n' + cmd)
}



def setJobResult(String result) {
    if ("FAILURE".equals(result)) {
        currentBuild.result = 'FAILURE'
        error 'Build failed'
    } else if ("ABORTED".equals(result)) {
        currentBuild.result = 'ABORTED'
        error 'Build aborted'
    }
}



def downloadPRSE() {
    stage('Download PRSE network adapter') {
        def dateFormat = new SimpleDateFormat("dd_MM_yyyy_HH:mm")
        def date = new Date()
        mysh('echo \'' + "Execution started at " + dateFormat.format(date) + '\' > ' + resultHTMLFile)
        echo 'Download PRSE network adapter...'
        def jobDownloadPRSE = build job: 'Download_PRSE', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'DOWNLOAD_LATEST_JAR', value: "$DOWNLOAD_LATEST_JAR"],
                        [$class: 'StringParameterValue', name: 'USER_NAME_PRSE_ADAPTOR', value: "$USER_NAME_PRSE_ADAPTOR"],
                        [$class: 'StringParameterValue', name: 'JAR_VERSION_TYPE', value: "$JAR_VERSION_TYPE_PRSE"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_NETWORK_ADAPTOR', value: "$HOST_NAME_NETWORK_ADAPTOR"],
                        [$class: 'StringParameterValue', name: 'SPECIFIC_JAR_VERSION', value: "$SPECIFIC_PRSE_JAR"],
                        [$class: 'StringParameterValue', name: 'DATA_CENTER', value: "$DATA_CENTER"],
                        [$class: 'StringParameterValue', name: 'TEST_ENVIRONMENT', value: "$TEST_ENVIRONMENT"]
                ]
        def resultDetails = createResultSummary("Download PRSE", jobDownloadPRSE, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        setJobResult(jobDownloadPRSE.result)
        def returnValue = jobDownloadPRSE.buildVariables
        resultDetails = "<div>Downloaded PRSE version : '" + returnValue['VERSION_NUMBER'] + "', full path : '" + returnValue['PRSE'] + "'</div>"
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobDownloadPRSE.durationString
    }
}


def sendEmail(){



}


Language Version:  2.4.15 JVM: 10.0.1