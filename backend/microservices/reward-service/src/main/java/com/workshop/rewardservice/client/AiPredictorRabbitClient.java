package com.workshop.rewardservice.client;

import com.workshop.rewardservice.config.RabbitConfig;
import com.workshop.rewardservice.dto.PredictionRequest;
import com.workshop.rewardservice.dto.PredictionResponse;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
public class AiPredictorRabbitClient {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public AiPredictorRabbitClient(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public Optional<PredictionResponse> predict(PredictionRequest request) {
        byte[] payload = objectMapper.writeValueAsBytes(request);
        Message requestMessage = MessageBuilder.withBody(payload)
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .build();

        Message reply = rabbitTemplate.sendAndReceive(
                RabbitConfig.EXCHANGE,
                RabbitConfig.AI_REQUEST_ROUTING_KEY,
                requestMessage
        );

        if (reply == null) {
            return Optional.empty();
        }

        String body = new String(reply.getBody(), StandardCharsets.UTF_8);
        JsonNode node = objectMapper.readTree(body);
        if (node.hasNonNull("error")) {
            throw new IllegalStateException("AI predictor error: " + node.get("error").asString());
        }

        return Optional.of(objectMapper.readValue(reply.getBody(), PredictionResponse.class));
    }
}
