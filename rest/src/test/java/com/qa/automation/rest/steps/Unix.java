package com.qa.automation.rest.steps;

import cucumber.api.java.en.Then;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class Unix {

    // Scenario: Connect to a server that you dont have access but your Jenkin Slave (Unix) got ssh key for access
    @Then("^Check if user \"([^\"]*)\" can access sever \"([^\"]*)\" from jenkins node$")
    public void checkIfUserCanAccessSeverFromJenkinsNode(String user, String remoteServer) {
        String command = "ssh " + user + "@" + remoteServer;
        // execute above command on Jenkin slave using Jenkin job to connect to a remote server (Server on cloud)
        // Make sure that you will have remote server ssh key on Jenkin slave box
    }


    // Execute sh command on Jenkin slave (Unix) to check if "/home" folder exists
    @Then("^execute sh command on Jenkin slave machine$")
    public void executeShCommandOnUnixMachine() {
        String command = "ls -ld /home";
        int statusCode = runUnixCommandAndReturnStatus(command);

        if (statusCode != 0) {
            System.out.println("Simple sh command executed sucessfully");
        } else {
            System.out.println("Simple sh command failed execution");
        }
    }


    @Then("^Check if user \"([^\"]*)\" had access to folder \"([^\"]*)\" on server \"([^\"]*)\"$")
    public void checkIfUserHadAccessToFolderOnServer(String userName, String folderName, String serverIP) {
        String command = "ls -ld /home/chandra";
        log.info("\n\n Command : " + command);
        System.out.printf("\n\n Command : " + command);
        runUnixCommandAndReturnStatus(command);
    }


    private int runUnixCommandAndReturnStatus(String command) {
        return runUnixCommandAndReturnFirstLine(command, -1);
    }


    private int runUnixCommandAndReturnFirstLine(String command, int waitTimeInMins) {

        try {
            Process p = Runtime.getRuntime().exec(command);

            if (waitTimeInMins == -1) {
                try {
                    p.waitFor();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }


            } else {
                try {
                    p.waitFor(waitTimeInMins, TimeUnit.MINUTES);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }


            int status = p.exitValue();
            if (status != 0) {
                log.info("\n\n Failed executing shell command");


            }
        } catch (IOException e) {
            e.printStackTrace();

        }
        log.info("\n\n Sucess executing shell command");
        return 0;
    }


}