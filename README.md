# 📈 StockMarket API - High Availability Trading Platform

![Java](https://img.shields.io/badge/Java-21_LTS-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.2-brightgreen.svg)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg)
![Nginx](https://img.shields.io/badge/Nginx-Load_Balancer-009639.svg)
![Grafana](https://img.shields.io/badge/Grafana-Observability-orange.svg)

A robust, highly available (HA) REST API simulating a stock market exchange. Built with **Spring Boot 3** and **Java 21**, this project demonstrates modern backend engineering practices including load balancing, containerization, complex database mapping, unit testing, and full system observability.

---

## 🏗️ Architecture & Infrastructure

The system is fully containerized and designed for High Availability (HA). It runs multiple instances of the backend to ensure zero downtime.

* **Nginx (Load Balancer - Port 8080):** Acts as the entry point for all API requests. It uses a Round-Robin algorithm to distribute traffic evenly between the application instances. If one instance dies, Nginx seamlessly routes traffic to the surviving one.
* **App Instances (stockmarket-app-1 & stockmarket-app-2):** Two independent Spring Boot containers processing business logic. They share the same database.
* **PostgreSQL (Database - Port 5432):** Persistent, ACID-compliant relational storage for wallets, bank inventory, and audit logs.
* **Prometheus (Port 9090):** Time-series database that continuously scrapes operational metrics (CPU, RAM, HTTP status codes) from the Spring Boot Actuator endpoints.
* **Grafana (Port 3000):** Visual dashboard platform connected to Prometheus to display real-time system health and traffic throughput.

---

## ⚙️ Business Logic Pipeline (How it works)

The core pipeline handles trading between the **Bank** (Global Market) and **Wallets** (User Portfolios).
```markdown
> **Business Rules (Per Requirements):** The market operates with fixed stock prices (value = 1). User wallet monetary balances are not tracked, and the Bank acts as the sole, infinite liquidity provider. All buy/sell operations execute immediately at face value.
```
1. **Supply Injection:** The Bank is initially stocked with shares via the `/stocks` endpoint.
2. **Trade Initiation:** A user requests to `buy` or `sell` a specific stock via the `/wallets/{id}/stocks/{stock}` endpoint.
3. **Validation & Atomicity (`@Transactional`):**
    * **Buy:** The system checks if the Bank has `quantity > 0`. If valid, it decrements the Bank's supply and increments the User's wallet holding. If the stock is missing, it returns `404`. If supply is 0, it returns `400`.
    * **Sell:** The system checks if the User owns the stock and has `quantity > 0`. If valid, it decrements the User's wallet and increments the Bank's supply. Otherwise, `400`.
4. **Audit Logging:** If the transaction is successful (HTTP 200), the `AuditLogService` writes a permanent record (type, user, stock, timestamp) to the database. Failed transactions (400/404) are *not* logged.

---

## 📂 Complete Project Structure

```text
📦 stockmarket-api
├── 📂 src
│   ├── 📂 main
│   │   ├── 📂 java/com/stockmarket/... # 17 Classes & 3 Interfaces (Controllers, Services, Repositories, Entities, DTOs)
│   │   └── 📂 resources
│   │       └── 📄 application.properties # Main Spring Boot configuration (DB connections, Actuator exposure)
│   └── 📂 test
│       ├── 📂 java/com/stockmarket/... # 3 Test Suites (2 Java Unit/Integration Tests & context loads)
│       └── 📂 resources
│           └── 📄 application.properties # H2 In-Memory DB configuration for isolated testing
├── 📂 grafana
│   └── 📄 dashboard.json         # Exported Grafana dashboard configuration (ready to import)
├── 📂 images
│   └── 📄 grafana_screen.png     # Screenshot proving Observability and HA functionality
├── 📄 .gitignore                 # Standard Git ignore rules for Java/Maven/IDE
├── 📄 docker-compose.yml         # Orchestrates 5 containers (app-1, app-2, db, prometheus, grafana, nginx)
├── 📄 Dockerfile                 # Multi-stage Docker build for the lightweight Java 21 Alpine image
├── 📄 nginx.conf                 # Nginx Load Balancer configuration (Round-Robin algorithm)
├── 📄 pom.xml                    # Maven dependencies (Spring Web, JPA, Postgres, Actuator, Micrometer)
├── 📄 prometheus.yml             # Scraping config targeting both app instances
├── 📄 start.bat                  # Windows startup script (accepts port argument, tears down & rebuilds)
├── 📄 start.sh                   # Linux/macOS startup script (accepts port argument, tears down & rebuilds)
├── 📄 test-ha.sh                 # Chaos engineering Bash script to prove zero-downtime routing
├── 📄 mvnw / mvnw.cmd            # Maven wrappers ensuring consistent build environments without local Maven
└── 📄 README.md                  # Detailed documentation
```

---

## 🧩 Class Breakdown

The application follows a strict MVC and layered architecture.

### 1. Controllers (Entry Points)
* `ChaosController.java`: Defines the `/chaos` endpoint. Simulates a fatal system crash (`System.exit(1)`) to test High Availability and Nginx failover.
* `LogController.java`: Exposes the `/log` endpoint to fetch the historical audit trail of all successful transactions.
* `StockController.java`: Handles the Bank's global inventory (`GET /stocks`, `POST /stocks`).
* `WalletController.java`: Manages user portfolios and executes trades (`GET /wallets/{id}`, `POST /wallets/{id}/stocks/{stockName}`).

### 2. Services (Business Logic)
* `BankService.java`: Manages finding, increasing, and decreasing global stock supplies.
* `WalletService.java`: The core engine. Orchestrates trades. Uses an `enum TradeResult` to determine specific failure/success states (`SUCCESS, NOT_FOUND, BANK_EMPTY, WALLET_EMPTY, BAD_REQUEST`).
* `AuditLogService.java`: Decoupled service responsible purely for saving successful trade events to the database.

### 3. Models (Database Entities)
* `BankStock.java`: JPA Entity representing available market stocks (`stockName` [PK], `quantity`).
* `WalletStock.java`: JPA Entity mapping user portfolios. Uses `@EmbeddedId` for a composite primary key.
* `WalletStockId.java` (Inside `WalletStock`): An `@Embeddable` class consisting of `walletId` and `stockName`. Contains strict `equals()` and `hashCode()` implementations to ensure absolute uniqueness of user assets.
* `AuditLogEntry.java`: JPA Entity recording transaction history (`id` [PK], `type`, `walletId`, `stockName`, `timestamp`).

### 4. Repositories (Data Access Layer)
* `BankStockRepository.java`: Spring Data JPA interface for `BankStock`.
* `WalletStockRepository.java`: Contains custom query method `findById_WalletId(String walletId)` to fetch all stocks belonging to a specific user using the composite key structure.
* `AuditLogRepository.java`: Basic CRUD repository for logs.

### 5. DTOs (Data Transfer Objects)
Used to decouple the database models from the JSON API responses.
* `AuditLogResponse.java`, `LogEntry.java`: Formats the transaction history array.
* `BankStockRequest.java`, `BankStockResponse.java`, `StockEntry.java`: Wrappers for incoming and outgoing Bank inventory data.
* `TradeRequest.java`: Maps the incoming `{"type": "buy/sell"}` JSON.
* `WalletResponse.java`: Formats the User portfolio output into a clean JSON structure.

### 6. Configuration & Scripts
* `docker-compose.yml`: Orchestrates 5 containers (app-1, app-2, postgres, prometheus, grafana). Connects them via an internal Docker network.
* `Dockerfile`: Uses a multi-stage build. Compiles the Java app using Maven, then packages it into a lightweight OpenJDK 21 Alpine image.
* `nginx.conf`: Defines the `upstream` block containing both app instances and exposes port 8080.
* `pom.xml`: Maven dependencies including Spring Web, Data JPA, Postgres Driver, Actuator, Micrometer (Prometheus registry), and H2 Database (Test scope).
* `prometheus.yml`: Configures the scraping interval (e.g., 5s) and points Prometheus to the Actuator endpoints of both app instances.
* `start.bat` / `start.sh`: Convenience scripts to completely tear down existing containers, rebuild the Maven project, and spin up the Docker Compose cluster fresh.
* `test-ha.sh`: A Bash script that runs a continuous loop of API requests while simulating a container failure to prove zero-downtime capabilities.

---

## 🚀 Running the Application

### Requirements
* Java 21 JDK
* Docker Desktop / Docker Engine
* Maven (Optional, Maven Wrapper is included)

### Windows
```powershell
.\start.bat 8080
```

### Linux / macOS
```bash
chmod +x start.sh
./start.sh 8080
```

*The application will be accessible at `http://localhost:8080`.*  
  
*For turning off everything, type:*
```bash
> docker compose down
```


---

## 🔌 API Documentation (Postman / cURL)

> **Note for PowerShell Users:** If you are running these commands in PowerShell and encounter issues with JSON quotes, use `curl.exe --%` or wrap the JSON string in single quotes.

### 1. Supply the Bank (POST `/stocks`)
Adds inventory to the global market.
```bash
curl -i -X POST http://localhost:8080/stocks \
-H "Content-Type: application/json" \
-d '{"stocks": [{"name": "Apple", "quantity": 100}, {"name": "Tesla", "quantity": 50}]}'
```
* **Success Response:** `200 OK`

### 2. View Bank Inventory (GET `/stocks`)
```bash
curl -i http://localhost:8080/stocks
```
* **Success Response:** `200 OK` with JSON array of available stocks and quantities.

### 3. Execute a Trade (POST `/wallets/{id}/stocks/{stock}`)
Allows a user to buy or sell a specific stock.
```bash
curl -i -X POST http://localhost:8080/wallets/Kacper/stocks/Apple \
-H "Content-Type: application/json" \
-d '{"type": "buy"}'
```
* **Options for `"type"`:** `"buy"` or `"sell"`.
* **Responses:**
    * `200 OK`: Trade executed successfully.
    * `400 Bad Request`: Cannot buy (Bank empty) or Cannot sell (Wallet empty).
    * `404 Not Found`: The requested stock does not exist in the bank.

### 4. View User Wallet (GET `/wallets/{id}`)
Fetches the current holdings of a user.
```bash
curl -i http://localhost:8080/wallets/Kacper
```
* **Success Response:** `200 OK`
  ```json
  {
  "id": "Kacper",
  "stocks": [
  {"name": "Apple", "quantity": 1}
  ]
  }
  ```
### 5. View Specific Stock in Wallet (GET `/wallets/{id}/stocks/{stock}`)
Returns the exact quantity of a specific stock owned by the user.
```bash
curl -i http://localhost:8080/wallets/Kacper/stocks/Apple
```
* **Success Response:** `200 OK` (Returns a single plain text integer, e.g., 1).

### 6. View Transaction Logs (GET `/log`)
```bash
curl -i http://localhost:8080/log
```
* **Success Response:** `200 OK` (Returns JSON array of timestamps, actions, and actors).

### 7. Simulate Node Crash (POST `/chaos`)
Kills the specific Spring Boot instance handling the request.
```bash
curl -i -X POST http://localhost:8080/chaos
```
* **Response:** `502 Bad Gateway` (Instantly resolved on subsequent requests by Nginx routing to the surviving node).

---

## 🧪 Testing Strategies

The project uses **JUnit 5** and **Mockito 5** with an H2 in-memory database.

> **Environment Note:** This project is optimized for **Java 21 (LTS)**.
> If you are running tests on **Java 24 or 25**, you may encounter a `MockitoException` due to strict dynamic agent loading policies in newer JVMs.
> To resolve this, run Maven with the following flag:
> ```bash
> ./mvnw test -DargLine="-XX:+EnableDynamicAgentLoading"
> ```
> Or ensure your `JAVA_HOME` points to a Java 21 installation.

---

##  📊 Observability

The system is fully monitored using **Prometheus** and **Grafana**.
- **Metrics:** App metrics are exposed via Micrometer at `/actuator/prometheus`.
- **Dashboard:** A pre-configured Grafana dashboard is available.
- **Quick Start:**
    1. Login to Grafana at `http://localhost:3000` (admin/admin).
    2. The dashboard "StockMarket API Monitor" should be pre-loaded (or import the `grafana/dashboard.json` file).
    3. Ensure you select the `stockmarket-apps` job in the top filter.

![Grafana Dashboard](images/grafana_screen.png)

## 🧪 Proof of High Availability (The Crash Test)

This project demonstrates **Zero Downtime** through Nginx load balancing. You can simulate a node failure and watch the system recover in real-time.

### How to run the HA Test:

1. **Start the monitoring script:**
   ```bash
   chmod +x test-ha.sh
   ./test-ha.sh
   ```
2. **Simulate a crash:**
   While the script is running, kill one of the application instances via our "Chaos" endpoint:
   ```bash
   curl -X POST http://localhost:8080/chaos
   ```
3. **Observe the result:**
   In the terminal, you will see a maximum of one 502 Bad Gateway (or none at all, depending on Nginx's speed). Subsequent requests will immediately return 200 OK as Nginx routes traffic to the healthy node.
4. **Watch Grafana:**
   The "Uptime" panel for the killed instance will drop, but the global HTTP status chart will show the traffic being sustained by the second instance.