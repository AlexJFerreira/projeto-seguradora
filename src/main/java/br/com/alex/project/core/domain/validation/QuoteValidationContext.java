package br.com.alex.project.core.domain.validation;

import br.com.alex.project.core.domain.InsuranceQuote;
import br.com.alex.project.core.domain.Offer;
import br.com.alex.project.core.domain.Product;

public record QuoteValidationContext(
        InsuranceQuote quote,
        Product product,
        Offer offer
) {}
