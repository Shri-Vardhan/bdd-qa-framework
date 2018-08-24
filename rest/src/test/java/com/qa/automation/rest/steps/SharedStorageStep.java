package com.qa.automation.rest.steps;

import com.qa.automation.common.SharedStorage;
import cucumber.api.java.en.Given;
import cucumber.api.java.en.Then;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SharedStorageStep {
    private final SharedStorage sharedStorage;

    public SharedStorageStep(SharedStorage sharedStorage) {
        this.sharedStorage = sharedStorage;
    }

    @Given("^Store CountryName \"([^\"]*)\" as key and captial \"([^\"]*)\" as its value in shared storage$")
    public void storeCountryNameAsKeyAndCaptialAsItsValueInSharedStorage(String key, String value) {
        sharedStorage.setSharedInfo(key, value);
        System.out.println("\n Value stored in shared storage is " + value + " for key " + key);
    }

    @Then("^Read capital for country name \"([^\"]*)\" from shared storage$")
    public void readCapitalForCountryNameFromSharedStorage(String key) throws Throwable {
        String value = sharedStorage.getSharedInfoItem(key, String.class);
        System.out.println("\n Value read from shared storage is " + value + " for key " + key);
    }
}