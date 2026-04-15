package br.com.alex.project.core.usecase.interactor;

import br.com.alex.project.core.usecase.factory.QuoteValidatorChainFactory;
import br.com.alex.project.core.usecase.gateway.InsuranceQuoteEventGateway;
import br.com.alex.project.core.usecase.gateway.OfferGateway;
import br.com.alex.project.core.usecase.gateway.ProductGateway;
import br.com.alex.project.core.usecase.gateway.SaveInsuranceQuoteGateway;
import br.com.alex.project.core.domain.InsuranceQuote;
import br.com.alex.project.core.domain.InsuranceQuoteEvent;
import br.com.alex.project.core.domain.Offer;
import br.com.alex.project.core.domain.Product;
import br.com.alex.project.core.domain.exception.QuoteValidationException;
import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CreateInsuranceQuoteInteractor implements CreateInsuranceQuoteUseCase {

    private static final Logger log = LoggerFactory.getLogger(CreateInsuranceQuoteInteractor.class);

    private final ProductGateway productGateway;
    private final OfferGateway offerGateway;
    private final SaveInsuranceQuoteGateway saveInsuranceQuoteGateway;
    private final InsuranceQuoteEventGateway eventGateway;
    private final QuoteValidatorChainFactory chainFactory;

    public CreateInsuranceQuoteInteractor(ProductGateway productGateway,
                                          OfferGateway offerGateway,
                                          SaveInsuranceQuoteGateway saveInsuranceQuoteGateway,
                                          InsuranceQuoteEventGateway eventGateway,
                                          QuoteValidatorChainFactory chainFactory) {
        this.productGateway = productGateway;
        this.offerGateway = offerGateway;
        this.saveInsuranceQuoteGateway = saveInsuranceQuoteGateway;
        this.eventGateway = eventGateway;
        this.chainFactory = chainFactory;
    }

    @Override
    public void execute(InsuranceQuote quote) {

        final Product product = productGateway.findById(quote.productId())
                .orElseThrow(() -> new QuoteValidationException("Product not found: " + quote.productId()));

        final Offer offer = offerGateway.findById(quote.offerId())
                .orElseThrow(() -> new QuoteValidationException("Offer not found: " + quote.offerId()));

        final QuoteValidationContext context = new QuoteValidationContext(quote, product, offer);
        chainFactory.build().validate(context);

        log.info("Valid quote: product={}, offer={}", quote.productId(), quote.offerId());

        final Long id = saveInsuranceQuoteGateway.save(quote);

        eventGateway.publish(toEvent(id, quote));
    }

    private InsuranceQuoteEvent toEvent(Long id, InsuranceQuote quote) {
        return new InsuranceQuoteEvent(
                id,
                quote.productId().toString(),
                quote.offerId().toString(),
                quote.category(),
                quote.totalMonthlyPremiumAmount(),
                quote.totalCoverageAmount(),
                quote.coverages(),
                quote.assistances()
        );
    }

}
