package com.qa.automation.rest.action;

import com.qa.automation.rest.api.RestApi;
import com.qa.automation.rest.api.RestAssureApi;
import com.qa.automation.rest.model.LibraryAuthorDetails;
import com.qa.automation.rest.model.LibraryBookDetails;
import com.qa.automation.rest.model.LibraryBooks;
import com.qa.automation.rest.model.LibraryReferenceBooks;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;

@Slf4j
@Component
public class RestApiAction {
    private final RestApi restApi;
    private final RestAssureApi restAssureApi;

    public RestApiAction(RestApi restApi, RestAssureApi restAssureApi) {
        this.restApi = restApi;
        this.restAssureApi = restAssureApi;
    }

    public void getUrlOutputToString(String base) {
        ResponseEntity<String> urlOutputToString = restApi.getUrlOutputToString(base);
        /* Here you validate output OR extract values from output */
        System.out.println("\n\n Base URL output to String : \n\n" + urlOutputToString.getBody());
    }

    public void getUrlOutputToString(String base, String version) {
        String outputValue = restApi.getUrlOutputToString(base, version);
        /* Here you validate output OR extract values from output */
        System.out.println("\n\n Version URL output to String : \n\n" + outputValue);
    }


    public void addBookUsingGettersSetters(int bookId) {
        LibraryReferenceBooks libraryReferenceBooksPost = new LibraryReferenceBooks();
        libraryReferenceBooksPost.setId("3A");
        libraryReferenceBooksPost.setTitle("Automation using Java");
        libraryReferenceBooksPost.setAuthor("Ken");

        LibraryAuthorDetails libraryAuthorDetailsPost = new LibraryAuthorDetails();
        libraryAuthorDetailsPost.setEmail("Ken@gmail.com");
        libraryAuthorDetailsPost.setPhone("1928373645");
        libraryAuthorDetailsPost.setAddress("Australia");

        LibraryBookDetails libraryBookDetailsPost = new LibraryBookDetails();
        libraryBookDetailsPost.setId(bookId);
        libraryBookDetailsPost.setTitle("Automation");
        libraryBookDetailsPost.setAuthor("Ben chipp");
        libraryBookDetailsPost.setAuthordetails(new LibraryAuthorDetails[]{libraryAuthorDetailsPost, libraryAuthorDetailsPost});
        libraryBookDetailsPost.setReferencebooks(new LibraryReferenceBooks[]{libraryReferenceBooksPost, libraryReferenceBooksPost});

        LibraryBooks libraryBooksPost = new LibraryBooks();
        libraryBooksPost.setLibrary(new LibraryBookDetails[]{libraryBookDetailsPost});

        restApi.postOperation(bookId, libraryBookDetailsPost);
    }

    public void updateBook(Integer bookId) {
        LibraryReferenceBooks libraryReferenceBooksPost = new LibraryReferenceBooks();
        libraryReferenceBooksPost.setId("3B");
        libraryReferenceBooksPost.setTitle("Updated Automation using Java");
        libraryReferenceBooksPost.setAuthor("Ken");

        LibraryAuthorDetails libraryAuthorDetailsPost = new LibraryAuthorDetails();
        libraryAuthorDetailsPost.setEmail("Ken@gmail.com");
        libraryAuthorDetailsPost.setPhone("123456789");
        libraryAuthorDetailsPost.setAddress("United Kingdom");

        LibraryBookDetails libraryBookDetailsPost = new LibraryBookDetails();
        libraryBookDetailsPost.setId(bookId);
        libraryBookDetailsPost.setTitle("Automation in BDD");
        libraryBookDetailsPost.setAuthor("Mark");
        libraryBookDetailsPost.setAuthordetails(new LibraryAuthorDetails[]{libraryAuthorDetailsPost, libraryAuthorDetailsPost});
        libraryBookDetailsPost.setReferencebooks(new LibraryReferenceBooks[]{libraryReferenceBooksPost, libraryReferenceBooksPost});

        LibraryBooks libraryBooksPost = new LibraryBooks();
        libraryBooksPost.setLibrary(new LibraryBookDetails[]{libraryBookDetailsPost});

        restApi.updateOperation(bookId, libraryBookDetailsPost);
    }


    public void convertToValidJsonFile(String base) {
        ResponseEntity<String> urlOutputToString = restApi.getUrlOutputToString(base);
        String validJson = urlOutputToString.getBody();
        System.out.println("\n\n Response received before update " + validJson);

        if (urlOutputToString.getBody().startsWith("["))
            validJson = "{\"library\":" + validJson + "}";
        System.out.println("\n\n Response is now in a valid Json format " + validJson);
    }

    public void deleteBook(int bookId) {
        restApi.getDeleteResponse(bookId);
    }

    public void searchBookCountOnTitle(String base, String titleValue) {
        ResponseEntity<LibraryBooks> responseEntity = restApi.serilizeUrlOutputAsJsonobject(base);
        LibraryBookDetails[] library = responseEntity.getBody().getLibrary();
        System.out.println("Number of books with title " + titleValue + " = " + Arrays.stream(library).filter(books -> books.getTitle().equalsIgnoreCase(titleValue)).count());
    }

    public void searchBookMatchTitleAndAuthor(String base, String titleValue, String authorName) {
        ResponseEntity<LibraryBooks> responseEntity = restApi.serilizeUrlOutputAsJsonobject(base);
        LibraryBookDetails[] library = responseEntity.getBody().getLibrary();
        long count = Arrays.stream(library).filter(books -> books.getTitle().equalsIgnoreCase(titleValue) && books.getAuthor().equalsIgnoreCase(authorName)).count();
        System.out.println("Number of books with title and Author match : = " + count);
    }

    public void convertToJsonObjectUsingRestAssure(int id) throws IOException {
        String className = "LibraryBookDetails";
        LibraryBookDetails libraryBookDetails = restAssureApi.convertToJsonObjectRestAssure(LibraryBookDetails.class, "http://localhost:3000/library/" + id);
        System.out.println("\n\n Object to String (Rest Assure) : " + libraryBookDetails.toString());
    }
}