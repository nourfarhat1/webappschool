package com.workshop.rewardservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "ecoschool.events";
    public static final String AI_REQUEST_QUEUE = "ai.predict.requests";
    public static final String AI_REQUEST_ROUTING_KEY = "ai.predict.request";

    @Bean
    public TopicExchange ecoschoolExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue aiPredictRequestQueue() {
        return new Queue(AI_REQUEST_QUEUE, true);
    }

    @Bean
    public Binding aiPredictRequestBinding(Queue aiPredictRequestQueue, TopicExchange ecoschoolExchange) {
        return BindingBuilder.bind(aiPredictRequestQueue)
                .to(ecoschoolExchange)
                .with(AI_REQUEST_ROUTING_KEY);
    }
}
