package com.qa.automation.common.api;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import static org.springframework.util.StringUtils.isEmpty;


@Slf4j
public abstract class Api {

    public enum Protocol {
        HTTP,
        HTTPS;

        @Override
        public String toString() {
            return super.toString().toLowerCase();
        }
    }

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public Api(Protocol protocol, String hostname, int port, String apiVersion, String apiBase) {
        if (isEmpty(protocol)) {
            throw new IllegalArgumentException("'protocol' must not be null");
        }
        if (isEmpty(hostname)) {
            throw new IllegalArgumentException("'hostname' must not be null");
        }

        this.baseUrl = protocol.toString() + "://" + hostname + ":" + port ;
        this.restTemplate = new RestTemplate();
    }

    protected <T> ResponseEntity<T> get(String url, HttpHeaders headers, Class<T> responseType) {
        HttpEntity<String> entity = new HttpEntity<>("", headers);
        return restTemplate.exchange(url, HttpMethod.GET, entity, responseType);
    }

    protected <T> ResponseEntity<T> get(String url, HttpHeaders headers, ParameterizedTypeReference<T> responseType) {
        HttpEntity<String> entity = new HttpEntity<>("", headers);
        return restTemplate.exchange(url, HttpMethod.GET, entity, responseType);
    }

    protected <T> ResponseEntity<T> post(String url, HttpHeaders headers, Class<T> responseType) {
        HttpEntity<Object> entity = new HttpEntity<>(headers);
        return restTemplate.exchange(url, HttpMethod.POST, entity, responseType);
    }

    protected <T> ResponseEntity<T> post(String url, HttpHeaders headers, Object request, Class<T> responseType) {
        HttpEntity<Object> entity = new HttpEntity<>(request, headers);
        return restTemplate.exchange(url, HttpMethod.POST, entity, responseType);
    }

    protected <T> ResponseEntity<T> put(String url, HttpHeaders headers, Object request, Class<T> responseType) {
        HttpEntity<Object> entity = new HttpEntity<>(request, headers);
        return restTemplate.exchange(url, HttpMethod.PUT, entity, responseType);
    }

    protected <T> ResponseEntity<T> delete(String url, HttpHeaders headers, Class<T> responseType) {
        HttpEntity<Object> entity = new HttpEntity<>(headers);
        return restTemplate.exchange(url, HttpMethod.DELETE, entity, responseType);
    }

    protected HttpHeaders requestHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        return headers;
    }

    protected String getBaseUrl() {
        return baseUrl;
    }

}
