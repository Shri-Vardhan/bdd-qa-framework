package com.qa.automation.rest.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LibraryBookDetails {

    private int id;
    private String title;
    private String author;
    private LibraryAuthorDetails[] authordetails;
    private LibraryReferenceBooks[] referencebooks;


}
