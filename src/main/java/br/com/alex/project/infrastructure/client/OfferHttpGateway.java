package br.com.alex.project.infrastructure.client;

import br.com.alex.project.infrastructure.client.dto.OfferResponse;
import br.com.alex.project.core.usecase.gateway.OfferGateway;
import br.com.alex.project.core.domain.MonthlyPremiumAmount;
import br.com.alex.project.core.domain.Offer;
import feign.FeignException;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class OfferHttpGateway implements OfferGateway {

    private static final Logger log = LoggerFactory.getLogger(OfferHttpGateway.class);

    private final OfferClient offerClient;

    public OfferHttpGateway(OfferClient offerClient) {
        this.offerClient = offerClient;
    }

    @Retry(name = "offer-client")
    @Cacheable("offers")
    @Override
    public Optional<Offer> findById(UUID offerId) {
        log.info("Fetching offer from external service: offerId={}", offerId);
        try {
            return Optional.of(toDomain(offerClient.findById(offerId)));
        } catch (FeignException.NotFound e) {
            log.warn("Offer not found in external service: offerId={}", offerId);
            return Optional.empty();
        }
    }

    private Offer toDomain(OfferResponse response) {
        MonthlyPremiumAmount monthlyPremiumAmount = new MonthlyPremiumAmount(
                response.monthlyPremiumAmount().maxAmount(),
                response.monthlyPremiumAmount().minAmount(),
                response.monthlyPremiumAmount().suggestedAmount()
        );
        return new Offer(
                response.id(),
                response.productId(),
                response.name(),
                response.createdAt(),
                response.active(),
                response.coverages(),
                response.assistances(),
                monthlyPremiumAmount
        );
    }

}
