package tn.esprit.action;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.esprit.action.config.RabbitConfig;

@Service
public class ActionEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public ActionEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishActionCreated(String message) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE,
                RabbitConfig.ACTION_CREATED_KEY,
                message);
        System.out.println("[ACTION] Published action.created: " + message);
    }
}