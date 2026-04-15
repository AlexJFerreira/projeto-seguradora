package br.com.alex.project.infrastructure.client;

import br.com.alex.project.infrastructure.client.dto.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "product-client", url = "${clients.product.url}")
public interface ProductClient {

    @GetMapping("/products/{id}")
    ProductResponse findById(@PathVariable UUID id);

}
