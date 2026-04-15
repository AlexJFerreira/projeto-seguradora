package br.com.alex.project.infrastructure.persistence;

import br.com.alex.project.infrastructure.persistence.document.InsuranceQuoteDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;

@Repository
public interface InsuranceQuoteRepository extends MongoRepository<InsuranceQuoteDocument, Long> {

    @Query("{ '_id': ?0 }")
    @Update("{ '$set': { 'insurancePolicyId': ?1, 'issuedAt': ?2, 'updatedAt': ?3 } }")
    void updatePolicyFields(Long quoteId, String policyId, String issuedAt, String updatedAt);

}
