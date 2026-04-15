package br.com.alex.project.infrastructure.persistence;

import br.com.alex.project.infrastructure.persistence.document.CustomerDocument;
import br.com.alex.project.infrastructure.persistence.document.InsuranceQuoteDocument;
import br.com.alex.project.core.usecase.gateway.FindInsuranceQuoteGateway;
import br.com.alex.project.core.usecase.gateway.SaveInsuranceQuoteGateway;
import br.com.alex.project.core.domain.Customer;
import br.com.alex.project.core.domain.InsuranceQuote;
import br.com.alex.project.core.domain.InsuranceQuoteResult;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class InsuranceQuotePersistenceGateway implements SaveInsuranceQuoteGateway, FindInsuranceQuoteGateway {

    private final InsuranceQuoteRepository repository;
    private final SequenceGeneratorService sequenceGenerator;

    public InsuranceQuotePersistenceGateway(InsuranceQuoteRepository repository,
                                            SequenceGeneratorService sequenceGenerator) {
        this.repository = repository;
        this.sequenceGenerator = sequenceGenerator;
    }

    @Override
    public Long save(InsuranceQuote quote) {
        long id = sequenceGenerator.nextSequence("quotes");
        repository.save(toDocument(id, quote));
        return id;
    }

    @Override
    public Optional<InsuranceQuoteResult> findById(Long id) {
        return repository.findById(id).map(this::toResult);
    }

    private InsuranceQuoteDocument toDocument(long id, InsuranceQuote quote) {
        CustomerDocument customer = new CustomerDocument(
                quote.customer().documentNumber(),
                quote.customer().name(),
                quote.customer().type(),
                quote.customer().gender(),
                quote.customer().dateOfBirth(),
                quote.customer().email(),
                quote.customer().phoneNumber()
        );
        return new InsuranceQuoteDocument(
                id,
                quote.productId().toString(),
                quote.offerId().toString(),
                quote.category(),
                quote.totalMonthlyPremiumAmount(),
                quote.totalCoverageAmount(),
                quote.coverages(),
                quote.assistances(),
                customer,
                null,
                null,
                null,
                null
        );
    }

    private InsuranceQuoteResult toResult(InsuranceQuoteDocument doc) {
        Customer customer = new Customer(
                doc.customer().documentNumber(),
                doc.customer().name(),
                doc.customer().type(),
                doc.customer().gender(),
                doc.customer().dateOfBirth(),
                doc.customer().email(),
                doc.customer().phoneNumber()
        );
        return new InsuranceQuoteResult(
                doc.id(),
                doc.productId(),
                doc.offerId(),
                doc.category(),
                doc.totalMonthlyPremiumAmount(),
                doc.totalCoverageAmount(),
                doc.coverages(),
                doc.assistances(),
                customer,
                doc.insurancePolicyId(),
                doc.issuedAt(),
                doc.createdAt(),
                doc.updatedAt()
        );
    }

}
