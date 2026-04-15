package br.com.alex.project.core.usecase.gateway;

import java.time.LocalDateTime;

public interface UpdateInsurancePolicyGateway {

    void update(Long quoteId, String policyId, LocalDateTime issuedAt);

}
