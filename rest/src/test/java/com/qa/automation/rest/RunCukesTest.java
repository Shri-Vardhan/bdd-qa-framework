package com.qa.automation.rest;

import cucumber.api.CucumberOptions;
import cucumber.api.junit.Cucumber;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(strict = true,
        format = {"json:target/cucumber-report.json",
                "html:target/cucumber-html-report"},
        features = "src/test/resources",
        monochrome = true,
        glue = "com.qa.automation",
        tags = {"@Cucumber"}

)
public class RunCukesTest {
}
