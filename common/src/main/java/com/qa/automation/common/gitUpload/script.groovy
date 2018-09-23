package com.qa.automation.common.gitUpload

import java.text.SimpleDateFormat

node('linux') {
    def resultDetails = ""
    //Global variable which will be used in all functions to get result file name.
    resultHTMLFile = 'Result.html' 
    try {
        echo "Build number"
        echo "${env.BUILD_NUMBER}"
        sh "rm ${env.WORKSPACE}/* -fr"
        checkout changelog: false, poll: false, scm: [$class: 'GitSCM', branches: [[name: '*/${GIT_BRANCH_NAME}']], doGenerateSubmoduleConfigurations: false, extensions: [], submoduleCfg: [], userRemoteConfigs: [[credentialsId: 'a30d8231-1c4e-4085-aade-3a5ac3bc3bfa', url: 'git@github.discoverfinancial.com:pymtsrv-org/cpp-sit-disputes-qa.git']]]
        echo "Build okay"
        def fileContent = readFile('./fileResources/jenkins/pipeline_iterator/regression_Bench.csv')
        def splitContent = fileContent.split('\n')
        def colHeading = splitContent[0].split(',')
        def initialiser = 1
        def testTags = ""
        //--------------------------------------------------------------------------------------------------------------------------------------------------------
        // NO PRSE download because changes are done in PRSE property file which will not be availble if download PRSE is done for each run
        //downloadPRSE();
        
        //--------------------------------------------------------------------------------------------------------------------------------------------------------
       	// Download hdfs client only when  
       	if("${EXECUTION_TYPE}"=="STAGE_AWF"){       
        	downloadHDFSClient();
        }
        
        //--------------------------------------------------------------------------------------------------------------------------------------------------------
        if("${EXECUTION_TYPE}"=="FILE_INGESTION"){	        
    	    downloadSparkPipeline();
        }
        
        //--------------------------------------------------------------------------------------------------------------------------------------------------------
        if("${EXECUTION_TYPE}"=="REPORTS"){
        	downloadReportingAdapter();
		}
		
        def testFound = false
        for (i = initialiser; i < splitContent.size(); i++) {
        	if ("${SPECIFIC_TEST}" == "NONE") {
                continue;
            }        
            
            currentBuild.displayName = "#" + "${env.BUILD_ID}" + " - ${SPECIFIC_TEST}"
            def colValues = new String[colHeading.size()]
            def colValuesMap = [:]

            colValues = splitContent[i].split(',')
            for (j = 0; j < colValues.size(); j++) {
                colValuesMap.put(colHeading[j].replaceAll('\r', ''), colValues[j].replaceAll('\r', ''))
            }
            if (colValues.size() < colHeading.size()) {
                for (k = colValues.size(); k < colHeading.size(); k++) {
                    colValuesMap.put(colHeading[k].replaceAll('\r', ''), "")
                }
            }

			testFound = true
            resultDetails = "<div><h3>-------------------------------------------------------------------------------------------------------------------------------------------------------------------------</h3></div>"
            resultDetails = "<div><h3> Validating report : '" + colValuesMap['REPORT_NAME'] + "'</h3></div>"
            
            try {
                def eventFolder = ""
                def sorFolder = ""
                def swcfFolder = ""
                if ("${DATA_CENTER}" == "SSB") {
                    eventFolder = "${HDFS_SSB_EVNT_INBOUND_PATH}"
                    sorFolder = "${HDFS_SSB_SOR_INBOUND_PATH}"
                    swcfFolder = "${HDFS_SSB_SWCF_INBOUND_PATH}"
                }
                if ("${DATA_CENTER}" == "BDC") {
                    eventFolder = "${HDFS_BDC_EVNT_INBOUND_PATH}"
                    sorFolder = "${HDFS_BDC_SOR_INBOUND_PATH}"
                    swcfFolder = "${HDFS_BDC_SWCF_INBOUND_PATH}"
                }
                
                //--------------------------------------------------------------------------------------------------------------------------------------------------------
                // Start from AWF file ingestion
                if ("${colValuesMap['EXECUTION_TYPE']}" == "STAGE_AWF") {
                    
                    //--------------------------------------------------------------------------------------------------------------------------------------------------------
                    // Clean existing data in hdfs [do not clean already taken back-up here]
                    cleanupHDFS("${colValuesMap['REPORT_NAME']}", sorFolder, eventFolder, swcfFolder,"${colValuesMap['SETTLEMENT_DATE_DAY1']}");
                    
                    //--------------------------------------------------------------------------------------------------------------------------------------------------------
					// Stage event
					stageFileToPRSE("${colValuesMap['TEST_TAG_STAGE_DAY1']}", "${colValuesMap['REPORT_NAME']}", "AWF", sorFolder, eventFolder, "StageEVENTDay1", "${colValuesMap['SETTLEMENT_DATE_DAY1']}");
                	
					//--------------------------------------------------------------------------------------------------------------------------------------------------------
					// Create back-up of canonical files generated by PRSE
					createBackup("${colValuesMap['EXECUTION_TYPE']}", sorFolder, eventFolder)
					continue;
                }
                
                //--------------------------------------------------------------------------------------------------------------------------------------------------------
                // Start from File ingestion stage
                if ("${colValuesMap['EXECUTION_TYPE']}" == "FILE_INGESTION") {               	
                	//--------------------------------------------------------------------------------------------------------------------------------------------------------
                    // Clean existing data in hdfs [do not clean already taken back-up here]
                    cleanupHDFS("${colValuesMap['REPORT_NAME']}", sorFolder, eventFolder, swcfFolder, "${colValuesMap['SETTLEMENT_DATE_DAY1']}");          
                         
                    //--------------------------------------------------------------------------------------------------------------------------------------------------------     
                    // Run File ingestion pipeline
                    runIngestionAggregationPipeline()                    
                                         
					//--------------------------------------------------------------------------------------------------------------------------------------------------------                                         
                    // restore backup - Here it is canonical file back-up and 
					restoreBackup("${colValuesMap['EXECUTION_TYPE']}", sorFolder, eventFolder)                                         
                                         
                    //------------------------------------------------------------------------------------------------------------------------------------------------------
					// Create back-up of dimension and aggregation folders
					createBackup("${colValuesMap['EXECUTION_TYPE']}", sorFolder, eventFolder)      	                	
                }
                
                
                //--------------------------------------------------------------------------------------------------------------------------------------------------------
                // Start from daily pipeline
                if ("${colValuesMap['EXECUTION_TYPE']}" == "REPORTS") {               	
 					//--------------------------------------------------------------------------------------------------------------------------------------------------------
                    // Clean existing data in hdfs [do not clean already taken back-up here]
                    cleanupHDFS("${colValuesMap['REPORT_NAME']}", sorFolder, eventFolder, swcfFolder, "${colValuesMap['SETTLEMENT_DATE_DAY1']}");          
 										
 					//--------------------------------------------------------------------------------------------------------------------------------------------------------
                	// Run reporting adapter
                	// runReportAdapter();
                	
                	//--------------------------------------------------------------------------------------------------------------------------------------------------------                                         
                    // restore backup - Here it is canonical file back-up and 
					restoreBackup("${colValuesMap['EXECUTION_TYPE']}", sorFolder, eventFolder)
                	
                	//--------------------------------------------------------------------------------------------------------------------------------------------------------
                	// Run daily pipeline                	
                    runDailyPipeline("DAY1", "${colValuesMap['SETTLEMENT_DATE_DAY1']}");
 					
                    //--------------------------------------------------------------------------------------------------------------------------------------------------------
					// Stage SOR
					//stageFileToPRSE("${colValuesMap['TEST_TAG_STAGE_SOR']}", "${colValuesMap['REPORT_NAME']}", "SOR", sorFolder, eventFolder, "StageEVENTDay1", "${colValuesMap['SETTLEMENT_DATE_DAY1']}");
				    Stage_SORToEdgeNode("${colValuesMap['SETTLEMENT_DATE_DAY1']}")  
				        
				    // Wait for daily pipeline to finish   
					monitorPipeline("SOR", eventFolder, sorFolder, "${colValuesMap['SETTLEMENT_DATE_DAY1']}"); 			                    
                    
                    
                    //--------------------------------------------------------------------------------------------------------------------------------------------------------
	                if ("${colValuesMap['YEAR']}" != "" && "${colValuesMap['MONTH']}" != "") {
	                    // Run monthly pipeline
	                    runMonthlyPipeline("${colValuesMap['MONTH']}", "${colValuesMap['YEAR']}");
	                }
                    
                    //--------------------------------------------------------------------------------------------------------------------------------------------------------
                	// Validate reports
                	echo "TEST_TAG_VALIDATE_DAY1- ${colValuesMap['TEST_TAG_VALIDATE_DAY1']}"
                	validateReport("${colValuesMap['REPORT_NAME']}", "${colValuesMap['TEST_TAG_VALIDATE_DAY1']}", "${colValuesMap['SETTLEMENT_DATE_DAY1']}")
                    
 				}
 				
 				
 				if ("${colValuesMap['EXECUTION_TYPE']}" == "VALIDATE_REPORTS") {
 					//--------------------------------------------------------------------------------------------------------------------------------------------------------
                	// Validate reports
                	echo "TEST_TAG_VALIDATE_DAY1- ${colValuesMap['TEST_TAG_VALIDATE_DAY1']}"
                	validateReport("${colValuesMap['REPORT_NAME']}", "${colValuesMap['TEST_TAG_VALIDATE_DAY1']}", "${colValuesMap['SETTLEMENT_DATE_DAY1']}")
 				} 				
 			}
            catch (all) {
                currentBuild.result = 'FAILURE'
            }
        }

        if (!testFound) {
            echo "Please check that selected test is present in regression.csv file"
        }
    } catch (all) {
        currentBuild.result = 'FAILURE'
        mail(to: 'nileshpawar@discover.com',
                subject: "FAILED: Test failed, '${env.JOB_NAME}' (${env.BUILD_NUMBER}) failed",
                body: "Please go to ${env.BUILD_URL}.");
    }
    finally {
        publishHTML([allowMissing: false, alwaysLinkToLastBuild: true, keepAll: true, reportDir: '', reportFiles: 'Result.html', reportName: 'Execution summary', reportTitles: 'Execution summary'])
        if ("${SPECIFIC_TEST}" == "ALL") {
            if (currentBuild.result == null) {
                emailext attachmentsPattern: 'Result.html', body: "Refer attachment for details", subject: "Success : Reporting nightly job, '${env.JOB_NAME}' (${env.BUILD_NUMBER})", to: 'nileshpawar@discover.com;vigneshganeshkumar@discover.com;richardroper@discover.com;thinessbabu@discover.com;rajuarelli@discover.com'
            } else {
                emailext attachmentsPattern: 'Result.html', body: "Refer attachment for details", subject: currentBuild.result + ": Reporting nightly job, '${env.JOB_NAME}' (${env.BUILD_NUMBER})", to: 'nileshpawar@discover.com;vigneshganeshkumar@discover.com;richardroper@discover.com;thinessbabu@discover.com;rajuarelli@discover.com'
            }
        }
    }
}
//--------------------------------------------------------------------------------------------------------------------------
// This function writes individual job build details to Execution Summary.html file
def createResultSummary(runTitle, buildObject, addCucumberPath) {
    def colorValue = "#b3ff66"
    if (buildObject.currentResult == "FAILURE") {
        currentBuild.result = 'FAILURE'
        colorValue = "#ff9999"
    }
    if (buildObject.currentResult == "ABORTED" ) {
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

//Custom sh to restrict echo on jenkins pipeline console.
def mysh(cmd) {
    sh('#!/bin/sh -e\n' + cmd)
}

//------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
// This function copies results folder from jobs to Pipeline workspace
def copyJobsResultsToWorkspace(reportName, jenkinsJobName, customJobName, buildNumber) {
    def dirToCreate = "./AllResults/" + reportName + "/" + customJobName + "-" + buildNumber
    def fullPathToCopyFile = dirToCreate + "**/*"
    sh "mkdir -p $dirToCreate"
    jobURL = "jenkins://e137f7f5264d4f74ae3c2d9d1b3e0f8a/pymtsrv-org/cpp-psqa/SIT/early-parallel-run/" + jenkinsJobName + "/"
    copyRemoteArtifacts from: jobURL, selector: [$class: 'LastCompletedRemoteBuildSelector'], timeout: '1h 2m 20s'
    sh "cp -r ./target/* $dirToCreate"
    sh "rm -r ./target"
}

def readPropertiesFromRemoteJob(String jenkinsJobName, String buildNumber, String filePath) {
    jobURL = "jenkins://e137f7f5264d4f74ae3c2d9d1b3e0f8a/pymtsrv-org/cpp-psqa/SIT/early-parallel-run/" + jenkinsJobName + "/"
    copyRemoteArtifacts from: jobURL, selector: [$class: 'SpecificRemoteBuildSelector', number: buildNumber], timeout: '3m'
    //runTimeProps will become global variable
    runTimeProps = readProperties file: filePath
}

def setJobResult(String result){
    if ("FAILURE".equals(result)) {
        currentBuild.result = 'FAILURE'
        error 'Build failed'
    }else if ("ABORTED".equals(result)) {
        currentBuild.result = 'ABORTED'
        error 'Build aborted'
    }
}
def downloadPRSE() {
    // Download PRSE network adapter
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

def downloadHDFSClient() {
    // Download hdfs-client
    stage('Download hdfs client') {
        echo 'Download hdfs client...'
        def jobDownloadHDFSClient = build job: 'Download_HDFS_Client', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'DOWNLOAD_LATEST_JAR', value: "$DOWNLOAD_LATEST_JAR"],
                        [$class: 'StringParameterValue', name: 'USER_NAME_HDFS_CLIENT', value: "$USER_NAME_HDFS_CLIENT"],
                        [$class: 'StringParameterValue', name: 'JAR_VERSION_TYPE', value: "$JAR_VERSION_TYPE_HDFS"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_HADOOP_CLUSTER', value: "$HOST_NAME_EDGE_SERVER"],
                        [$class: 'StringParameterValue', name: 'SPECIFIC_JAR_VERSION', value: "$HDFS_CLIENT_JAR"],
                        [$class: 'StringParameterValue', name: 'DATA_CENTER', value: "$DATA_CENTER"],
                        [$class: 'StringParameterValue', name: 'TEST_ENVIRONMENT', value: "$TEST_ENVIRONMENT"]
                ]
        def resultDetails = createResultSummary("Download HDFS-Client", jobDownloadHDFSClient, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        setJobResult(jobDownloadHDFSClient.result)
        def returnValue = jobDownloadHDFSClient.buildVariables
        resultDetails = "<div>Downloaded HDFS-Client version : '" + returnValue['VERSION_NUMBER'] + "', full path : '" + returnValue['HDFS'] + "'</div>"
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobDownloadHDFSClient.durationString
    }
}

def downloadSparkPipeline() {
    // Download spark pipeline jar
    stage('Download spark pipeline') {
        echo 'Download Spark Pipeline jar...'
        def jobDownloadSparkPipeline = build job: 'Download_SparkPipeline_Jar', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'TEST_ENVIRONMENT', value: "$TEST_ENVIRONMENT"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_EDGE_SERVER', value: "$HOST_NAME_EDGE_SERVER"],
                        [$class: 'StringParameterValue', name: 'USER_NAME_HDFS', value: "$USER_NAME_HDFS"],
                        [$class: 'StringParameterValue', name: 'DOWNLOAD_LATEST_JAR', value: "$DOWNLOAD_LATEST_JAR"],
                        [$class: 'StringParameterValue', name: 'JAR_VERSION_TYPE', value: "$JAR_VERSION_TYPE_SPARK_PIPELINE"],
                        [$class: 'StringParameterValue', name: 'SPARK_PIPELINE_JAR', value: "$SPARK_PIPELINE_JAR"]
                ]
        def resultDetails = createResultSummary("Download Sparkpipeline jar", jobDownloadSparkPipeline, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        setJobResult(jobDownloadSparkPipeline.result)
        def returnValue = jobDownloadSparkPipeline.buildVariables
        resultDetails = "<div>Downloaded spark pipeline version : '" + returnValue['PIPELINE_JAR'] + "'</div>"
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobDownloadSparkPipeline.durationString
    }
}

def downloadReportingAdapter() {
    // Download reporting adapter
    stage('Download Reporting adapter') {
        echo 'Download reporting adapter...'
        def jobDownloadReportingAdapter = build job: 'Download_ReportingAdapter_Jar', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'HOST_NAME_REPORTING_ADAPTOR', value: "$HOST_NAME_REPORTING_ADAPTOR"],
                        [$class: 'StringParameterValue', name: 'USER_NAME_REPORTING_ADAPTOR', value: "$USER_NAME_REPORTING_ADAPTOR"],
                        [$class: 'StringParameterValue', name: 'DOWNLOAD_LATEST_JAR', value: "$DOWNLOAD_LATEST_JAR"],
                        [$class: 'StringParameterValue', name: 'JAR_VERSION_TYPE', value: "$JAR_VERSION_TYPE_RPT_ADAPTER"],
                        [$class: 'StringParameterValue', name: 'REPORTING_ADAPTER_BASE_DIR', value: "$REPORTING_ADAPTER_BASE_DIR"],
                        [$class: 'StringParameterValue', name: 'REPORTING_PIPELINE_JAR', value: "$REPORTING_PIPELINE_JAR"]
                ]
        def resultDetails = createResultSummary("Download Reporting adapter jar", jobDownloadReportingAdapter, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobDownloadReportingAdapter.durationString
        setJobResult(jobDownloadReportingAdapter.result)
        def returnValue = jobDownloadReportingAdapter.buildVariables
        resultDetails = "<div>Downloaded reporting adapter version : '" + returnValue['DOWNLOADEDED_JAR'] + "'</div>"
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
    }
}

def cleanupHDFS(String reportName, String sorFolder, String eventFolder, String swcfFolder, String settlDate) {
    //Perform hdfs clean-up
    stage("CleanUp before Report - " + reportName + " run") {
        echo 'Cleaning HDFS for reporting'
        def jobHDFSCleanUp = build job: 'Cleanup_HDFS', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'HOST_NAME_EDGE_SERVER', value: "$HOST_NAME_EDGE_SERVER"],
                        [$class: 'StringParameterValue', name: 'SPARK_APPLICATION_USER_KEYTAB_FILE_PATH', value: "$SPARK_APPLICATION_USER_KEYTAB_FILE_PATH"],
                        [$class: 'StringParameterValue', name: 'SPARK_HADOOP_BASE_DIRECTORY', value: "$HDFS_ROOT"],
                        [$class: 'StringParameterValue', name: 'SPARK_INBOUND_EVNT_DIRECTORY', value: eventFolder],
                        [$class: 'StringParameterValue', name: 'SPARK_INBOUND_SOR_DIRECTORY', value: sorFolder],                        
                        [$class: 'StringParameterValue', name: 'USER_NAME_HDFS', value: "$USER_NAME_HDFS"],
                        [$class: 'StringParameterValue', name: 'EXECUTION_TYPE', value: "$EXECUTION_TYPE"],
                        [$class: 'StringParameterValue', name: 'GIT_BRANCH_NAME', value: "$GIT_BRANCH_NAME"],
                        [$class: 'StringParameterValue', name: 'DATA_CENTER', value: "$DATA_CENTER"],
                        [$class: 'StringParameterValue', name: 'CANONICAL_FILE_BACKUP_LOCATION', value: "$CANONICAL_FILE_BACKUP_LOCATION"],
                        [$class: 'StringParameterValue', name: 'INGESTION_FILE_BACKUP_LOCATION', value: "$INGESTION_FILE_BACKUP_LOCATION"],
                        [$class: 'StringParameterValue', name: 'HDFS_LOOKUP_FILE_LOCATION', value: "$HDFS_LOOKUP_FILE_LOCATION"],
                        [$class: 'StringParameterValue', name: 'SETTLEMENT_DATE_DAY', value: settlDate]
                        
                ]
        def resultDetails = createResultSummary("Cleanup HDFS", jobHDFSCleanUp, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobHDFSCleanUp.durationString
        setJobResult(jobHDFSCleanUp.result)
    }
}

def runIngestionAggregationPipeline() {
    stage('Run FileIngestion and aggregation spark Pipeline ') {
        echo 'Running ingestion and aggregation spark pipeline...'
        def jobRunPipeline = build job: 'Run_Spark_IngestionAggregationPipeline', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'HDFS_ROOT', value: "$HDFS_ROOT"],
                        [$class: 'StringParameterValue', name: 'HDFS_BDC_EVNT_INBOUND_PATH', value: "$HDFS_BDC_EVNT_INBOUND_PATH"],
                        [$class: 'StringParameterValue', name: 'HDFS_SSB_EVNT_INBOUND_PATH', value: "$HDFS_SSB_EVNT_INBOUND_PATH"],
                        [$class: 'StringParameterValue', name: 'SPARK_PIPELINE_JAR', value: "$SPARK_PIPELINE_JAR"],
                        [$class: 'StringParameterValue', name: 'SPARK_APPLICATION_USER_KEYTAB_FILE_PATH', value: "$SPARK_APPLICATION_USER_KEYTAB_FILE_PATH"],
                        [$class: 'StringParameterValue', name: 'USER_NAME_HDFS', value: "$USER_NAME_HDFS"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_EDGE_SERVER', value: "$HOST_NAME_EDGE_SERVER"],
                        [$class: 'StringParameterValue', name: 'TEST_ENVIRONMENT', value: "$TEST_ENVIRONMENT"],
                        [$class: 'StringParameterValue', name: 'HDFS_LOOKUP_FILE_LOCATION', value: "$HDFS_LOOKUP_FILE_LOCATION"],
                        [$class: 'StringParameterValue', name: 'STOP_RUNNING_JOB', value: "$STOP_RUNNING_JOB"],
                        [$class: 'StringParameterValue', name: 'SPECIFIC_REPORT', value: "$SPECIFIC_REPORT"]
                ]
        def resultDetails = createResultSummary("Run Ingestion and aggregation pipeline", jobRunPipeline, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobRunPipeline.durationString
        setJobResult(jobRunPipeline.result)
    }
}

def stageFileToPRSE(String testTags, String reportName, String type, String sorFolder, String eventFolder, String customJobName, String settlementDay) {
    testTags = testTags.replaceAll(';', ',')
    stage("Stage " + type + " file to PRSE day:" + settlementDay) {
        echo "Stage " + type + " file to PRSE day:" + settlementDay
        def jobStagePRSEInput = build job: 'Stage_EventsFile_To_CFBA', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'TEST_ENVIRONMENT', value: "$TEST_ENVIRONMENT"],
                        [$class: 'StringParameterValue', name: 'TEST_TAGS', value: "${testTags}"],
                        [$class: 'StringParameterValue', name: 'UPLOAD_FILES_TO_GIT', value: "$UPLOAD_FILES_TO_GIT"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_EDGE_SERVER', value: "$HOST_NAME_EDGE_SERVER"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_REPORTING_ADAPTOR', value: "$HOST_NAME_REPORTING_ADAPTOR"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_NETWORK_ADAPTOR', value: "$HOST_NAME_NETWORK_ADAPTOR"],
                        [$class: 'StringParameterValue', name: 'GIT_BRANCH_NAME', value: "$GIT_BRANCH_NAME"],
                        [$class: 'StringParameterValue', name: 'HDFS_ROOT', value: "$HDFS_ROOT"],
                        [$class: 'StringParameterValue', name: 'USER_NAME_CFBA_ADAPTOR', value: "$USER_NAME_CFBA_ADAPTOR"],
                        [$class: 'StringParameterValue', name: 'SPARK_INBOUND_EVNT_DIRECTORY', value: eventFolder],
                        [$class: 'StringParameterValue', name: 'SPARK_INBOUND_SOR_DIRECTORY', value: sorFolder],
                        [$class: 'StringParameterValue', name: 'SPARK_APPLICATION_USER_KEYTAB_FILE_PATH', value: "$SPARK_APPLICATION_USER_KEYTAB_FILE_PATH"],
                        [$class: 'StringParameterValue', name: 'SETTLEMENT_DATE_DAY', value: settlementDay],
                        [$class: 'StringParameterValue', name: 'DATA_CENTER', value: "$DATA_CENTER"],
                        [$class: 'StringParameterValue', name: 'CHECK_HDFS_POST', value: type],
                        [$class: 'StringParameterValue', name: 'USER_NAME_HDFS', value: "$USER_NAME_HDFS"],
                        [$class: 'StringParameterValue', name: 'USER_NAME_REPORTING_ADAPTOR', value: "$USER_NAME_REPORTING_ADAPTOR"]
                ]
        def resultDetails = createResultSummary("Stage " + type + " file to PRSE day:" + settlementDay, jobStagePRSEInput, true)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobStagePRSEInput.durationString
        setJobResult(jobStagePRSEInput.result)
        String buildNumber = jobStagePRSEInput.number
        readPropertiesFromRemoteJob("Stage_EventsFile_To_CFBA", buildNumber, "fileResources/anyTempFilesFolders/JenkinsParameters.properties")
        echo " value of NEXUS_UPLOAD_RESULT ${NEXUS_UPLOAD_RESULT}"
        if ("${NEXUS_UPLOAD_RESULT}" == "YES") {
            echo 'CopyJobResult'
            copyJobsResultsToWorkspace(reportName, "Stage_EventsFile_To_CFBA", customJobName, jobStagePRSEInput.number)
        }
    }
}

def runDailyPipeline(String executionDay, String settlementDay) {
    stage('Run Daily Spark Pipeline - ' + executionDay) {
        echo 'Running daily spark pipeline...'
        def jobRunDailyPipeline = build job: 'Run_Spark_DailyPipeline', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'TEST_ENVIRONMENT', value: "$TEST_ENVIRONMENT"],
                        [$class: 'StringParameterValue', name: 'HDFS_ROOT', value: "$HDFS_ROOT"],
                        [$class: 'StringParameterValue', name: 'SPARK_PIPELINE_JAR', value: "$SPARK_PIPELINE_JAR"],                       
                        [$class: 'StringParameterValue', name: 'USER_NAME_HDFS', value: "$USER_NAME_HDFS"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_EDGE_SERVER', value: "$HOST_NAME_EDGE_SERVER"],
                        [$class: 'StringParameterValue', name: 'SPARK_APPLICATION_USER_KEYTAB_FILE_PATH', value: "$SPARK_APPLICATION_USER_KEYTAB_FILE_PATH"],
                        [$class: 'StringParameterValue', name: 'HDFS_SSB_SOR_INBOUND_PATH', value: "$HDFS_SSB_SOR_INBOUND_PATH"],
                        [$class: 'StringParameterValue', name: 'HDFS_BDC_SOR_INBOUND_PATH', value: "$HDFS_BDC_SOR_INBOUND_PATH"],
                        [$class: 'StringParameterValue', name: 'HDFS_BDC_SWCF_INBOUND_PATH', value: "$HDFS_BDC_SWCF_INBOUND_PATH"],
                        [$class: 'StringParameterValue', name: 'HDFS_SSB_SWCF_INBOUND_PATH', value: "$HDFS_SSB_SWCF_INBOUND_PATH"],
                        [$class: 'StringParameterValue', name: 'PARTICIPANT_FILE_RELATIVE_PATH', value: "$PARTICIPANT_FILE_RELATIVE_PATH"],
                        [$class: 'StringParameterValue', name: 'STOP_RUNNING_JOB', value: "$STOP_RUNNING_JOB"],
                        [$class: 'StringParameterValue', name: 'GIT_BRANCH_NAME', value: "$GIT_BRANCH_NAME"],
                        [$class: 'StringParameterValue', name: 'HDFS_LOOKUP_FILE_LOCATION', value: "$HDFS_LOOKUP_FILE_LOCATION"],
                        [$class: 'StringParameterValue', name: 'EXECUTION_DAY', value: executionDay],
                        [$class: 'StringParameterValue', name: 'SPECIFIC_REPORT', value: "$SPECIFIC_REPORT"]
                ]

        def resultDetails = createResultSummary("Run daily pipeline" + settlementDay, jobRunDailyPipeline, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobRunDailyPipeline.durationString
        setJobResult(jobRunDailyPipeline.result)
    }
}

def runMonthlyPipeline(String month, String year) {
    stage('Run monthly pipeline') {
        echo 'Running monthly spark pipeline...'
        def jobRunMonthlyPipeline = build job: 'Run_Spark_MonthlyPipeline', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'TEST_ENVIRONMENT', value: "$TEST_ENVIRONMENT"],
                        [$class: 'StringParameterValue', name: 'HDFS_ROOT', value: "$HDFS_ROOT"],
                        [$class: 'StringParameterValue', name: 'SPARK_PIPELINE_JAR', value: "$SPARK_PIPELINE_JAR"],
                        [$class: 'StringParameterValue', name: 'HDFS_ROOT', value: "$HDFS_ROOT"],
                        [$class: 'StringParameterValue', name: 'MONTH', value: month],
                        [$class: 'StringParameterValue', name: 'YEAR', value: year],
                        [$class: 'StringParameterValue', name: 'PARTICIPANT_FILE_RELATIVE_PATH', value: "$PARTICIPANT_FILE_RELATIVE_PATH"],
                        [$class: 'StringParameterValue', name: 'USER_NAME_HDFS', value: "$USER_NAME_HDFS"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_EDGE_SERVER', value: "$HOST_NAME_EDGE_SERVER"]
                ]
        def resultDetails = createResultSummary("Run Monthly Pipeline", jobRunMonthlyPipeline, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobRunMonthlyPipeline.durationString
        setJobResult(jobRunMonthlyPipeline.result)
    }
}

def runReportAdapter() {
    stage('Run reporting adapter') {
        echo 'Running reporting adapter...'
        def jobRunRAAdapter = build job: 'Run_ReportingAdapter', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'ENV_TO_DEPLOY_TO', value: "$TEST_ENVIRONMENT"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_REPORTING_ADAPTOR', value: "$HOST_NAME_REPORTING_ADAPTOR"],
                        [$class: 'StringParameterValue', name: 'USER_NAME_REPORTING_ADAPTOR', value: "$USER_NAME_REPORTING_ADAPTOR"],
                        [$class: 'StringParameterValue', name: 'DOWNLOAD_LATEST_JAR', value: "$DOWNLOAD_LATEST_JAR"],
                        [$class: 'StringParameterValue', name: 'REPORTING_ADAPTER_BASE_DIR', value: "$REPORTING_ADAPTER_BASE_DIR"]
                ]
        def resultDetails = createResultSummary("Run Reporting adapter", jobRunRAAdapter, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobRunRAAdapter.durationString
        setJobResult(jobRunRAAdapter.result)
    }
}

//--------------------------------------------------------------------------------------------------------------------------
def validateHDFS(String reportName, String testTags, String settlementDay) {

    testTags = testTags.replaceAll(';', ',')
    stage('Validate HDFS') {
        echo 'Validate HDFS'
        def jobValidateHDFS = build job: 'EDGE_SERVER_Validation', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'GIT_BRANCH_NAME', value: "$GIT_BRANCH_NAME"],
                        [$class: 'StringParameterValue', name: 'USER_NAME_HDFS', value: "$USER_NAME_HDFS"],
                        [$class: 'StringParameterValue', name: 'DATA_CENTER', value: "$DATA_CENTER"],
                        [$class: 'StringParameterValue', name: 'TEST_ENVIRONMENT', value: "$TEST_ENVIRONMENT"],
                        [$class: 'StringParameterValue', name: 'TEST_TAGS', value: "${testTags}"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_EDGE_SERVER', value: "$HOST_NAME_EDGE_SERVER"],
                        [$class: 'StringParameterValue', name: 'HDFS_ROOT', value: "$HDFS_ROOT"],
                        [$class: 'StringParameterValue', name: 'SPARK_APPLICATION_USER_KEYTAB_FILE_PATH', value: "$SPARK_APPLICATION_USER_KEYTAB_FILE_PATH"],
                        [$class: 'StringParameterValue', name: 'SETTLEMENT_DATE_DAY', value: settlementDay]
                ]
        def resultDetails = createResultSummary("Validate HDFS", jobValidateHDFS, true)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobValidateHDFS.durationString
        echo " value of NEXUS_UPLOAD_RESULT ${NEXUS_UPLOAD_RESULT}"
        if ("${NEXUS_UPLOAD_RESULT}" == "YES") {
            echo 'CopyJobResult'
            copyJobsResultsToWorkspace(reportName, "EDGE_SERVER_Validation", "HDFSPreCheck", jobValidateHDFS.number)
        }
    }
}


//--------------------------------------------------------------------------------------------------------------------------
def validateReport(String reportName, String testTags, String settlementDay) {
    if (testTags != "") {
        testTags = testTags.replaceAll(';', ',')
        def jobValidateReport = null
        stage('Validate Reports') {
            echo 'Validating reports...'
            jobValidateReport = build job: 'Validate_Reports_At_ReportinAdapter', propagate: false,
                    parameters: [
                            [$class: 'StringParameterValue', name: 'TEST_ENVIRONMENT', value: "$TEST_ENVIRONMENT"],
                            [$class: 'StringParameterValue', name: 'TEST_TAGS', value: "${testTags}"],
                            [$class: 'StringParameterValue', name: 'UPLOAD_FILES_TO_GIT', value: "$UPLOAD_FILES_TO_GIT"],
                            [$class: 'StringParameterValue', name: 'HOST_NAME_REPORTING_ADAPTOR', value: "$HOST_NAME_REPORTING_ADAPTOR"],
                            [$class: 'StringParameterValue', name: 'USER_NAME_REPORTING_ADAPTOR', value: "$USER_NAME_REPORTING_ADAPTOR"],
                            [$class: 'StringParameterValue', name: 'GIT_BRANCH_NAME', value: "$GIT_BRANCH_NAME"]
                    ]
            echo "Job execution duration:" + jobValidateReport.durationString
        }
        def resultDetails = createResultSummary("Validate reports of :" + settlementDay, jobValidateReport, true)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        if ("${NEXUS_UPLOAD_RESULT}" == "YES") {
            copyJobsResultsToWorkspace(reportName, "Validate_Reports_At_ReportinAdapter", "Validate_Day:" + settlementDay, jobValidateReport.number)
        }
    }
}


//--------------------------------------------------------------------------------------------------------------------------
def monitorPipeline(String type, String eventFolder, String sorFolder, String settlementDay) {
    def pipelineType = ("AWF" == type) ? "(Ingestion)" : "(Daily)"
    stage("Monitor pipeline " + pipelineType) {

        List<StringParameterValue> list = new ArrayList<>()
        list.add([$class: 'StringParameterValue', name: 'TEST_ENVIRONMENT', value: "$TEST_ENVIRONMENT"])
        list.add([$class: 'StringParameterValue', name: 'HOST_NAME_EDGE_SERVER', value: "$HOST_NAME_EDGE_SERVER"])
        list.add([$class: 'StringParameterValue', name: 'HDFS_ROOT', value: "$HDFS_ROOT"])
        list.add([$class: 'StringParameterValue', name: 'SPARK_INBOUND_EVNT_DIRECTORY', value: eventFolder])
        list.add([$class: 'StringParameterValue', name: 'SPARK_INBOUND_SOR_DIRECTORY', value: sorFolder])
        list.add([$class: 'StringParameterValue', name: 'SPARK_APPLICATION_USER_KEYTAB_FILE_PATH', value: "$SPARK_APPLICATION_USER_KEYTAB_FILE_PATH"])
        list.add([$class: 'StringParameterValue', name: 'SETTLEMENT_DATE_DAY', value: settlementDay])
        list.add([$class: 'StringParameterValue', name: 'DATA_CENTER', value: "$DATA_CENTER"])
        list.add([$class: 'StringParameterValue', name: 'CHECK_HDFS_POST', value: type])
        list.add([$class: 'StringParameterValue', name: 'USER_NAME_HDFS', value: "$USER_NAME_HDFS"])
        list.add([$class: 'StringParameterValue', name: 'GIT_BRANCH_NAME', value: "$GIT_BRANCH_NAME"])
        for (prop in runTimeProps) {
            def propKey = "${prop.key}"
            def propValue = "${prop.value}"
            echo "runTimeProp key: ${propKey} value: ${propValue}"
            list.add([$class: 'StringParameterValue', name: propKey, value: propValue])
        }
        def jobPipelineMonitor = build job: 'FileUploader-HDFS', propagate: false, parameters: list
        echo "Job execution duration:" + jobPipelineMonitor.durationString
        def resultDetails = createResultSummary("Monitor pipeline:" + pipelineType, jobPipelineMonitor, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        setJobResult(jobPipelineMonitor.result)
    }
}

//--------------------------------------------------------------------------------------------------------------------------
def createBackup(String executionType, String sorFolder, String eventFolder) {
    
    stage("Create backup for execution type '"+executionType+"'") {
        echo 'Create Backup'
        def jobCreateBackup = build job: 'Backup_Create', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'HOST_NAME_EDGE_SERVER', value: "$HOST_NAME_EDGE_SERVER"],
                        [$class: 'StringParameterValue', name: 'SPARK_APPLICATION_USER_KEYTAB_FILE_PATH', value: "$SPARK_APPLICATION_USER_KEYTAB_FILE_PATH"],
                        [$class: 'StringParameterValue', name: 'SPARK_HADOOP_BASE_DIRECTORY', value: "$HDFS_ROOT"],
                        [$class: 'StringParameterValue', name: 'SPARK_INBOUND_EVNT_DIRECTORY', value: eventFolder],
                        [$class: 'StringParameterValue', name: 'SPARK_INBOUND_SOR_DIRECTORY', value: sorFolder],                        
                        [$class: 'StringParameterValue', name: 'USER_NAME_HDFS', value: "$USER_NAME_HDFS"],
                        [$class: 'StringParameterValue', name: 'EXECUTION_TYPE', value: "$EXECUTION_TYPE"],                 
                        [$class: 'StringParameterValue', name: 'GIT_BRANCH_NAME', value: "$GIT_BRANCH_NAME"],
                        [$class: 'StringParameterValue', name: 'CANONICAL_FILE_BACKUP_LOCATION', value: "$CANONICAL_FILE_BACKUP_LOCATION"],
                        [$class: 'StringParameterValue', name: 'INGESTION_FILE_BACKUP_LOCATION', value: "$INGESTION_FILE_BACKUP_LOCATION"]
                        
                ]
        def resultDetails = createResultSummary("Createback-up", jobCreateBackup, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobCreateBackup.durationString
        setJobResult(jobCreateBackup.result)
    }
}

//--------------------------------------------------------------------------------------------------------------------------
def restoreBackup(String executionType, String sorFolder, String eventFolder) {
    
    stage("Restore backup '"+ executionType +"'") {
        echo 'Create Backup'
        def jobRestoreBackup = build job: 'Backup_Restore', propagate: false,
                parameters: [
                        [$class: 'StringParameterValue', name: 'HOST_NAME_EDGE_SERVER', value: "$HOST_NAME_EDGE_SERVER"],
                        [$class: 'StringParameterValue', name: 'SPARK_APPLICATION_USER_KEYTAB_FILE_PATH', value: "$SPARK_APPLICATION_USER_KEYTAB_FILE_PATH"],
                        [$class: 'StringParameterValue', name: 'SPARK_HADOOP_BASE_DIRECTORY', value: "$HDFS_ROOT"],
                        [$class: 'StringParameterValue', name: 'SPARK_INBOUND_EVNT_DIRECTORY', value: eventFolder],
                        [$class: 'StringParameterValue', name: 'SPARK_INBOUND_SOR_DIRECTORY', value: sorFolder],                        
                        [$class: 'StringParameterValue', name: 'USER_NAME_HDFS', value: "$USER_NAME_HDFS"],
                        [$class: 'StringParameterValue', name: 'EXECUTION_TYPE', value: "$EXECUTION_TYPE"],                 
                        [$class: 'StringParameterValue', name: 'CANONICAL_FILE_BACKUP_LOCATION', value: "$CANONICAL_FILE_BACKUP_LOCATION"],
                        [$class: 'StringParameterValue', name: 'INGESTION_FILE_BACKUP_LOCATION', value: "$INGESTION_FILE_BACKUP_LOCATION"]
                        
                ]
        def resultDetails = createResultSummary("Create Backup", jobRestoreBackup, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobRestoreBackup.durationString
        setJobResult(jobRestoreBackup.result)
    }
}

//--------------------------------------------------------------------------------------------------------------------------
def Stage_SORToEdgeNode(String settlDate) {
    
    stage("Stage SOR") {
        echo 'Stage SOR'
        def jobRestoreBackup = build job: 'Stage_SORToEdgeNode', propagate: false,
                parameters: [
                
                		[$class: 'StringParameterValue', name: 'TEST_ENVIRONMENT', value: "$TEST_ENVIRONMENT"],
                        [$class: 'StringParameterValue', name: 'HOST_NAME_EDGE_SERVER', value: "$HOST_NAME_EDGE_SERVER"],
                        [$class: 'StringParameterValue', name: 'USER_NAME_HDFS', value: "$USER_NAME_HDFS"],
                        [$class: 'StringParameterValue', name: 'SPARK_HADOOP_BASE_DIRECTORY', value: "$HDFS_ROOT"],
                        [$class: 'StringParameterValue', name: 'SPARK_INBOUND_EVNT_DIRECTORY', value: eventFolder],
                        [$class: 'StringParameterValue', name: 'SPARK_INBOUND_SOR_DIRECTORY', value: sorFolder],                        
                        [$class: 'StringParameterValue', name: 'SPARK_APPLICATION_USER_KEYTAB_FILE_PATH', value: "$SPARK_APPLICATION_USER_KEYTAB_FILE_PATH"],
						[$class: 'StringParameterValue', name: 'SETTLEMENT_DATE_DAY', value: settlDate],                                             
                        [$class: 'StringParameterValue', name: 'DATA_CENTER', value: "$DATA_CENTER"],
                        
                ]
        def resultDetails = createResultSummary("Stage SOR", jobRestoreBackup, false)
        mysh('echo \'' + resultDetails + '\' >> ' + resultHTMLFile)
        echo "Job execution duration:" + jobRestoreBackup.durationString
        setJobResult(jobRestoreBackup.result)
    }
}


Language Version:  2.4.15 JVM: 10.0.1