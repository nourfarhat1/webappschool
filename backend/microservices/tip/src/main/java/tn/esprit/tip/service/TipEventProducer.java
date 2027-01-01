package tn.esprit.tip.service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.esprit.tip.config.RabbitConfig;

@Service
public class TipEventProducer {
    private final RabbitTemplate rabbitTemplate;

    public TipEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishTipCreated(String message) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY_TIP, message);
        System.out.println("[TIP] Sent RabbitMQ event: " + message);
    }
}
