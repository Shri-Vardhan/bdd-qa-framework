package com.qa.automation.rest;

import cucumber.api.CucumberOptions;
import cucumber.api.junit.Cucumber;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(strict = true,

        features = "src/test/resources",
        monochrome = true,
        glue = "com.qa.automation",
        tags = {"@Cucumber"}

)
public class RunCukesTest {
}
