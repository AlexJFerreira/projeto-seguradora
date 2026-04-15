package br.com.alex.project.integration;

import br.com.alex.project.infrastructure.config.JmsConfig;
import br.com.alex.project.infrastructure.persistence.InsuranceQuoteRepository;
import br.com.alex.project.util.TestFixtures;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.core.JmsTemplate;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@DisplayName("Insurance Policy JMS Messaging Integration Tests")
class InsurancePolicyMessagingIntegrationIT extends AbstractIntegrationIT {

    @Autowired
    InsuranceQuoteRepository quoteRepository;

    @Autowired
    JmsTemplate jmsTemplate;

    @Autowired
    ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        quoteRepository.deleteAll();
    }

    @Test
    @DisplayName("PolicyIssued message - valid payload updates quote with policyId and issuedAt")
    void givenValidPayload_whenPolicyIssuedReceived_thenUpdatesQuoteInDatabase() throws Exception {
        quoteRepository.save(TestFixtures.quoteDocument());
        var event = TestFixtures.policyIssuedEvent();
        String json = objectMapper.writeValueAsString(event);

        jmsTemplate.send(JmsConfig.QUEUE_INSURANCE_POLICIES,
                session -> session.createTextMessage(json));

        await()
                .atMost(5, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    var doc = quoteRepository.findById(TestFixtures.QUOTE_ID);
                    assertThat(doc).isPresent();
                    assertThat(doc.get().insurancePolicyId()).isEqualTo(event.policyId());
                    assertThat(doc.get().issuedAt()).isNotNull();
                });
    }

    @Test
    @DisplayName("PolicyIssued message - invalid JSON is discarded and database remains unchanged")
    void givenInvalidJson_whenPolicyIssuedReceived_thenDatabaseIsNotUpdated() {
        quoteRepository.save(TestFixtures.quoteDocument());

        jmsTemplate.send(JmsConfig.QUEUE_INSURANCE_POLICIES,
                session -> session.createTextMessage("{ not valid json }"));

        await()
                .pollDelay(1, TimeUnit.SECONDS)
                .atMost(5, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    var doc = quoteRepository.findById(TestFixtures.QUOTE_ID);
                    assertThat(doc).isPresent();
                    assertThat(doc.get().insurancePolicyId()).isNull();
                    assertThat(doc.get().issuedAt()).isNull();
                });
    }
}
