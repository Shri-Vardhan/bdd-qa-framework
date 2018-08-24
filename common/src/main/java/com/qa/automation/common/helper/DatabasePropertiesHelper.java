package com.qa.automation.common.helper;


import com.qa.automation.common.properties.SqlServerProperties;
import com.qa.automation.common.properties.OracleServerProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
@Component
@Slf4j

public class DatabasePropertiesHelper {
    private final SqlServerProperties sqlServerProperties;
    private final OracleServerProperties oracleServerProperties;

    public DatabasePropertiesHelper(SqlServerProperties sqlServerProperties, OracleServerProperties oracleServerProperties) {
        this.sqlServerProperties = sqlServerProperties;
        this.oracleServerProperties = oracleServerProperties;
    }

    public void connectToDB ( String connectionType ) {
        if(connectionType.equalsIgnoreCase("Sqlserver"))
             log.info ( "\n Connecting to Cassandra using host {} and port {}", sqlServerProperties.getHosts (), sqlServerProperties.getPort () );
        else
            log.info ( "\n Connecting to ES using host {} and port {}", oracleServerProperties.getHosts (), oracleServerProperties.getPort () );
    }
}