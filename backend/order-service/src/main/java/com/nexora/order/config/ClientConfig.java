package com.nexora.order.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientConfig {
    @Bean RestClient cartClient(@Value("${services.cart.base-url}") String baseUrl) { return client(baseUrl); }
    @Bean RestClient inventoryClient(@Value("${services.inventory.base-url}") String baseUrl) { return client(baseUrl); }
    @Bean RestClient authClient(@Value("${services.auth.base-url}") String baseUrl) { return client(baseUrl); }
    private RestClient client(String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2)); factory.setReadTimeout(Duration.ofSeconds(6));
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }
}
