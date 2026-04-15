package br.com.alex.project.core.usecase.gateway;

import br.com.alex.project.core.domain.Product;

import java.util.Optional;
import java.util.UUID;

public interface ProductGateway {

    Optional<Product> findById(UUID productId);

}
