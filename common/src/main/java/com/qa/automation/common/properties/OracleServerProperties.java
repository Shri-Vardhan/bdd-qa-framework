package com.qa.automation.common.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "Oracle")
@Data
public class OracleServerProperties {
    private String[] hosts;
    private int port;
}
