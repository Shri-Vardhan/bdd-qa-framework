package com.qa.automation.rest.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qa.automation.common.api.Api;
import com.qa.automation.rest.properties.LibraryApiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

import static io.restassured.RestAssured.given;


@Slf4j
@Component
public class RestAssureApi extends Api {

    ObjectMapper mapper = new ObjectMapper();

    public RestAssureApi(LibraryApiProperties libraryApiProperties) {
        super(libraryApiProperties.getProtocol().equalsIgnoreCase("HTTPS") ? Protocol.HTTPS : Protocol.HTTP,
                libraryApiProperties.getHost(),
                libraryApiProperties.getPort(),
                libraryApiProperties.getVersion(),
                libraryApiProperties.getBase());
    }

    public <T> T convertToJsonObjectRestAssure(Class<T> t, String url) throws IOException {
        String responseBodyReceived = given ().contentType ( "application/json" ).when ().get (url).andReturn ().asString ();
        return mapper.readValue(responseBodyReceived, t);
    }

    public int getStatusCode(String url) {
        int statusCode = given().when().get(url).andReturn().statusCode();
        return statusCode;

    }

    public long getResponseTime(String url) {
        long time = given().when().get(url).then().extract().time();
        return time;
    }


    public String getResponse(String url) {
        String response = given().contentType("application/json").when().get(url).andReturn().asString();
        return response;
    }
}