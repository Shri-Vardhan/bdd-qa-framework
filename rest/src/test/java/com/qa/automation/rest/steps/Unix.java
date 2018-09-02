package com.qa.automation.rest.steps;

import cucumber.api.java.en.Then;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

@Slf4j
public class Unix {

    // Execute sh command on Jenkin slave (Unix) to check if "/home" folder exists
    @Then("^execute command \"([^\"]*)\" on Jenkin slave machine$")
    public void executeUnixCommand(String command) {
        StringBuilder sb=new StringBuilder();
        StringBuilder stringBuilder = executeCommand(command);
        log.info("String Builder ---->");
        for (int i = 0; i < stringBuilder.length(); i++) {
            log.info(stringBuilder.substring(i));

        }


    }

    public StringBuilder executeCommand(String command) {
        int exitCode = 1;
        String line;
        StringBuilder result = new StringBuilder();
        log.info("Command executed on the server {}", command);
        log.info("Response received from the server....");

        try {
            Process p = Runtime.getRuntime().exec(command);

            BufferedReader inputReader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            while ((line = inputReader.readLine()) != null) {
                exitCode = 0;
                result = new StringBuilder("\n").append(line);
                log.info("{}",result);
            }

            if (exitCode == 1) {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(p.getErrorStream()));
                while ((line = errorReader.readLine()) != null) {
                    result = new StringBuilder("\n").append(line);
                    log.info("{}",result);
                }
            }
            p.waitFor();

        } catch (Exception e) {
            log.info("Error executing command: " + command);
        }
        return result;
    }


    public String backup_executeCommand(String postScriptCommand) {
        StringBuilder result = new StringBuilder("fail");

        try {
            Process p = Runtime.getRuntime().exec(postScriptCommand);

            BufferedReader inputReader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = inputReader.readLine()) != null) {
                result = new StringBuilder("success");
                log.info("Line --> " + line);
            }

            if (result.toString().equals("fail")) {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(p.getErrorStream()));
                while ((line = errorReader.readLine()) != null) {
                    result = new StringBuilder("\n").append(line);
                    log.info("Line --> " + line);
                }
            }
            p.waitFor();

        } catch (Exception e) {
            log.info("Error running command: " + postScriptCommand);
        }
        return result.toString();
    }


    private int OLDexecuteUnixCommand(String command) {
        return OLDexecuteUnixCommand(command, -1);
    }

    private int OLDexecuteUnixCommand(String command, int waitTimeInMins) {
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


// ***********************************************************************************************

    // Ssh is setup on jenkin slave machine
    @Then("^Check if user \"([^\"]*)\" can access sever \"([^\"]*)\" from jenkins node$")
    public void checkIfUserCanAccessSeverFromJenkinsNode(String user, String remoteServer) {
        String command = "ssh " + user + "@" + remoteServer;
        // execute above command on Jenkin slave machine to connect to target machine
        // Make sure that you will have ssh key for target server on Jenkin slave
    }


    // Ssh is setup on jenkin server (Install SSH agent plugin for this feature)
    @Then("^Check if user \"([^\"]*)\" had access to server \"([^\"]*)\"$")
    public void checkIfUserHadAccessToAServer(String userName, String serverIP) throws AutomationTestException {
        /*
        String command = "ssh " + userName + "@" + serverIP + "ls -ld /home/chandra";
        Response String received:        ssh: Could not resolve hostname 192.168.0.53ls: Name or service not known
        */
// Valid Commands
        String command = "ssh " + userName + "@" + serverIP;
        //String command = "ssh " + userName + "@" + serverIP + " pwd";
        //String command = "ssh " + userName + "@" + serverIP + " ls -ld /home/chandra";

// InValid Commands (Syntax error in command)
        // String command = "ssh " + userName + "@" + serverIP + "pwd";


        log.info("Command executed: " + command);
        String responseString = executeScript(command);
        System.out.println("\n\n Begining of Response\n\n");

        System.out.println(responseString);

        System.out.println("\n\n End Of Response\n\n ");
    }

    public String runUnixCommandAndReturnFirstLine(String command)
            throws AutomationTestException {
        return runUnixCommandAndReturnFirstLine(command, -1);
    }


    public String runUnixCommandAndReturnFirstLine(String command, int waitTimeInMins)
            throws AutomationTestException {
        try {
            log.info(String.format("Command to execute : '%s'", command));
            Process p = Runtime.getRuntime().exec(command);
            if (waitTimeInMins == -1) {
                p.waitFor();
            } else {
                p.waitFor(waitTimeInMins, TimeUnit.MINUTES);
            }
            int status = p.exitValue();
            log.info(String.format("Executed command status : '%s' ", ((status == 0) ? "Success" : "Fail")));
            if (status != 0) {
                return null;
            }
            BufferedReader buf = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String readLine = buf.readLine();
            buf.close();
            p.destroy();
            log.info(String.format("Returned first line: '%s'", readLine));
            return readLine;
        } catch (Exception e) {
            log.error("Exception : ", e.getMessage());
            throw new AutomationTestException(
                    String.format("Exception '%s' raised in '%s' method in %s class", e.getMessage(), new Object() {
                    }.getClass().getEnclosingMethod().getName(), new Object() {
                    }.getClass().getEnclosingClass().getName()));
        }
    }


    public String executeScript(String postScriptCommand) {
        StringBuilder result = new StringBuilder("fail");

        try {
            Process p = Runtime.getRuntime().exec(postScriptCommand);

            BufferedReader inputReader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = inputReader.readLine()) != null) {
                result = new StringBuilder("success");
            }

            if (result.toString().equals("fail")) {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(p.getErrorStream()));
                while ((line = errorReader.readLine()) != null) {
                    result = new StringBuilder("\n").append(line);
                }
            }
            p.waitFor();
            //p.destroy();

        } catch (Exception e) {
            System.out.println("Error running command: " + postScriptCommand);
        }
        return result.toString();
    }


    public class AutomationTestException extends Exception {
        public AutomationTestException(String message) {
            super(message);
        }
    }

}
