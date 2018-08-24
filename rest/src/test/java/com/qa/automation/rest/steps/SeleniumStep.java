package com.qa.automation.rest.steps;

import com.qa.automation.rest.action.SeleniumAction;
import cucumber.api.java.en.Given;
import cucumber.api.java.en.Then;

public class SeleniumStep {

    public final SeleniumAction seleniumAction;

    public SeleniumStep(SeleniumAction seleniumAction) {
        this.seleniumAction = seleniumAction;
    }

    @Given("^Load application url$")
    public void loadApplication() {
        seleniumAction.loadApplication();
    }

    @Then("^Load url \"([^\"]*)\"$")
    public void loadUrl(String url) {
        seleniumAction.loadUrl(url);
    }


    @Then("^print all buttons on a page$")
    public void printAllButtonsOnAPage() {
        seleniumAction.getAllButtons();
    }

    @Then("^print all input fields on a page$")
    public void printAllInputFieldsOnAPage() {
        seleniumAction.getAllInputFields();
    }

}