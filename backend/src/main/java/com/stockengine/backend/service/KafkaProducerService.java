package com.stockengine.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockengine.backend.model.TradeOrder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    // We use <String, String> because we configured StringSerializer in
    // application.yml
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private static final String TOPIC = "stock-orders";

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = new ObjectMapper(); // <-- FIX: Instantiate it directly here!
    }

    public void sendOrder(TradeOrder order) {
        try {
            // 1. Convert the Java object to a JSON string
            String orderJson = objectMapper.writeValueAsString(order);

            // 2. THE MOST IMPORTANT LINE OF CODE:
            // By passing order.ticker() as the KEY, Kafka automatically routes
            // all orders for this specific stock to the exact same partition!
            kafkaTemplate.send(TOPIC, order.ticker(), orderJson);

            System.out.println("✅ Published to Kafka -> Key: " + order.ticker() + " | Value: " + orderJson);

        } catch (JsonProcessingException e) {
            System.err.println("Failed to convert order to JSON: " + e.getMessage());
        }
    }
}