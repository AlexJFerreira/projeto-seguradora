package br.com.alex.project.core.usecase.gateway;

import br.com.alex.project.core.domain.Offer;

import java.util.Optional;
import java.util.UUID;

public interface OfferGateway {

    Optional<Offer> findById(UUID offerId);

}
