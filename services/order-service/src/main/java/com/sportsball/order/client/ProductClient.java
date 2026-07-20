package com.sportsball.order.client;

import com.sportsball.order.exception.ProductNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Synchronous REST client to product-service, used at order-creation time
 * to validate that products exist and to snapshot their current price.
 * This call is automatically instrumented (metrics + a child trace span)
 * by Spring Boot's Observation support once micrometer-tracing is on the
 * classpath, so it shows up as part of the same distributed trace as the
 * incoming HTTP request.
 */
@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(@Value("${services.product-service.url}") String productServiceUrl) {
        this.restClient = RestClient.builder().baseUrl(productServiceUrl).build();
    }

    public ProductDto getProduct(Long productId) {
        try {
            return restClient.get()
                    .uri("/api/products/{id}", productId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        throw new ProductNotFoundException(productId);
                    })
                    .body(ProductDto.class);
        } catch (ProductNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new ProductNotFoundException(productId);
        }
    }
}
