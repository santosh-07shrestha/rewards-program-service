# Rewards Program Service

Spring Boot (Java 17) service that calculates customer reward points from purchase transactions over the last three months.

### Rules per transaction:

- +2 points for every dollar over $100

- +1 point for every dollar between $50 and $100 (exclusive of $50)

- Example: $120 → 2×20 + 1×50 = 90 points

- Edge case: $100 → 50 points, $50 → 0 points



### Quick start
Run (no global Maven required)
```
./mvnw spring-boot:run
```

### Build & test
```
./mvnw clean test
./mvnw clean package
java -jar target/rewards-program-service-0.0.1-SNAPSHOT.jar
```

- Requires Java 17+

- Maven Wrapper included: .mvn/wrapper/*, mvnw, mvnw.cmd

### Calculation & window

- Points are computed per transaction with the formula:
- points = max(0, floor(amount - 100) * 2) + max(0, min(amount, 100) - 50)

- Only transactions from the most recent 3 calendar months (inclusive) are counted.

- Results include a per-month breakdown and a total.

### Project layout (high level)
```
rewards-program-service/
├─ src/
│  ├─ main/
│  │  ├─ java/
│  │  │  └─ com/charter/rewards/
│  │  │     ├─ config/
│  │  │     │  └─ OpenApiConfig.java
│  │  │     ├─ controller/
│  │  │     │  ├─ PurchaseTransactionsController.java
│  │  │     │  └─ RewardsController.java
│  │  │     ├─ entity/
│  │  │     │  └─ Transaction.java
│  │  │     ├─ entity/dto/
│  │  │     │  └─ TransactionResponse.java
│  │  │     ├─ exception/
│  │  │     │  └─ ResourceNotFoundException.java
│  │  │     ├─ model/
│  │  │     │  ├─ PurchaseTransaction.java
│  │  │     │  └─ RewardsSummary.java
│  │  │     ├─ repository/
│  │  │     │  └─ TransactionRepository.java
│  │  │     ├─ service/
│  │  │     │  ├─ PurchaseTransactionsService.java
│  │  │     │  └─ RewardsService.java
│  │  │     ├─ service/impl/
│  │  │     │  ├─ PurchaseTransactionsImpl.java
│  │  │     │  └─ RewardsServiceImpl.java
│  │  │     └─ utils/
│  │  │        └─ DataLoader.java
│  │  └─ resources/
│  └─ test/
│     └─ java/
│        └─ com/charter/rewards/
│           ├─ controller/
│           │  ├─ PurchaseTransactionsControllerTest.java
│           │  └─ RewardsControllerTest.java
│           └─ service/impl/
│              ├─ PurchaseTransactionsImplTest.java
│              └─ RewardsServiceImplTest.java
├─ pom.xml
├─ mvnw / mvnw.cmd
└─ .mvn/wrapper/ (maven-wrapper.jar, maven-wrapper.properties)

```
### Notes & assumptions

- Sample data is loaded on startup (see DataLoader.java) to demonstrate the endpoints.

- Returns 404 Not Found when a customer does not exist.

- Implementation keeps names simple and classes organized for easy review.

### API

Base URL (local): http://localhost:8080/rewardsservice/swagger-ui/index.html

<img width="1166" height="634" alt="image" src="https://github.com/user-attachments/assets/89d83181-c468-4b5d-84d6-3508c133438c" />

### cURL and Response

GET /api/v1/rewards
```cURL
curl -X 'GET' \
  'http://localhost:8080/rewardsservice/api/v1/rewards' \
  -H 'accept: application/json'
```
```json
[
  {
    "customerId": "1007",
    "monthlyPoints": {
      "JULY": 1850
    },
    "totalPoints": 1850
  },
  {
    "customerId": "1008",
    "monthlyPoints": {
      "SEPTEMBER": 50
    },
    "totalPoints": 50
  },
  {
    "customerId": "1009",
    "monthlyPoints": {
      "SEPTEMBER": 850
    },
    "totalPoints": 850
  },
  {
    "customerId": "Aura17",
    "monthlyPoints": {
      "JUNE": 69
    },
    "totalPoints": 69
  },
  {
    "customerId": "Elite12",
    "monthlyPoints": {
      "JULY": 150
    },
    "totalPoints": 150
  },
  {
    "customerId": "Galaxy02",
    "monthlyPoints": {
      "AUGUST": 25
    },
    "totalPoints": 25
  },
  {
    "customerId": "Glow16",
    "monthlyPoints": {
      "JUNE": 130
    },
    "totalPoints": 130
  },
  {
    "customerId": "Orbit03",
    "monthlyPoints": {
      "AUGUST": 389
    },
    "totalPoints": 389
  },
  {
    "customerId": "Perk09",
    "monthlyPoints": {
      "JULY": 17
    },
    "totalPoints": 17
  },
  {
    "customerId": "Prime13",
    "monthlyPoints": {
      "JULY": 32
    },
    "totalPoints": 32
  },
  {
    "customerId": "Pulse06",
    "monthlyPoints": {
      "AUGUST": 4
    },
    "totalPoints": 4
  },
  {
    "customerId": "Quest07",
    "monthlyPoints": {
      "AUGUST": 38
    },
    "totalPoints": 38
  },
  {
    "customerId": "Shine08",
    "monthlyPoints": {
      "JULY": 110
    },
    "totalPoints": 110
  },
  {
    "customerId": "Star14",
    "monthlyPoints": {
      "JUNE": 290
    },
    "totalPoints": 290
  },
  {
    "customerId": "Vibe10",
    "monthlyPoints": {
      "JULY": 52
    },
    "totalPoints": 52
  },
  {
    "customerId": "Zen11",
    "monthlyPoints": {
      "JULY": 0
    },
    "totalPoints": 0
  }
]
```
GET /api/v1/rewards/{customerId}
```cURL
curl -X 'GET' \
  'http://localhost:8080/rewardsservice/api/v1/rewards/Orbit03' \
  -H 'accept: application/json'
```
```json
{
  "customerId": "Orbit03",
  "monthlyPoints": {
    "AUGUST": 389
  },
  "totalPoints": 389
}
```
GET /api/v1/purchase-transactions/{id}
```cURL
curl -X 'GET' \
  'http://localhost:8080/rewardsservice/api/v1/purchase-transactions/1' \
  -H 'accept: application/json'
```
```json
{
  "id": 1,
  "customerId": "Galaxy02",
  "date": "2025-08-31",
  "amount": 45,
  "rewards": 0
}
```
PUT /api/v1/purchase-transactions/{id}
```cURL
curl -X 'PUT' \
  'http://localhost:8080/rewardsservice/api/v1/purchase-transactions/1' \
  -H 'accept: application/json' \
  -H 'Content-Type: application/json' \
  -d '{
  "customerId": "Galaxy02",
  "date": "2025-08-31",
  "amount": 4500
}'
```
```json
{
  "id": 1,
  "customerId": "Galaxy02",
  "date": "2025-08-31",
  "amount": 4500,
  "rewards": 8850
}
```
DELETE /api/v1/purchase-transactions/{id}
```cURL
curl -X 'DELETE' \
  'http://localhost:8080/rewardsservice/api/v1/purchase-transactions/1' \
  -H 'accept: application/json'
```
```json
{
  "id": 1,
  "customerId": "Galaxy02",
  "date": "2025-08-31",
  "amount": 4500,
  "rewards": 8850
}
```
GET /api/v1/purchase-transactions
```cURL
curl -X 'GET' \
  'http://localhost:8080/rewardsservice/api/v1/purchase-transactions' \
  -H 'accept: application/json'
```
```json
[
  {
    "id": 2,
    "customerId": "Galaxy02",
    "date": "2025-08-28",
    "amount": 75.5,
    "rewards": 25
  },
  {
    "id": 3,
    "customerId": "Orbit03",
    "date": "2025-08-23",
    "amount": 120,
    "rewards": 90
  },
  {
    "id": 4,
    "customerId": "Orbit03",
    "date": "2025-08-18",
    "amount": 99.99,
    "rewards": 49
  },
  {
    "id": 5,
    "customerId": "Orbit03",
    "date": "2025-08-13",
    "amount": 200,
    "rewards": 250
  },
  {
    "id": 6,
    "customerId": "Pulse06",
    "date": "2025-08-08",
    "amount": 54.25,
    "rewards": 4
  },
  {
    "id": 7,
    "customerId": "Quest07",
    "date": "2025-08-03",
    "amount": 88.75,
    "rewards": 38
  },
  {
    "id": 8,
    "customerId": "Shine08",
    "date": "2025-07-29",
    "amount": 130,
    "rewards": 110
  },
  {
    "id": 9,
    "customerId": "Perk09",
    "date": "2025-07-24",
    "amount": 67,
    "rewards": 17
  },
  {
    "id": 10,
    "customerId": "Vibe10",
    "date": "2025-07-19",
    "amount": 101.5,
    "rewards": 52
  },
  {
    "id": 11,
    "customerId": "Zen11",
    "date": "2025-07-14",
    "amount": 35.75,
    "rewards": 0
  },
  {
    "id": 12,
    "customerId": "Elite12",
    "date": "2025-07-09",
    "amount": 150,
    "rewards": 150
  },
  {
    "id": 13,
    "customerId": "Prime13",
    "date": "2025-07-04",
    "amount": 82.2,
    "rewards": 32
  },
  {
    "id": 14,
    "customerId": "Star14",
    "date": "2025-06-29",
    "amount": 220.4,
    "rewards": 290
  },
  {
    "id": 15,
    "customerId": "Aura17",
    "date": "2025-06-24",
    "amount": 59.95,
    "rewards": 9
  },
  {
    "id": 16,
    "customerId": "Glow16",
    "date": "2025-06-19",
    "amount": 140,
    "rewards": 130
  },
  {
    "id": 17,
    "customerId": "Aura17",
    "date": "2025-06-14",
    "amount": 105.35,
    "rewards": 60
  }
]
```
POST /api/v1/purchase-transactions
```cURL
curl -X 'POST' \
  'http://localhost:8080/rewardsservice/api/v1/purchase-transactions' \
  -H 'accept: application/json' \
  -H 'Content-Type: application/json' \
  -d '{
  "customerId": "1007",
  "date": "2025-07-07",
  "amount": 1000
}'
```
```json
{
  "id": 18,
  "customerId": "1007",
  "date": "2025-07-07",
  "amount": 1000,
  "rewards": 1850
}
```
POST /api/v1/purchase-transactions/bulk
```cURL
curl -X 'POST' \
  'http://localhost:8080/rewardsservice/api/v1/purchase-transactions/bulk' \
  -H 'accept: application/json' \
  -H 'Content-Type: application/json' \
  -d '[
  {
    "customerId": "1008",
    "date": "2025-09-01",
    "amount": 100
  },
 {
    "customerId": "1009",
    "date": "2025-09-03",
    "amount": 500
  }
]'
```
```json
[
  {
    "id": 19,
    "customerId": "1008",
    "date": "2025-09-01",
    "amount": 100,
    "rewards": 50
  },
  {
    "id": 20,
    "customerId": "1009",
    "date": "2025-09-03",
    "amount": 500,
    "rewards": 850
  }
]
```
GET /api/v1/purchase-transactions/customer/{customerId}
```cURL
curl -X 'GET' \
  'http://localhost:8080/rewardsservice/api/v1/purchase-transactions/customer/1007' \
  -H 'accept: application/json'
```
```json
[
  {
    "id": 18,
    "customerId": "1007",
    "date": "2025-07-07",
    "amount": 1000,
    "rewards": 1850
  }
]
```
