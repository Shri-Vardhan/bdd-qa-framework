package com.qa.automation.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qa.automation.common.properties.SeleniumProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;


import java.io.IOException;
import java.util.Random;

@Configuration
@ComponentScan({"com.qa.automation.common"})
@EnableConfigurationProperties({SeleniumProperties.class})
@Slf4j
public class CommonConfig {
    // Janus config is handled by GraphConfig class which already has @Value annotations and so reads properties directly
    private final SeleniumProperties seleniumProperties;

    @Autowired
    public CommonConfig ( SeleniumProperties seleniumProperties) {
        this.seleniumProperties = seleniumProperties;
    }

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() throws IOException {
        String env = System.getProperty("env", "local");
        log.info("===== Using profile {} =====", env);
        PropertySourcesPlaceholderConfigurer configurer = new PropertySourcesPlaceholderConfigurer();
        MutablePropertySources propertySources = new MutablePropertySources();

        YamlPropertySourceLoader sourceLoader = new YamlPropertySourceLoader();
        PropertySource<?> commonProperties = sourceLoader.load("commonProperties", new ClassPathResource("application.yml"), env);
        propertySources.addLast(commonProperties);

        PathMatchingResourcePatternResolver pathMatchingResourcePatternResolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = pathMatchingResourcePatternResolver.getResources("classpath*:*-application.yml");
        for (Resource resource : resources) {
            String propertySourceName = resource.getURI().toString();
            PropertySource<?> propertiesProfile = sourceLoader.load(propertySourceName + "Profile", resource, env);
            PropertySource<?> propertiesDefault = sourceLoader.load(propertySourceName + "Default", resource, null);
            propertySources.addBefore("commonProperties", propertiesProfile);
            propertySources.addAfter(propertySourceName + "Profile", propertiesDefault);
        }

        configurer.setPropertySources(propertySources);
        return configurer;
    }

    @Bean
    public ObjectMapper mapper () {
        return new ObjectMapper ();
    }
}
