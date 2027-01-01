package tn.esprit.quiz.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "ecoschool.events";
    public static final String ROUTING_KEY_QUIZ = "quiz.completed";

    @Bean
    public TopicExchange ecoschoolExchange() {
        return new TopicExchange(EXCHANGE);
    }
}
