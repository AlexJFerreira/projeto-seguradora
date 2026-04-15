package br.com.alex.project.core.usecase.gateway;

import br.com.alex.project.core.domain.InsuranceQuoteResult;

import java.util.Optional;

public interface FindInsuranceQuoteGateway {

    Optional<InsuranceQuoteResult> findById(Long id);

}
