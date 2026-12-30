package com.nexora.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class StripeClientConfig {
    @Bean RestClient stripeClient() { return RestClient.builder().baseUrl("https://api.stripe.com/v1").build(); }
    @Bean RestClient orderClient(@Value("${services.order.base-url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }
}
