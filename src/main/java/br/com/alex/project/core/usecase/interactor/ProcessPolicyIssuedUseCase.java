package br.com.alex.project.core.usecase.interactor;

import br.com.alex.project.core.domain.PolicyIssuedEvent;

public interface ProcessPolicyIssuedUseCase {

    void execute(PolicyIssuedEvent event);

}
