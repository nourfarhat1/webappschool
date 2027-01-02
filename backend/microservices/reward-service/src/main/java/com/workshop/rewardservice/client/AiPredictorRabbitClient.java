package com.workshop.rewardservice.client;

import com.workshop.rewardservice.config.RabbitConfig;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class AiPredictorRabbitClient {

    private final RabbitTemplate rabbitTemplate;

    public AiPredictorRabbitClient(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendHello(String message) {
        Message requestMessage = MessageBuilder.withBody(message.getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_TEXT_PLAIN)
                .build();
        rabbitTemplate.send(RabbitConfig.EXCHANGE, RabbitConfig.AI_REQUEST_ROUTING_KEY, requestMessage);
    }
}
