package com.qa.automation.rest.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class LibraryBook {
    private String[] locations;
    private String name;

    private String[] bookId;
    //@JsonProperty("printed-date")
    private String printedDate;
}