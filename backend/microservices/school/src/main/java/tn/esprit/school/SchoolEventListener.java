package tn.esprit.school;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.school.config.RabbitConfig;

@Service
public class SchoolEventListener {

    @RabbitListener(queues = RabbitConfig.SCHOOL_QUEUE)
    public void onActionCreated(String message) {
        System.out.println("[SCHOOL] Updating school stats for action: " + message);
    }
}