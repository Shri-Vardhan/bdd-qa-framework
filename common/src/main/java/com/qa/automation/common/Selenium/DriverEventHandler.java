package com.qa.automation.common.Selenium;

import org.apache.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverEventListener;

public class DriverEventHandler implements WebDriverEventListener {
    private static Logger logger = Logger.getLogger(DriverEventHandler.class);


    public void afterChangeValueOf(WebElement arg0, WebDriver driver) {
        System.out.println("inside method afterChangeValueOf on " + arg0.toString());
    }

    public void afterScript(String arg0, WebDriver driver) {
        System.out.println("Inside the afterScript to, Script is " + arg0);
    }

    public void beforeChangeValueOf(WebElement arg0, WebDriver driver) {
        System.out.println("Inside the beforeChangeValueOf method");
    }

    public void beforeScript(String arg0, WebDriver driver) {
        System.out.println("Just before beforeScript " + arg0);
    }

    public void onException(Throwable arg0, WebDriver driver) {
        System.out.println("Exception occured at " + arg0.getMessage());
    }

    //Before clicking on element
    public void beforeClickOn(WebElement arg0, WebDriver driver) {
        System.out.println("	Before:	Click on " + arg0.toString());
    }

    //After clicking on element
    public void afterClickOn(WebElement arg0, WebDriver driver) {
        System.out.println("	After:	ClickOn on " + arg0.toString());
    }

    public void beforeAlertAccept(WebDriver webDriver) {

    }

    public void afterAlertAccept(WebDriver webDriver) {

    }

    public void afterAlertDismiss(WebDriver webDriver) {

    }

    public void beforeAlertDismiss(WebDriver webDriver) {

    }

    //Before Navigating to
    public void beforeNavigateTo(String arg0, WebDriver driver) {
        System.out.println("	Before:	NavigateTo " + arg0);
    }

    //After Navigating to
    public void afterNavigateTo(String arg0, WebDriver driver) {
        System.out.println("	After:	NavigateTo " + arg0);
    }

    //Before Navigating forward on the browser.
    public void beforeNavigateForward(WebDriver driver) {
        System.out.println("	Before:	NavigateForward " + driver.getCurrentUrl());
    }

    //After Navigating forward on the browser.
    public void afterNavigateForward(WebDriver driver) {
        System.out.println("	After:	NavigateForward " + driver.getCurrentUrl());
    }

    // Before Navigating back on the browser.
    public void beforeNavigateBack(WebDriver driver) {
        System.out.println("	Before:	NavigateBack " + driver.getCurrentUrl());
    }

    //After Navigating back on the browser.
    public void afterNavigateBack(WebDriver driver) {
        System.out.println("	After:	Navigateback " + driver.getCurrentUrl());
    }

    // Before finding a value
    public void beforeFindBy(By arg0, WebElement arg1, WebDriver driver) {
        if (arg1 == null) {
            System.out.println("	Before:	finding element: " + arg0.toString() + " on browser: " + driver.toString());

        } else {
            System.out.println("	Before:	finding element: " + arg0.toString() + " inside " + arg1.toString() + " Web element on browser: " + driver.toString());
        }
    }

    // After finding a value
    public void afterFindBy(By arg0, WebElement element, WebDriver driver) {
        if (element == null) {
            System.out.println("	After:	finding element: " + arg0.toString() + " on browser: " + driver.toString());
        } else {
            System.out.println("	After:	finding element: " + arg0.toString() + " inside " + element.toString() + " Web element on browser: " + driver.toString());
        }

    }

    public void afterChangeValueOf(WebElement arg0, WebDriver arg1, CharSequence[] arg2) {
        // TODO Auto-generated method stub
    }

    public void afterNavigateRefresh(WebDriver arg0) {
        // TODO Auto-generated method stub
    }

    public void beforeChangeValueOf(WebElement arg0, WebDriver arg1, CharSequence[] arg2) {
        // TODO Auto-generated method stub
    }

    public void beforeNavigateRefresh(WebDriver arg0) {
        // TODO Auto-generated method stub
    }

}