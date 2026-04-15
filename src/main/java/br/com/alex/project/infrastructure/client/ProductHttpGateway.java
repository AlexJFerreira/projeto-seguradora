package br.com.alex.project.infrastructure.client;

import br.com.alex.project.infrastructure.client.dto.ProductResponse;
import br.com.alex.project.core.usecase.gateway.ProductGateway;
import br.com.alex.project.core.domain.Product;
import feign.FeignException;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class ProductHttpGateway implements ProductGateway {

    private static final Logger log = LoggerFactory.getLogger(ProductHttpGateway.class);

    private final ProductClient productClient;

    public ProductHttpGateway(ProductClient productClient) {
        this.productClient = productClient;
    }

    @Retry(name = "product-client")
    @Cacheable("products")
    @Override
    public Optional<Product> findById(UUID productId) {
        log.info("Fetching product from external service: productId={}", productId);
        try {
            return Optional.of(toDomain(productClient.findById(productId)));
        } catch (FeignException.NotFound e) {
            log.warn("Product not found in external service: productId={}", productId);
            return Optional.empty();
        }
    }

    private Product toDomain(ProductResponse response) {
        return new Product(
                response.id(),
                response.name(),
                response.createdAt(),
                response.active(),
                response.offers()
        );
    }

}
