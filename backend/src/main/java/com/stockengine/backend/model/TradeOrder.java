package com.stockengine.backend.model;

// Using a Java Record (Java 14+) - it automatically creates getters, setters, and constructors!
public record TradeOrder(
        String orderId,
        String ticker,
        String orderType, // "BUY" or "SELL"
        double price,
        int quantity) {
}