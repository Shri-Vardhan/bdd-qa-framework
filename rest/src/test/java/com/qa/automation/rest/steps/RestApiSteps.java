package com.qa.automation.rest.steps;

import com.qa.automation.rest.action.RestApiAction;
import com.qa.automation.rest.api.RestApi;
import com.qa.automation.rest.model.LibraryBookDetails;
import com.qa.automation.rest.model.LibraryBooks;
import cucumber.api.java.en.Then;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

@Slf4j
public class RestApiSteps {
    private final RestApi restApi;
    private final RestApiAction restApiAction;

    public RestApiSteps(RestApi restApi, RestApiAction restApiAction) {
        this.restApi = restApi;
        this.restApiAction = restApiAction;
    }

    @Then("^convert \"([^\"]*)\" url Json file to a valid Json file$")
    public void convertUrlJsonFileToAValidJsonFile(String base) {
        restApiAction.convertToValidJsonFile(base);
    }


    @Then("^construct standardUrl")
    public void constructUrl() {
        String url = restApi.getUrl();
        System.out.println("\n\n Standard url = " + url);
    }

    @Then("^construct \"([^\"]*)\" url$")
    public void constructBaseUrl(String base) {
        String url = restApi.getUrl(base);
        System.out.println("\n\n Base url = " + url);
    }

    @Then("^construct \"([^\"]*)\" url with version \"([^\"]*)\"$")
    public void constructVersionURL(String base, String version) {
        String url = restApi.getUrl(base, version);
        System.out.println("\n\n Version url = " + url);
    }

    @Then("^get standardUrl status code$")
    public void getUrlStatusCode() {
        int statusCode = restApi.getUrlStatusCode();
        System.out.println("\n\n Standard URL status code = " + statusCode);
    }

    @Then("^get \"([^\"]*)\" url status code$")
    public void getUrlStatusCode(String base) {
        int statusCode = restApi.getUrlStatusCode(base);
        System.out.println("\n\n Base URL status code = " + statusCode);
    }

    @Then("^get \"([^\"]*)\" url with version \"([^\"]*)\" status code$")
    public void getUrlWithVersionStatusCode(String base, String version) {
        int statusCode = restApi.getUrlStatusCode(base, version);
        System.out.println("\n\n Version URL status code = " + statusCode);
    }

    @Then("^get \"([^\"]*)\" url output to string$")
    public void getUrlOutputToString(String base) {
        restApiAction.getUrlOutputToString(base);
    }

    @Then("^get \"([^\"]*)\" url with argument \"([^\"]*)\" output to string$")
    public void getUrlWithArgumentOutputToString(String base, String version) {
        restApiAction.getUrlOutputToString(base, version);
    }

    @Then("^serilize \"([^\"]*)\" url output as jsonobject$")
    public void serilizeUrlOutputAsJsonobject(String base) {
        ResponseEntity<LibraryBooks> responseEntity = restApi.serilizeUrlOutputAsJsonobject(base);
        System.out.println("\n\n Status code : " + responseEntity.getStatusCodeValue());
        System.out.println("\n\n Number of books in library : " + responseEntity.getBody().getLibrary().length);
    }

    @Then("^serialize json file into JsonObject$")
    public void serializeJsonFileIntoJsonObject() {
        LibraryBooks objectEntity = restApi.serializeJsonFileIntoJsonObject();
        System.out.println("Number of books in library : " + objectEntity.getLibrary().length);
    }

    @Then("^Add book with id (\\d+)$")
    public void addBookWithId(int bookId) {
        restApiAction.addBookUsingGettersSetters(bookId);
    }

    @Then("^Update book with id (\\d+)$")
    public void updateBookWithId(int bookId) {
        sleep();
        restApiAction.updateBook(bookId);
    }

    @Then("^Delete book with id (\\d+)$")
    public void deleteBookWithId(int bookId) {
        sleep();
        restApiAction.deleteBook(bookId);
    }

    public void sleep() {
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Then("^On \"([^\"]*)\" url count number of books with title equal to \"([^\"]*)\"$")
    public void onUrlCountNumberOfBooksWithEqualTo(String base, String titleValue) {
        restApiAction.searchBookCountOnTitle(base, titleValue);
    }

    @Then("^On \"([^\"]*)\" url search book with title \"([^\"]*)\" AND by author \"([^\"]*)\"$")
    public void onUrlSearchBookWithTitleANDByAuthor(String base, String titleValue, String authorName) {
        restApiAction.searchBookMatchTitleAndAuthor(base, titleValue, authorName);
    }

    @Then("^serilize bookId \"([^\"]*)\" from \"([^\"]*)\" url to jsonobject$")
    public void serilizeBookIdFromUrlToJsonobject(String bookId, String base) {
        ResponseEntity<LibraryBookDetails> libraryBookDetailsResponseEntity = restApi.serilizeUrlOutputAsJsonobject(base, bookId);
        System.out.println("\n\n Status code : " + libraryBookDetailsResponseEntity.getStatusCodeValue());
        System.out.println("Book title: " + libraryBookDetailsResponseEntity.getBody().getTitle());
    }
}