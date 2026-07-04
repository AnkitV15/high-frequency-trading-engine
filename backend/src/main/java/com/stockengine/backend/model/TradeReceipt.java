package com.stockengine.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "trade_receipts")
public class TradeReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ticker;
    private double price;
    private int quantity;

    @Column(name = "buy_order_id")
    private String buyOrderId;

    @Column(name = "sell_order_id")
    private String sellOrderId;

    @Column(name = "execution_time")
    private LocalDateTime executionTime;

    // Required empty constructor for JPA (Hibernate)
    public TradeReceipt() {
    }

    public TradeReceipt(String ticker, double price, int quantity, String buyOrderId, String sellOrderId,
            LocalDateTime executionTime) {
        this.ticker = ticker;
        this.price = price;
        this.quantity = quantity;
        this.buyOrderId = buyOrderId;
        this.sellOrderId = sellOrderId;
        this.executionTime = executionTime;
    }

    // Getters
    public Long getId() {
        return id;
    }
}