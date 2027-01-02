package tn.esprit.school.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "ecoschool.events";
    public static final String SCHOOL_QUEUE = "school.actions.queue";

    @Bean
    public TopicExchange ecoschoolExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue schoolQueue() {
        return new Queue(SCHOOL_QUEUE, true);
    }

    @Bean
    public Binding schoolActionBinding(Queue schoolQueue, TopicExchange ecoschoolExchange) {
        return BindingBuilder.bind(schoolQueue).to(ecoschoolExchange).with("action.created");
    }

    @Bean
    public Queue schoolTipQueue() {
        return new Queue("school.tips.queue", true);
    }

    @Bean
    public Binding schoolTipBinding(Queue schoolTipQueue, TopicExchange ecoschoolExchange) {
        return BindingBuilder.bind(schoolTipQueue).to(ecoschoolExchange).with("tip.created");
    }
}
