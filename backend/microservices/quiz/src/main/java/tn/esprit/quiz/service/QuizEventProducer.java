package tn.esprit.quiz.service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.esprit.quiz.config.RabbitConfig;

@Service
public class QuizEventProducer {
    private final RabbitTemplate rabbitTemplate;

    public QuizEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishQuizCompleted(String message) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY_QUIZ, message);
        System.out.println("[QUIZ] Sent RabbitMQ event: " + message);
    }
}
