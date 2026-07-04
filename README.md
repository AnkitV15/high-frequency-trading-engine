# High-Frequency Stock Matching Engine

A distributed, event-driven trading engine built with Spring Boot, designed to process and match stock market orders with high throughput and low latency.

---

## 🏗️ System Architecture

This system implements a decoupled, event-driven architecture using the following tech stack:

- **Java 21 & Spring Boot 3** – Core Application Framework
- **Apache Kafka** – Sequential Message Broker
- **Redis** – In-Memory Order Book & Matching
- **PostgreSQL** – Immutable Trade Ledger
- **Docker** – Infrastructure Containerization

---

## 🔄 Order Flow

### 1. The Gateway (Producer)

A REST API receives a Trade Order (Buy/Sell) and acts as a pass-through, instantly pushing the JSON payload to an Apache Kafka topic (`stock-orders`).

### 2. Sequential Partitioning

Orders are partitioned by **Stock Ticker** in Kafka. This guarantees that all orders for a specific stock are processed sequentially, preventing race conditions without requiring database locks.

### 3. The Worker (Consumer)

A background Kafka Listener pulls the orders sequentially and hands them to the Matching Engine.

### 4. Microsecond Matching

The engine queries a Redis **ZSET (Sorted Set)** to find matching buyers or sellers. By keeping the active order book entirely in memory, matching occurs in microseconds.

### 5. Immutable Ledger

Once a match is successfully executed in Redis, an asynchronous transaction persists the final Trade Receipt to PostgreSQL for permanent auditing.

---

# 🚀 How to Run Locally

## 1. Start the Infrastructure

Make sure Docker Desktop is running.

From the project root directory, start Kafka, Zookeeper, Redis, and PostgreSQL:

```bash
docker-compose up -d
```

---

## 2. Start the Application

Run the Spring Boot application using Maven:

```bash
./mvnw spring-boot:run
```

---

## 3. Test the Engine

Use Postman or `curl` to submit orders to the Gateway.

### Submit a SELL Order

```bash
curl -X POST http://localhost:8080/api/orders \
-H "Content-Type: application/json" \
-d '{
    "ticker": "RELIANCE",
    "orderType": "SELL",
    "price": 3000.50,
    "quantity": 10
}'
```

### Submit a BUY Order

```bash
curl -X POST http://localhost:8080/api/orders \
-H "Content-Type: application/json" \
-d '{
    "ticker": "RELIANCE",
    "orderType": "BUY",
    "price": 3000.50,
    "quantity": 5
}'
```

---

## ✅ Expected Result

Watch the Spring Boot application logs to see the complete order lifecycle:

- Gateway receives the order.
- Kafka publishes the event.
- Kafka Consumer processes the order.
- Redis Matching Engine executes the trade.
- PostgreSQL stores the immutable trade receipt.

Example flow:

```text
REST API
    │
    ▼
Kafka Topic (stock-orders)
    │
    ▼
Kafka Consumer
    │
    ▼
Redis Order Book (Matching Engine)
    │
    ▼
Trade Executed
    │
    ▼
PostgreSQL (Trade Ledger)
```