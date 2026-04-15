package br.com.alex.project.infrastructure.client;

import br.com.alex.project.infrastructure.client.dto.OfferResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "offer-client", url = "${clients.offer.url}")
public interface OfferClient {

    @GetMapping("/offers/{id}")
    OfferResponse findById(@PathVariable UUID id);

}
