package tn.esprit.school;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class TipEventListener {

    @RabbitListener(queues = "school.tips.queue")
    public void onTipCreated(String message) {
        System.out.println("[SCHOOL] Received tip event: " + message);
    }
}
