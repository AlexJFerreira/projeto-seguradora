package br.com.alex.project.infrastructure.client;

import br.com.alex.project.core.domain.Product;
import br.com.alex.project.util.TestFixtures;
import feign.FeignException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductHttpGateway")
class ProductHttpGatewayTest {

    @Mock
    private ProductClient productClient;

    @InjectMocks
    private ProductHttpGateway gateway;

    @Test
    void givenExistingProduct_whenFindById_thenReturnsProduct() {
        when(productClient.findById(TestFixtures.PRODUCT_ID)).thenReturn(TestFixtures.productResponse());

        Optional<Product> result = gateway.findById(TestFixtures.PRODUCT_ID);

        assertTrue(result.isPresent());
        Product product = result.get();
        assertEquals(TestFixtures.PRODUCT_ID, product.id());
        assertEquals("Seguro de Vida", product.name());
        assertTrue(product.active());
        assertEquals(List.of(TestFixtures.OFFER_ID), product.offers());
        assertEquals(TestFixtures.productResponse().createdAt(), product.createdAt());
    }

    @Test
    void givenNonExistingId_whenFindById_thenReturnsEmpty() {
        when(productClient.findById(any())).thenThrow(mock(FeignException.NotFound.class));

        Optional<Product> result = gateway.findById(TestFixtures.PRODUCT_ID);

        assertTrue(result.isEmpty());
    }

}
