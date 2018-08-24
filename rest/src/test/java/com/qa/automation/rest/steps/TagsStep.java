package com.qa.automation.rest.steps;

import cucumber.api.java.en.Then;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TagsStep {
    @Then("^Print scenario information \"([^\"]*)\" \"([^\"]*)\" \"([^\"]*)\"$")
    public void printScenarioInformation(String tag01, String tag02, String tag03) {
        System.out.println("\n\n Feature file tag is '" + tag01 + "' and Scenario tags are '" + tag02 + "' and '" + tag03 + "'\n\n");
    }
}