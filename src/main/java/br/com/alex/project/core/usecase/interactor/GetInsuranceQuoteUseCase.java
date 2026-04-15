package br.com.alex.project.core.usecase.interactor;

import br.com.alex.project.core.domain.InsuranceQuoteResult;

import java.util.Optional;

public interface GetInsuranceQuoteUseCase {

    Optional<InsuranceQuoteResult> execute(Long id);

}
