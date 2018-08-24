package com.qa.automation.rest.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LibraryAuthorDetails {

    private String email;
    private String phone;
    private String address;
}
