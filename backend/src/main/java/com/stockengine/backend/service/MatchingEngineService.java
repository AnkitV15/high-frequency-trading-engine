package com.stockengine.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockengine.backend.model.TradeOrder;
import com.stockengine.backend.model.TradeReceipt;
import com.stockengine.backend.repository.TradeReceiptRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;

@Service
public class MatchingEngineService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final TradeReceiptRepository tradeRepository;

    public MatchingEngineService(StringRedisTemplate redisTemplate, TradeReceiptRepository tradeRepository) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = new ObjectMapper();
        this.tradeRepository = tradeRepository;
    }

    public void processOrder(TradeOrder order) {
        String ticker = order.ticker();
        String asksKey = ticker + "_ASKS"; // Sellers
        String bidsKey = ticker + "_BIDS"; // Buyers

        try {
            String orderJson = objectMapper.writeValueAsString(order);

            if ("BUY".equalsIgnoreCase(order.orderType())) {
                matchBuyOrder(order, orderJson, asksKey, bidsKey);
            } else {
                matchSellOrder(order, orderJson, asksKey, bidsKey);
            }
        } catch (JsonProcessingException e) {
            System.err.println("Failed to serialize order for Redis: " + e.getMessage());
        }
    }

    private void matchBuyOrder(TradeOrder buyOrder, String orderJson, String asksKey, String bidsKey) {
        // Find the lowest price seller (index 0 to 0 in ascending ZSET)
        Set<String> cheapestSellers = redisTemplate.opsForZSet().range(asksKey, 0, 0);

        if (cheapestSellers != null && !cheapestSellers.isEmpty()) {
            String sellerJson = cheapestSellers.iterator().next();
            try {
                // Parse the seller to get their ID for the receipt
                TradeOrder matchedSeller = objectMapper.readValue(sellerJson, TradeOrder.class);

                System.out.println("🤝 MATCH FOUND! Buyer " + buyOrder.orderId() + " matched with Seller "
                        + matchedSeller.orderId());

                // Remove the seller from the order book (Trade is complete!)
                redisTemplate.opsForZSet().remove(asksKey, sellerJson);

                // Save immutable receipt to PostgreSQL
                TradeReceipt receipt = new TradeReceipt(buyOrder.ticker(), buyOrder.price(), buyOrder.quantity(),
                        buyOrder.orderId(), matchedSeller.orderId(), LocalDateTime.now());
                tradeRepository.save(receipt);
                System.out.println("💾 Receipt saved to Postgres!");

            } catch (JsonProcessingException e) {
                System.err.println("Failed to parse matched seller: " + e.getMessage());
            }
        } else {
            System.out.println("⏳ No sellers available. Adding BUY order to " + bidsKey);
            // Add buyer to the BIDS queue. Score is price (negative so highest price is at
            // top if we use normal range,
            // but Spring Data Redis has reverseRange() so we just store normal price).
            redisTemplate.opsForZSet().add(bidsKey, orderJson, buyOrder.price());
        }
    }

    private void matchSellOrder(TradeOrder sellOrder, String orderJson, String asksKey, String bidsKey) {
        // Find the highest price buyer (reverse range 0 to 0)
        Set<String> highestBuyers = redisTemplate.opsForZSet().reverseRange(bidsKey, 0, 0);

        if (highestBuyers != null && !highestBuyers.isEmpty()) {
            String buyerJson = highestBuyers.iterator().next();
            try {
                TradeOrder matchedBuyer = objectMapper.readValue(buyerJson, TradeOrder.class);

                System.out.println("🤝 MATCH FOUND! Seller " + sellOrder.orderId() + " matched with Buyer "
                        + matchedBuyer.orderId());

                // Remove the buyer from the order book
                redisTemplate.opsForZSet().remove(bidsKey, buyerJson);

                // Save immutable receipt to PostgreSQL
                TradeReceipt receipt = new TradeReceipt(sellOrder.ticker(), sellOrder.price(), sellOrder.quantity(),
                        matchedBuyer.orderId(), sellOrder.orderId(), LocalDateTime.now());
                tradeRepository.save(receipt);
                System.out.println("💾 Receipt saved to Postgres!");

            } catch (JsonProcessingException e) {
                System.err.println("Failed to parse matched buyer: " + e.getMessage());
            }
        } else {
            System.out.println("⏳ No buyers available. Adding SELL order to " + asksKey);
            // Add seller to ASKS queue. Score is price.
            redisTemplate.opsForZSet().add(asksKey, orderJson, sellOrder.price());
        }
    }
}