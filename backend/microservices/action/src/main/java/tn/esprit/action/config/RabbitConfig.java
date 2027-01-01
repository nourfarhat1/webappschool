package tn.esprit.action.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "ecoschool.events";
    public static final String ACTION_CREATED_KEY = "action.created";

    @Bean
    public TopicExchange ecoschoolExchange() {
        return new TopicExchange(EXCHANGE);
    }
}