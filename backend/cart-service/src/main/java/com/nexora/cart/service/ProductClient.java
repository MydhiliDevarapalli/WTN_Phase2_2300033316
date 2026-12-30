package com.nexora.cart.service;

import com.nexora.cart.dto.ProductSnapshot;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class ProductClient {
    private final RestClient client;

    public ProductClient(RestClient productRestClient) { this.client = productRestClient; }

    public ProductSnapshot getProduct(Long productId) {
        try {
            ProductSnapshot product = client.get().uri("/products/{id}", productId).retrieve().body(ProductSnapshot.class);
            if (product == null) throw new ProductServiceUnavailableException();
            return product;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) throw new ProductUnavailableException(productId);
            throw new ProductServiceUnavailableException();
        } catch (RestClientException exception) {
            throw new ProductServiceUnavailableException();
        }
    }
}
