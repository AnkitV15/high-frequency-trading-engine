High-Frequency Stock Matching Engine

A distributed, event-driven trading engine built with Spring Boot, designed to process and match stock market orders with high throughput and low latency.

🏗️ System Architecture

This system implements a decoupled, event-driven architecture using the following tech stack:

Java 21 & Spring Boot 3 (Core Application Framework)

Apache Kafka (Sequential Message Broker)

Redis (In-Memory Order Book & Matching)

PostgreSQL (Immutable Trade Ledger)

Docker (Infrastructure Containerization)

The Order Flow

The Gateway (Producer): A REST API receives a Trade Order (Buy/Sell) and acts as a pass-through, instantly pushing the JSON payload to an Apache Kafka topic (stock-orders).

Sequential Partitioning: Orders are partitioned by Stock Ticker in Kafka. This guarantees that all orders for a specific stock are processed sequentially, preventing race conditions without needing database locks.

The Worker (Consumer): A background Kafka Listener pulls the orders sequentially and hands them to the Matching Engine.

Microsecond Matching: The engine queries a Redis ZSET (Sorted Set) to find matching buyers or sellers. By keeping the active order book in RAM, matching happens in microseconds.

Immutable Ledger: Once a match is successfully made in Redis, an asynchronous transaction saves the final Trade Receipt to a PostgreSQL database for permanent auditing.

🚀 How to Run Locally

1. Start the Infrastructure

Make sure Docker Desktop is running. In the root directory, spin up Kafka, Zookeeper, Redis, and Postgres:

docker-compose up -d


2. Start the Application

Run the Spring Boot application using Maven:

./mvnw spring-boot:run


3. Test the Engine

Use Postman or cURL to send orders to the Gateway.

Submit a SELL Order:

curl -X POST http://localhost:8080/api/orders \
-H "Content-Type: application/json" \
-d '{
    "ticker": "RELIANCE",
    "orderType": "SELL",
    "price": 3000.50,
    "quantity": 10
}'


Submit a BUY Order:

curl -X POST http://localhost:8080/api/orders \
-H "Content-Type: application/json" \
-d '{
    "ticker": "RELIANCE",
    "orderType": "BUY",
    "price": 3000.50,
    "quantity": 5
}'


Watch the application terminal to see the Kafka consumer pull the orders, execute the match in Redis, and save the receipt to PostgreSQL!
