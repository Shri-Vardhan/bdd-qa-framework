package com.qa.automation.rest.spring;

import com.qa.automation.common.CommonConfig;
import com.qa.automation.rest.properties.LibraryApiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Slf4j
@Configuration
@ComponentScan("com.qa.automation.rest")
@Import(CommonConfig.class)
@EnableConfigurationProperties(LibraryApiProperties.class)

public class PformIngestConfig {

    private final LibraryApiProperties libraryApiProperties;

    @Autowired
    public PformIngestConfig(LibraryApiProperties libraryApiProperties) {
        this.libraryApiProperties = libraryApiProperties;
    }


}
