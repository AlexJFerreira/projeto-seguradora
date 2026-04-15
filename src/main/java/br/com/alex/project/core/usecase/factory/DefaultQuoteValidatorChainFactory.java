package br.com.alex.project.core.usecase.factory;

import br.com.alex.project.core.domain.validation.QuoteValidator;
import br.com.alex.project.core.domain.validation.validators.AssistancesValidator;
import br.com.alex.project.core.domain.validation.validators.CoveragesValidator;
import br.com.alex.project.core.domain.validation.validators.MonthlyPremiumValidator;
import br.com.alex.project.core.domain.validation.validators.OfferActiveValidator;
import br.com.alex.project.core.domain.validation.validators.OfferBelongsToProductValidator;
import br.com.alex.project.core.domain.validation.validators.ProductActiveValidator;
import br.com.alex.project.core.domain.validation.validators.TotalCoverageAmountValidator;

public class DefaultQuoteValidatorChainFactory implements QuoteValidatorChainFactory {

    @Override
    public QuoteValidator build() {
        final QuoteValidator productActive = new ProductActiveValidator();
        final QuoteValidator offerActive = new OfferActiveValidator();
        final QuoteValidator offerBelongsToProduct = new OfferBelongsToProductValidator();
        final QuoteValidator coverages = new CoveragesValidator();
        final QuoteValidator assistances = new AssistancesValidator();
        final QuoteValidator monthlyPremium = new MonthlyPremiumValidator();
        final QuoteValidator totalCoverageAmount = new TotalCoverageAmountValidator();

        productActive
                .linkWith(offerActive)
                .linkWith(offerBelongsToProduct)
                .linkWith(coverages)
                .linkWith(assistances)
                .linkWith(monthlyPremium)
                .linkWith(totalCoverageAmount);

        return productActive;
    }
}
