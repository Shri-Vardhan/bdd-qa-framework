package com.qa.automation.common.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "Sqlserver")
@Data
public class SqlServerProperties {
    private String[] hosts;
    private int port;
}
