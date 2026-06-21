# Distributed Order Processing System

## Overview
A minimal, production-ready Java Spring Boot 3.x API for processing orders in a distributed system with emphasis on **Availability** and **Partition Tolerance** (AP model).

## System Architecture

### CAP Strategy: AP (Availability & Partition Tolerance)

**Trade-off**: We prioritize high availability and fast response times over strong consistency.

**Implications**:
- **Immediate Responses**: All API calls return immediately (PENDING state for orders)
- **Eventual Consistency**: Order status updates propagate asynchronously
- **Partition Resilience**: System continues functioning during network partitions
- **Data Duplication**: Mock data store simulates distributed replicas with temporary inconsistency

### Design Rationale

#### Why AP over CP/CA?
- **High-Throughput Environments**: Orders are written frequently; blocking reads/writes reduce throughput
- **User Experience**: Immediate feedback (pending order) vs. waiting for full consistency
- **Fault Tolerance**: System remains available even if nodes fail or partition occurs
- **Scalability**: Non-blocking operations scale horizontally better

---

## Technical Stack

| Component | Technology |
|-----------|-----------|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.3.0 |
| **Data Store** | In-Memory ConcurrentHashMap (simulates NoSQL) |
| **Architecture** | Layered (Controller → Service → Repository) |
| **Concurrency** | Thread-safe via ConcurrentHashMap (non-blocking) |

---

## Project Structure

```
src/main/java/com/distributed/
├── OrderProcessingSystemApplication.java  # Spring Boot entry point
├── controller/
│   └── OrderController.java               # REST endpoints
├── service/
│   └── OrderService.java                  # Business logic
├── repository/
│   └── OrderRepository.java               # Mock data store
└── model/
    └── Order.java                         # Entity model
```

---

## API Endpoints

### 1. Create Order (POST)
```bash
POST /api/orders
Content-Type: application/json

{
  "customerId": "CUST001",
  "totalAmount": 150.99
}

Response: 201 CREATED
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "CUST001",
  "totalAmount": 150.99,
  "status": "PENDING",
  "createdAt": "2024-06-21T10:30:45.123456"
}
```

**AP Strategy**: Returns immediately with `PENDING` status. Actual processing happens asynchronously (not shown in this mock).

---

### 2. Get Order (GET)
```bash
GET /api/orders/{id}

Response: 200 OK
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "CUST001",
  "totalAmount": 150.99,
  "status": "PENDING",
  "createdAt": "2024-06-21T10:30:45.123456"
}
```

**AP Strategy**: Fast read from in-memory store. May return stale data during network partitions (accepted in AP systems).

---

### 3. List All Orders (GET)
```bash
GET /api/orders

Response: 200 OK
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "customerId": "CUST001",
    "totalAmount": 150.99,
    "status": "PENDING",
    "createdAt": "2024-06-21T10:30:45.123456"
  },
  ...
]
```

---

### 4. Update Order Status (PATCH)
```bash
PATCH /api/orders/{id}/status
Content-Type: application/json

{
  "status": "PROCESSING"
}

Response: 200 OK
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "CUST001",
  "totalAmount": 150.99,
  "status": "PROCESSING",
  "createdAt": "2024-06-21T10:30:45.123456"
}
```

**Simulates async processing**: Background jobs transition orders through states (PENDING → PROCESSING → COMPLETED).

---

## Key Implementation Details

### 1. Order Model
```java
Order {
  id: String                    // Unique identifier (UUID)
  customerId: String            // Customer reference
  totalAmount: Double           // Order total
  status: OrderStatus           // PENDING, PROCESSING, COMPLETED, FAILED
  createdAt: LocalDateTime      // Timestamp
}
```

**Status Lifecycle**:
- `PENDING`: Immediate state after creation (AP: Availability)
- `PROCESSING`: After async processing starts
- `COMPLETED`: Final successful state
- `FAILED`: Error state

---

### 2. ConcurrentHashMap Repository (Mock NoSQL)
```java
ConcurrentHashMap<String, Order> orderStore
```

**Why ConcurrentHashMap?**
- **Thread-Safe**: Multiple threads can write concurrently without locks
- **Non-Blocking**: Writes complete immediately (Availability)
- **Simulates Distributed Store**: Conceptually represents replicas with eventual consistency

**Trade-offs**:
- Loses data on restart (no persistence)
- No built-in replication (simulated concept)
- No distributed consensus

---

### 3. Eventual Consistency Implementation
**Order Creation Flow**:
```
1. Client calls POST /api/orders
2. Service creates Order with PENDING status immediately (⚡ Fast)
3. Returns 201 CREATED to client instantly
4. (In real system) Background worker async processes order
5. Worker updates status: PENDING → PROCESSING → COMPLETED
6. Client queries GET /api/orders/{id} and sees updated status
```

**Consistency Gap**: Between step 3 and step 5, order status is inconsistent across the system (accepted in AP).

---

## Running the Application

### Prerequisites
- Java 17+
- Maven 3.8+

### Build
```bash
mvn clean package
```

### Run
```bash
mvn spring-boot:run
```

Application starts on `http://localhost:8080`

---

## Testing

### Test Order Creation
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId":"CUST001","totalAmount":99.99}'
```

### Test Get Order
```bash
curl http://localhost:8080/api/orders/{order-id}
```

### Test List Orders
```bash
curl http://localhost:8080/api/orders
```

---

## Scalability & Consistency Notes

### Why This Works for AP Systems

1. **No Global Locks**: ConcurrentHashMap avoids bottlenecks
2. **Partition Resilience**: Each replica can serve requests independently
3. **High Throughput**: Non-blocking writes scale horizontally
4. **Client Tolerance**: Clients designed to handle eventual consistency

### Real-World Extensions

To evolve this into production:
1. Replace ConcurrentHashMap with MongoDB/DynamoDB
2. Add message queue (Kafka/RabbitMQ) for async processing
3. Implement distributed tracing (Jaeger/Zipkin)
4. Add event sourcing for audit trail
5. Implement circuit breakers for fault tolerance

---

## Architecture Diagram

```
[Client]
    ↓
[Controller] (Fast, non-blocking endpoints)
    ↓
[Service] (Business logic, creates PENDING orders)
    ↓
[Repository] (ConcurrentHashMap, thread-safe writes)
    ↓
[In-Memory Store] (Simulates distributed NoSQL nodes)
```

**Non-blocking flow ensures AP priority**: ⚡ → ✅ → 📋 (eventual consistency)

---

## Justification: Why AP?

| Scenario | CP (Consistency) | CA (Availability) | **AP (Our Choice)** |
|----------|-----------------|-------------------|-------------------|
| Partition occurs | Blocks writes | System unavailable | Continues + consistent later ✓ |
| High throughput | Slow (locks) | Slow (sync) | Fast ✓ |
| E-commerce orders | Strict consistency | User locked out | Immediate feedback ✓ |
| Network latency | Waiting for consensus | Waiting for sync | Instant PENDING response ✓ |

**Conclusion**: For order systems, AP sacrifices momentary inconsistency to gain immediate availability and high throughput—critical for user experience and scaling.

---

## License
MIT
