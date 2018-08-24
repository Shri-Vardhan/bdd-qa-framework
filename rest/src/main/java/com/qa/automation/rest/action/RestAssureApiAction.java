package com.qa.automation.rest.action;

import com.qa.automation.rest.api.RestAssureApi;
import com.qa.automation.rest.model.LibraryBookDetails;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class RestAssureApiAction {
    private final RestAssureApi restAssureApi;

    public RestAssureApiAction(RestAssureApi restAssureApi) {
        this.restAssureApi = restAssureApi;
    }

    public void convertToJsonObjectUsingRestAssure(int id) throws IOException {
        LibraryBookDetails libraryBookDetails = restAssureApi.convertToJsonObjectRestAssure(LibraryBookDetails.class, "http://localhost:3000/library/" + id);
        System.out.println("\n\n Object to String (Rest Assure) : " + libraryBookDetails.toString());
    }

    public void getStatusCode() {
        String url = "http://localhost:3000/library";
        int statusCode = restAssureApi.getStatusCode(url);
        System.out.println("\n\n Status code received : " + statusCode);
    }

    public void getUrlResponseTime() {
        String url = "http://localhost:3000/library";
        long responseTime = restAssureApi.getResponseTime(url);
        System.out.println("\n\n Response time : " + responseTime);
    }

    public void getUrlResponse() {
        String url = "http://localhost:3000/library";
        String responseBodyReceived = restAssureApi.getResponse(url);
        System.out.println("\n\n URL response received : " + responseBodyReceived);
    }
}