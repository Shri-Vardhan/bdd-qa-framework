package com.qa.automation.rest.steps;

import com.qa.automation.common.Selenium.SeleniumWebDriver;
import cucumber.api.Scenario;
import cucumber.api.java.After;
import cucumber.api.java.Before;
import cucumber.api.java.en.Then;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

@Slf4j
public class ScenarioStep {
    private final SeleniumWebDriver seleniumWebDriver;
    Scenario scenario;
    WebDriver driver;

    public ScenarioStep(SeleniumWebDriver seleniumWebDriver) {
        this.seleniumWebDriver = seleniumWebDriver;
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        WebDriver driver = seleniumWebDriver.getDriver();
        System.out.println("Creating scenario Object....");
        this.scenario = scenario;
        this.driver = driver;
    }


    @Then("^print scenario details on Console and on Cucumber report")
    public void printScenarioTitle() {
        // Writes on the console
        System.out.println("\n Scenario Name : " + scenario.getName());
        System.out.println("\n Scenario Id : " + scenario.getId());
        System.out.println("\n Scenario Status : " + scenario.getStatus());
        System.out.println("\n Scenario to String : " + scenario.toString());

        // Write on the Cucumber report
        scenario.write("\n Scenario Name : " + scenario.getName());
        scenario.write("\n Scenario Id : " + scenario.getId());
        scenario.write("\n Scenario Status : " + scenario.getStatus());
        scenario.write("\n Scenario to String : " + scenario.toString());

        System.out.println("\n Tags found for scenatio : " + scenario.toString());
        Collection<String> sourceTagNames = scenario.getSourceTagNames();
        sourceTagNames.forEach((tags) -> {
            System.out.println("Tag Name : " + tags);
        });

        List<Integer> line = scenario.getLines();
        Iterator<Integer> iterator = line.iterator();
        while (iterator.hasNext()) {
            System.out.println("\n Scenario found at line number: " + iterator.next());
        }
    }


    @After
    public void teardown(Scenario scenario) {
        if (!scenario.isFailed()) {
            try {
                TakesScreenshot ts = (TakesScreenshot) driver;
                File source = ts.getScreenshotAs(OutputType.FILE);
                FileUtils.copyFile(source, new File("./Screenshots/" + scenario.getName() + ".png"));
                System.out.println("Screenshot taken");
            } catch (Exception e) {
                System.out.println("Exception while taking screenshot " + e.getMessage());
            }
        }

        if (!scenario.isFailed()) {
            try {
                System.out.println("Scenario FAILED... screen shot taken");
                scenario.write(driver.getCurrentUrl());
                byte[] screenShot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                scenario.embed(screenShot, "image/png");
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }

    }
}