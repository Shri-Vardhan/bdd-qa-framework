package com.qa.automation.rest.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qa.automation.common.api.Api;
import com.qa.automation.rest.model.LibraryBookDetails;
import com.qa.automation.rest.model.LibraryBooks;
import com.qa.automation.rest.properties.LibraryApiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import java.io.File;
import java.io.IOException;

import static io.restassured.RestAssured.given;
import static org.hamcrest.core.Is.is;
import static org.hamcrest.core.IsNull.notNullValue;
import static org.junit.Assert.assertThat;



@Slf4j
@Component
public class RestApi extends Api {

    ObjectMapper mapper = new ObjectMapper();

    public RestApi(LibraryApiProperties libraryApiProperties) {
        super(libraryApiProperties.getProtocol().equalsIgnoreCase("HTTPS") ? Protocol.HTTPS : Protocol.HTTP,
                libraryApiProperties.getHost(),
                libraryApiProperties.getPort(),
                libraryApiProperties.getVersion(),
                libraryApiProperties.getBase());
    }

    public String getUrl() {
        return (getBaseUrl());
    }

    public String getUrl(String base) {
        return getBaseUrl() + "" + base;
    }

    public String getUrl(String base, String version) {
        return getBaseUrl() + "/" + base + "/" + version;
    }


    public int getUrlStatusCode() {
        ResponseEntity<String> objectResponseEntity = get(getBaseUrl(), requestHeaders(), String.class);
        return objectResponseEntity.getStatusCodeValue();
    }


    public int getUrlStatusCode(String base) {
        String baseUrl = getBaseUrl() + "" + base;
        ResponseEntity<String> objectResponseEntity = get(baseUrl, requestHeaders(), String.class);
        assertThat(objectResponseEntity.getStatusCode(), is(HttpStatus.OK));
        return objectResponseEntity.getStatusCodeValue();
    }


    public int getUrlStatusCode(String base, String version) {
        String versionUrl = getBaseUrl() + "/" + base + "/" + version;
        ResponseEntity<String> objectResponseEntity = get(versionUrl, requestHeaders(), String.class);
        return objectResponseEntity.getStatusCodeValue();
    }


    public ResponseEntity<String> getUrlOutputToString(String base) {
        String baseUrl = getBaseUrl() + "" + base;
        ResponseEntity<String> objectResponseEntity = get(baseUrl, requestHeaders(), String.class);
        return objectResponseEntity;
    }

    public String getUrlOutputToString(String base, String version) {
        String versionUrl = getBaseUrl() + "/" + base + "/" + version;
        ResponseEntity<String> objectResponseEntity = get(versionUrl, requestHeaders(), String.class);
        String body = objectResponseEntity.getBody();
        assertThat(body, is(notNullValue()));
        return objectResponseEntity.getBody();
    }

    public ResponseEntity<LibraryBooks> serilizeUrlOutputAsJsonobject(String base) {
        // base should be only db, if you use convert response to a valid Json format
        String baseUrl = getBaseUrl() + "/" + base;
        ResponseEntity<LibraryBooks> libraryBooksResponseEntity = get(baseUrl, requestHeaders(), LibraryBooks.class);
        return libraryBooksResponseEntity;
    }

    public ResponseEntity<LibraryBookDetails> serilizeUrlOutputAsJsonobject(String base, String bookId) {
        // base should be only db, if you use convert response to a valid Json format
        String baseUrl = getBaseUrl() + "/" + base + "/" + bookId;
        ResponseEntity<LibraryBookDetails> libraryBookDetailsResponseEntity = get(baseUrl, requestHeaders(), LibraryBookDetails.class);
        return libraryBookDetailsResponseEntity;
    }


    public LibraryBooks serializeJsonFileIntoJsonObject() {
        try {
            LibraryBooks libraryBooks = mapper.readValue(new File("c:\\test.json"), LibraryBooks.class);
            return libraryBooks;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void postOperation(int bookId, LibraryBookDetails libraryBookDetailsPost) {
        String baseUrl = "http://localhost:3000/library/";
        ResponseEntity<String> post = post(baseUrl, requestHeaders(), libraryBookDetailsPost, String.class);
    }

    public void updateOperation(Integer bookId, LibraryBookDetails libraryBookDetailsPost) {
        String baseUrl = "http://localhost:3000/library/" + bookId;
        ResponseEntity<String> post = put(baseUrl, requestHeaders(), libraryBookDetailsPost, String.class);
    }

    public void getDeleteResponse(int bookId) {
        String baseUrl = "http://localhost:3000/library/" + bookId;
        System.out.println("Base Url = " + baseUrl);
        ResponseEntity<String> deleteReponse = delete(baseUrl, requestHeaders(), String.class);
    }


    public <T> T convertToJsonObjectRestAssure(Class<T> t, String url) throws IOException {
        String responseBodyReceived = given ().contentType ( "application/json" ).when ().get (url).andReturn ().asString ();
        return mapper.readValue(responseBodyReceived, t);
    }
}