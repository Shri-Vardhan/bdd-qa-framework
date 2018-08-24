package com.qa.automation.common.Selenium;

import com.qa.automation.common.properties.SeleniumProperties;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.support.events.EventFiringWebDriver;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableConfigurationProperties({SeleniumProperties.class})
@Slf4j

public class SeleniumWebDriver {
    private final SeleniumProperties seleniumProperties;

    public SeleniumWebDriver(SeleniumProperties seleniumProperties) {
        this.seleniumProperties = seleniumProperties;
    }

    @Bean
    public WebDriver getDriver() {
        WebDriver wdriver = null;
        EventFiringWebDriver driver = null;

        DesiredCapabilities desCap = null;
        if (!seleniumProperties.getUIAutomation())
            switch (seleniumProperties.getBrowser()) {
                case "chrome": {
                    desCap = DesiredCapabilities.chrome();
                    System.setProperty("webdriver.chrome.driver", "C:\\chromedriver.exe");
                    setChromeDesireCapabilities(desCap);
                    wdriver = new ChromeDriver(desCap);
                    break;
                }

                case "firefox": {
                    System.setProperty("webdriver.firefox.marionette", "C:\\geckodriver.exe");
                    wdriver = new FirefoxDriver();
                    break;
                }

                default:
                    desCap = DesiredCapabilities.chrome();
                    System.setProperty("webdriver.chrome.driver", "C:\\chromedriver.exe");
                    setChromeDesireCapabilities(desCap);
                    wdriver = new ChromeDriver(desCap);
            }

        /*
            driverType = simple will initialize simple WebDriver
            driverType = NULL will initialize Event Firing WebDriver
            Set this value in application.yml file under environment details
            Note: Make sure that you update all other profiles if you have any.
         */
        if (!seleniumProperties.getUIAutomation())
            if (seleniumProperties.getDriveType().equalsIgnoreCase("simple")) {
                wdriver.manage().timeouts().implicitlyWait(30, TimeUnit.SECONDS);
                return wdriver;
            } else {
                driver = new EventFiringWebDriver(wdriver);
                DriverEventHandler handler = new DriverEventHandler();
                driver.register(handler);
                driver.manage().timeouts().implicitlyWait(30, TimeUnit.SECONDS);
                return driver;
            }

        return wdriver;
    }

    private void setChromeDesireCapabilities(DesiredCapabilities desCap) {
        desCap.setCapability(CapabilityType.ACCEPT_SSL_CERTS, true);
        desCap.setCapability(CapabilityType.SUPPORTS_JAVASCRIPT, true);
        desCap.setCapability("takesScreenshot", true);
        desCap.setCapability("webdriver.remote.quietExceptions", false);
    }
}