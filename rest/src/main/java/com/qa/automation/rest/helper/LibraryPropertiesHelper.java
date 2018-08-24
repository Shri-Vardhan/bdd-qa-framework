package com.qa.automation.rest.helper;

import com.qa.automation.rest.properties.LibraryApiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LibraryPropertiesHelper {

    private final LibraryApiProperties libraryApiProperties;

    @Autowired
    public LibraryPropertiesHelper(LibraryApiProperties libraryApiProperties) {
        this.libraryApiProperties = libraryApiProperties;
    }

    public String getPropertyValue(String topicType) {
        switch (topicType) {
            case "protocol":
                return libraryApiProperties.getProtocol();
            case "host":
                return libraryApiProperties.getHost();
            case "port":
                return String.valueOf(libraryApiProperties.getPort());
            case "base":
                return libraryApiProperties.getBase();
            default:
                return "null";
        }
    }
}
