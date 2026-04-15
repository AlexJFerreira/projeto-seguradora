package br.com.alex.project.infrastructure.config;

import br.com.alex.project.core.usecase.factory.DefaultQuoteValidatorChainFactory;
import br.com.alex.project.core.usecase.factory.QuoteValidatorChainFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public QuoteValidatorChainFactory quoteValidatorChainFactory() {
        return new DefaultQuoteValidatorChainFactory();
    }
}
