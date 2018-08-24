package com.qa.automation.common.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "Selenium")
@Data
public class SeleniumProperties {
    private String browser;
    private Boolean UIAutomation;
    private String driveType;
    private String url;
}
