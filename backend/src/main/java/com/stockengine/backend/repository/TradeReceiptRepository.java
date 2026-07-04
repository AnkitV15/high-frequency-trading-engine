package com.stockengine.backend.repository;

import com.stockengine.backend.model.TradeReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TradeReceiptRepository extends JpaRepository<TradeReceipt, Long> {
    // Spring Data JPA automatically writes the SQL to save to Postgres for us!
}