package com.stockengine.backend.controller;

import com.stockengine.backend.model.TradeOrder;
import com.stockengine.backend.service.KafkaProducerService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final KafkaProducerService producerService;

    public OrderController(KafkaProducerService producerService) {
        this.producerService = producerService;
    }

    @PostMapping
    public String placeOrder(@RequestBody TradeOrder request) {
        // We generate the unique Order ID here at the gateway
        TradeOrder newOrder = new TradeOrder(
                UUID.randomUUID().toString(),
                request.ticker(),
                request.orderType(),
                request.price(),
                request.quantity());

        // Hand it off to the Producer to push to Kafka
        producerService.sendOrder(newOrder);

        return "Order submitted to queue. ID: " + newOrder.orderId();
    }
}