package com.stockengine.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockengine.backend.model.TradeOrder;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private final ObjectMapper objectMapper;
    private final MatchingEngineService matchingEngine;

    // Inject the new Matching Engine Service
    public KafkaConsumerService(MatchingEngineService matchingEngine) {
        this.objectMapper = new ObjectMapper();
        this.matchingEngine = matchingEngine;
    }

    @KafkaListener(topics = "stock-orders", groupId = "matching-engine-group")
    public void consumeOrder(String orderJson) {
        try {
            TradeOrder order = objectMapper.readValue(orderJson, TradeOrder.class);
            System.out.println("\n📥 CONSUMER PULLED FROM KAFKA -> ID: " + order.orderId() + " | Type: " + order.orderType());
            
            // Pass the order directly to the Matching Engine!
            matchingEngine.processOrder(order);
            
        } catch (JsonProcessingException e) {
            System.err.println("Failed to parse incoming order: " + e.getMessage());
        }
    }
}