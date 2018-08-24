package com.qa.automation.rest.action;

import com.qa.automation.common.Selenium.SeleniumWebDriver;
import com.qa.automation.common.properties.SeleniumProperties;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class SeleniumAction {

    private final SeleniumProperties seleniumProperties;
    private final SeleniumWebDriver seleniumWebDriver;

    public SeleniumAction(SeleniumProperties seleniumProperties, SeleniumWebDriver seleniumWebDriver) {
        this.seleniumProperties = seleniumProperties;
        this.seleniumWebDriver = seleniumWebDriver;
    }

    public void loadApplication() {
        WebDriver driver = getDriver();
        String url = "http://" + seleniumProperties.getUrl();
        driver.get(url);
    }

    public void loadUrl(String url) {
        WebDriver driver = getDriver();
        driver.get(url);
    }

    // Get all buttons on a webpage
    public void getAllButtons() {
        WebDriver driver = seleniumWebDriver.getDriver();
        // List<WebElement> elements = driver.findElements(By.xpath("//*[@id='submit']"));
        List<WebElement> elements = driver.findElements(By.tagName("button"));

        System.out.println("Total buttons found on Login page= " + elements.size());
        for (int i = 0; i < elements.size(); i++)
            System.out.println("\n" + elements.get(i).getAttribute("title"));
    }


    // Get all input fields on a page
    public void getAllInputFields() {
        WebDriver driver = seleniumWebDriver.getDriver();
        // List<WebElement> elements = driver.findElements(By.tagName("input"));
        List<WebElement> elements = driver.findElements(By.xpath("//input[@type='text']"));

        System.out.println("Total input fields found on Login page= " + elements.size());
        for (int i = 0; i < elements.size(); i++)
            System.out.println("\n" + elements.get(i).getAttribute("name"));
    }

    private WebDriver getDriver() {
        WebDriver driver = seleniumWebDriver.getDriver();
        if (driver == null)
            Assert.fail("WebDriver not initialized: Set UIAutomation value to : True");
        return driver;
    }
}