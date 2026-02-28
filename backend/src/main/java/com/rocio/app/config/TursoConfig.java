package com.rocio.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
public class TursoConfig {

    @Value("${turso.url}")
    private String tursoUrl;

    @Value("${turso.auth-token}")
    private String authToken;

    @Bean
    public RestClient tursoRestClient() {
        // Turso acepta libsql:// o https://. La HTTP API requiere siempre https://
        String httpUrl = tursoUrl.replace("libsql://", "https://");
        return RestClient.builder()
                .baseUrl(httpUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + authToken)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    public String tursoUrl() {
        return tursoUrl;
    }
}
