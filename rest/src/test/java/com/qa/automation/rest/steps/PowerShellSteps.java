package com.qa.automation.rest.steps;

import cucumber.api.java.en.Given;
import org.junit.Assert;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

public class PowerShellSteps {
    private String username, password, pspath, PS_COMMAND, result;

    @Given("^Check if exchange \"([^\"]*)\" environment is available$")
    public void check_environment(String environment) {

        username = "admin";
        password = "Password1";
        pspath = getScriptPath("check_environment.ps1");
        PS_COMMAND = "Powershell.exe -executionpolicy Unrestricted -File " + pspath
                + " " + "\"" + environment + "\""
                + " " + "\"" + username + "\""
                + " " + "\"" + password + "\"";

        System.out.println("Command executed : " + PS_COMMAND);

        result = executeScript(PS_COMMAND);

        if (result.equals("success"))
            Assert.assertTrue("Exchange server is available", true);
        else
            Assert.assertTrue(result, false);
    }


    public String getScriptPath(String filename) {
        File file = null;
        ClassLoader classLoader = getClass().getClassLoader();
        try {
            file = new File(classLoader.getResource("scripts/" + filename).getFile());
        } catch (Exception e) {
            System.out.println("Unable to find file: scripts/" + filename);
            Assert.assertTrue(filename + " file not found", false);
        }
        return file.getAbsolutePath();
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


}

