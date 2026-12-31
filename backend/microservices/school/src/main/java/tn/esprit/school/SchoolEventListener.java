package tn.esprit.school;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.school.RabbitMQConfig;

@Service
public class ActionEventListener {

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void handleActionCreated(String actionName) {
        System.out.println(">>> [RabbitMQ] School Service received eco-action: " + actionName);
    }
}