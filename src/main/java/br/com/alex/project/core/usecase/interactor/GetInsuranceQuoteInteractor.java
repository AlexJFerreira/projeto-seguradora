package br.com.alex.project.core.usecase.interactor;

import br.com.alex.project.core.usecase.gateway.FindInsuranceQuoteGateway;
import br.com.alex.project.core.domain.InsuranceQuoteResult;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetInsuranceQuoteInteractor implements GetInsuranceQuoteUseCase {

    private final FindInsuranceQuoteGateway findInsuranceQuoteGateway;

    public GetInsuranceQuoteInteractor(FindInsuranceQuoteGateway findInsuranceQuoteGateway) {
        this.findInsuranceQuoteGateway = findInsuranceQuoteGateway;
    }

    @Override
    public Optional<InsuranceQuoteResult> execute(Long id) {
        return findInsuranceQuoteGateway.findById(id);
    }

}
