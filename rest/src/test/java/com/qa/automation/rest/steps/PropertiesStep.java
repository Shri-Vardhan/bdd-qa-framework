package com.qa.automation.rest.steps;

import com.qa.automation.common.helper.DatabasePropertiesHelper;
import com.qa.automation.rest.helper.LibraryPropertiesHelper;
import cucumber.api.java.en.Then;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class PropertiesStep {
    private final LibraryPropertiesHelper libraryPropertiesHelper;
    private final DatabasePropertiesHelper databasePropertiesHelper;

    public PropertiesStep(LibraryPropertiesHelper libraryPropertiesHelper, DatabasePropertiesHelper databasePropertiesHelper) {
        this.libraryPropertiesHelper = libraryPropertiesHelper;
        this.databasePropertiesHelper = databasePropertiesHelper;
    }

    @Then("^Read Library API \"([^\"]*)\" value$")
    public void readLibraryAPIValue(String propertyName) {
        String propertyValue = libraryPropertiesHelper.getPropertyValue(propertyName);
        System.out.println("\n Property Name " + propertyName + " = " + propertyValue);
    }

    @Then("^read \"([^\"]*)\" properties$")
    public void readProperties(String connectionType) throws Throwable {
        databasePropertiesHelper.connectToDB(connectionType);
    }

}
