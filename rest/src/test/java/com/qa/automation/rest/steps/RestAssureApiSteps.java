package com.qa.automation.rest.steps;

import com.qa.automation.rest.action.RestAssureApiAction;
import cucumber.api.java.en.Then;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RestAssureApiSteps {
    private final RestAssureApiAction restAssureApiAction;

    public RestAssureApiSteps(RestAssureApiAction restAssureApiAction) {
        this.restAssureApiAction = restAssureApiAction;
    }

    @Then("^serilize bookId \"([^\"]*)\" from \"([^\"]*)\" url to jsonobject using RestAssure$")
    public void convertToJsonObjectUsingRestAssure(int id, String base) throws Throwable {
        restAssureApiAction.convertToJsonObjectUsingRestAssure(id);
    }

    @Then("^Get library api status code$")
    public void get_url_status_code() throws Throwable {
        restAssureApiAction.getStatusCode();
    }

    @Then("^Get library api response time$")
    public void getUrlResponseTime() throws Throwable {
        restAssureApiAction.getUrlResponseTime();
    }

    @Then("^Get library api response as String$")
    public void getLibraryApiResponseAsString() {
        restAssureApiAction.getUrlResponse();
    }
}