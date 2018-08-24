package com.qa.automation.rest.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "library.api")
@Data
public class LibraryApiProperties {
    String protocol;
    String host;
    int port;
    String base;
    String version;
}