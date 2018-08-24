package com.qa.automation.rest.steps;

import cucumber.api.java.After;
import cucumber.api.java.Before;

public class TaggedHooks {
    @Before
    public void setup() {
        System.out.println("\n\n DEFAULT - execute before each scenario");
    }

    @After
    public void shutdown() {
        System.out.println("\n\n DEFAULT - execute after each scenario");
    }

    @Before("@TaggedHooks")
    public void setupRegression() {
        System.out.println("\n\n @TaggedHooks - execute before each scenario");
    }

    @After("@TaggedHooks")
    public void shutdownRegression() {
        System.out.println("\n\n @TaggedHooks - execute after each scenario");
    }

}
