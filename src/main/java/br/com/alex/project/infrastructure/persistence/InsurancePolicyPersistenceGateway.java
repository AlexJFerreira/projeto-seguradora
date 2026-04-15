package br.com.alex.project.infrastructure.persistence;

import br.com.alex.project.core.usecase.gateway.UpdateInsurancePolicyGateway;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class InsurancePolicyPersistenceGateway implements UpdateInsurancePolicyGateway {

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final InsuranceQuoteRepository repository;

    public InsurancePolicyPersistenceGateway(InsuranceQuoteRepository repository) {
        this.repository = repository;
    }

    @Override
    public void update(Long quoteId, String policyId, LocalDateTime issuedAt) {
        repository.updatePolicyFields(quoteId, policyId,
                issuedAt.format(DATETIME_FORMATTER),
                LocalDateTime.now().format(DATETIME_FORMATTER));
    }

}
