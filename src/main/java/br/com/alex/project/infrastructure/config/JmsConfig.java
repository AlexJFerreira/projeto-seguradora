package br.com.alex.project.infrastructure.config;

import jakarta.jms.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;
import org.springframework.jms.support.converter.SimpleMessageConverter;

@EnableJms
@Configuration
public class JmsConfig {

    public static final String QUEUE_INSURANCE_QUOTES = "queue.insurance.quotes";
    public static final String QUEUE_INSURANCE_POLICIES = "queue.insurance.policies";

    /**
     * Converter padrão usado pelos produtores e pelo listener de cotações.
     * Requer o header "_type" na mensagem para desserialização.
     */
    @Bean
    public MessageConverter jacksonJmsMessageConverter() {
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName("_type");
        return converter;
    }

    /**
     * Factory dedicada para a fila de apólices.
     * Usa SimpleMessageConverter (sem "_type"), compatível com mensagens
     * de sistemas externos que não incluem headers Spring/JMS.
     */
    @Bean
    public DefaultJmsListenerContainerFactory policiesContainerFactory(ConnectionFactory connectionFactory) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(new SimpleMessageConverter());
        return factory;
    }

}
