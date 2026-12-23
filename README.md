# 🛡️ FINAUSENTRY
 
### AI-Powered Intelligent Financial Crime & Anti-Money Laundering (AML) Monitoring Platform
 
> **Detect Financial Threats. Analyze Risk. Protect Financial Trust.**
 
FINAUSENTRY screens financial transactions in real time, scores each one for money-laundering and fraud risk, raises alerts for suspicious activity, and gives analysts and compliance officers a workflow to investigate cases and recommend Suspicious Activity Reports (SARs). An optional AI assistant answers analyst questions using live database figures.
 
FINAUSENTRY is a decision-support tool. Risk scores are explainable, rule-based results, and every final decision is made by a person.
 
---
 
## Table of Contents
 
- [Features](#-features)
- [Architecture](#-architecture)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [Demo Accounts](#-demo-accounts)
- [Configuration](#-configuration)
- [Risk Scoring Engine](#-risk-scoring-engine)
- [Roles and Permissions](#-roles-and-permissions)
- [API Reference](#-api-reference)
- [Running Tests](#-running-tests)
- [Known Limitations](#-known-limitations)
- [Roadmap](#-roadmap)
- [License](#-license)
 
---
 
## ✨ Features
 
| Feature | Description |
|---|---|
| **Transaction screening** | Every new transaction is validated, scored and stored in one atomic operation |
| **Configurable AML rules** | Thresholds, points and on/off switches are stored as data and can be changed without redeploying |
| **Risk scoring** | Scores from 0 to 100 mapped to LOW, MEDIUM, HIGH and CRITICAL levels |
| **Customer and account risk** | PEP status and frozen or under-review accounts raise the score |
| **Alert queue** | Suspicious transactions create alerts that can be reviewed, dismissed or escalated |
| **Investigation cases** | Cases are opened from alerts or transactions, with findings and SAR recommendations |
| **KYC and accounts** | Customer profiles and accounts, with the ability to freeze or unfreeze accounts |
| **Dashboard** | KPIs, risk distribution, status distribution and recent transactions |
| **Compliance reports** | Summary JSON and CSV exports for transactions and cases |
| **Audit trail** | Every significant action (screening, triage, rule changes, role changes, exports) is recorded |
| **Role-based access** | Three roles enforced both in the URL rules and on individual methods |
| **AI assistant** | Explains transactions and AML typologies; uses Google Gemini when configured, with a built-in fallback |
 
---
 
## 🏗️ Architecture
 
```mermaid
flowchart TB
    U["Admin / Financial Analyst / Compliance Officer"]
    UI["React Console (Vite, port 5173)"]
    SEC["Spring Security + JWT filter"]
    CTRL["REST Controllers /api/v1/**"]
    SVC["Services (business rules, @Transactional, audit)"]
    REPO["Spring Data JPA Repositories"]
    DB[("H2 (default) or MySQL")]
    LLM["Google Gemini (optional)"]
 
    U --> UI
    UI -->|"JSON + Bearer token"| SEC
    SEC --> CTRL
    CTRL --> SVC
    SVC --> REPO
    REPO --> DB
    SVC -->|"AI assistant"| LLM
```
 
### Transaction screening flow
 
```mermaid
flowchart TD
    A["POST /api/v1/transactions"] --> B["Validate DTO and apply defaults"]
    B --> C["Evaluate enabled monitoring rules"]
    C --> D["Add account profile risk (PEP, frozen / under review)"]
    D --> E{"Score"}
    E -->|"0 - 34"| F["LOW: COMPLETED"]
    E -->|"35 - 59"| G["MEDIUM: PENDING"]
    E -->|"60 - 100"| H["HIGH / CRITICAL: FLAGGED"]
    H --> I["Create alert"]
    F --> J["Save transaction, risk assessment and audit entry"]
    G --> J
    I --> J
```
 
### Investigation flow
 
```mermaid
flowchart LR
    AL["Alert OPEN"] -->|"Review"| UR["UNDER_REVIEW"]
    AL -->|"Dismiss"| DI["DISMISSED (transaction cleared)"]
    AL -->|"Escalate"| CA["Investigation case OPEN"]
    UR --> CA
    CA -->|"Escalate / recommend SAR"| SAR["ESCALATED / SAR_FILED"]
    SAR --> CL["CLOSED"]
```
 
---
 
## 🧰 Tech Stack
 
**Backend**
- Java 21
- Spring Boot 3.3.5 (Web, Data JPA, Security, Validation, Actuator)
- JWT with jjwt 0.12 (HMAC-SHA256)
- Hibernate / Spring Data JPA
- H2 (development) and MySQL (optional production database)
- JUnit 5 and MockMvc for tests
- Maven
 
**Frontend**
- React 18 with Vite
- Plain CSS in `index.css`
- Fetch-based API client with automatic token header
 
**AI**
- Google Gemini REST API (`gemini-2.0-flash` by default), optional
 
---
 
## 📁 Project Structure
 
```text
FINAUSENTRY/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/finausentry/
│       │   │   ├── config/        # SecurityConfig, CorsConfig, DataInitializer
│       │   │   ├── controller/    # REST endpoints
│       │   │   ├── dto/           # Request and response objects
│       │   │   ├── exception/     # Global error handling
│       │   │   ├── model/         # JPA entities and enums
│       │   │   ├── repository/    # Spring Data repositories
│       │   │   ├── security/      # JWT service, filter, user details
│       │   │   └── service/       # Service interfaces
│       │   │       └── impl/      # Business logic
│       │   └── resources/application.properties
│       └── test/                  # Automated tests
├── frontend/
│   ├── index.html
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/apiClient.js       # HTTP client and token handling
│       ├── components/            # Overview, Transactions, Alerts, Cases, Customers, Rules, Admin/Audit, AI, Login
│       ├── App.jsx                # Root component and state
│       └── index.css
├── database/
│   └── schema.sql                 # MySQL table definitions
├── LICENSE
└── README.md
```
 
---
 
## 🚀 Getting Started
 
### Prerequisites
 
- JDK 21
- Maven 3.9+
- Node.js 18+ and npm
- MySQL 8 (optional; the default setup uses an in-memory H2 database)
 
### 1. Start the backend
 
```bash
cd backend
mvn spring-boot:run
```
 
The API runs at `http://localhost:8080`. On first start, the application creates the tables and seeds demo users, rules, customers, accounts, transactions, alerts and cases.
 
### 2. Start the frontend
 
```bash
cd frontend
npm install
npm run dev
```
 
Open `http://localhost:5173`. Vite forwards every `/api` request to the backend on port 8080.
 
### 3. Optional: use MySQL
 
Create the schema, or let the application create it:
 
```bash
mysql -u root -p < database/schema.sql
```
 
Then in `backend/src/main/resources/application.properties`, comment out the H2 settings and uncomment the MySQL block:
 
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/finausentry_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```
 
Keep credentials in environment variables, not in the file.
 
### 4. H2 console (development only)
 
Open `http://localhost:8080/h2-console` with JDBC URL `jdbc:h2:mem:finausentry_db`, user `sa` and an empty password.
 
---
 
## 👤 Demo Accounts
 
These accounts are created by `DataInitializer` for local development only. Change or remove them before any shared or production deployment.
 
| Username | Password | Role |
|---|---|---|
| `admin` | `Admin@123` | ROLE_ADMIN |
| `analyst1` | `Analyst@123` | ROLE_FINANCIAL_ANALYST |
| `officer1` | `Officer@123` | ROLE_COMPLIANCE_OFFICER |
 
---
 
## ⚙️ Configuration
 
| Property | Default | Purpose |
|---|---|---|
| `server.port` | `8080` | HTTP port |
| `spring.datasource.url` | H2 in-memory | Database connection |
| `spring.jpa.hibernate.ddl-auto` | `update` | Schema management (use `validate` with migrations in production) |
| `finausentry.jwt.secret` | built-in value | HMAC signing key. **Override it with an environment variable** |
| `finausentry.jwt.expiration-ms` | `86400000` (24 h) | Token lifetime |
| `finausentry.ai.gemini-api-key` | empty | Enables Gemini. When empty, the built-in assistant answers |
| `finausentry.ai.gemini-model` | `gemini-2.0-flash` | Gemini model name |
 
Set secrets through environment variables, for example:
 
```bash
export FINAUSENTRY_JWT_SECRET="replace-with-a-long-random-value-of-at-least-32-bytes"
export GEMINI_API_KEY="your-key"
```
 
---
 
## 📊 Risk Scoring Engine
 
Each transaction starts at **5 points**. Enabled rules add points, account profile risk adds more, and the total is capped at **100**.
 
| Rule code | Triggers when | Points |
|---|---|---|
| `RULE-CTR-10K` | Amount is at least 10,000 | 45 |
| `RULE-STRUCTURING` | Amount is from 8,500 up to (not including) 10,000 | 35 |
| `RULE-HIGH-RISK-GEO` | Source or destination is a monitored jurisdiction (KY, PA, VG, IR, KP, SY, MM) | 30 |
| `RULE-WIRE-CHANNEL` | Transaction type is wire transfer or currency exchange | 25 |
| `RULE-VELOCITY-1H` | The source account already has 3 or more transactions in the last hour | 25 |
| KYC: PEP | Source or destination customer is a Politically Exposed Person | +20 |
| Account status | Source or destination account is FROZEN or UNDER_REVIEW | +25 |
 
| Score | Risk level | Transaction status | Alert |
|---|---|---|---|
| 0 – 34 | LOW | COMPLETED | No |
| 35 – 59 | MEDIUM | PENDING | No |
| 60 – 79 | HIGH | FLAGGED | Yes |
| 80 – 100 | CRITICAL | FLAGGED | Yes |
 
**Example:** a wire transfer of 12,000 between two domestic accounts scores 5 + 45 (CTR) + 25 (wire) = **75, HIGH**, and raises an alert.
 
When no rules are enabled, the engine falls back to two built-in checks: an amount of 10,000 or more (+45) and a wire transfer (+25).
 
---
 
## 🔐 Roles and Permissions
 
| Area | ADMIN | FINANCIAL_ANALYST | COMPLIANCE_OFFICER |
|---|:-:|:-:|:-:|
| View dashboard, transactions, alerts, cases, customers, accounts | ✅ | ✅ | ✅ |
| Screen transactions | ✅ | ✅ | ✅ |
| Triage alerts | ✅ | ✅ | ✅ |
| Create and update cases | ✅ | ✅ | ✅ |
| Create customers and accounts | ✅ | ✅ | ❌ |
| Freeze or unfreeze accounts | ✅ | ❌ | ✅ |
| Change monitoring rules | ✅ | ❌ | ❌ |
| Manage users (roles and status) | ✅ | ❌ | ❌ |
| View audit log | ✅ | ❌ | ✅ |
| Export compliance CSV reports | ✅ | ✅ | ✅ |
 
Authentication uses a stateless JWT in the `Authorization: Bearer <token>` header. Each token carries the user ID, email and role.
 
---
 
## 📡 API Reference
 
Base path: `/api/v1`. Responses use a common envelope: `{ "success": true, "message": "...", "data": ... }`.
 
### Public
 
| Method | Path | Description |
|---|---|---|
| POST | `/auth/login` | Returns a JWT for valid credentials |
| POST | `/auth/register` | Creates a user |
| GET | `/health` | Application health |
| GET | `/system/status` | System status |
 
### Authenticated
 
| Method | Path | Description |
|---|---|---|
| GET | `/auth/me` | Current user profile |
| GET | `/dashboard/summary` | Dashboard KPIs |
| GET | `/transactions` | All transactions (newest first) |
| GET | `/transactions/{id}` | One transaction |
| GET | `/transactions/suspicious` | Suspicious transactions |
| POST | `/transactions` | Screen and store a transaction |
| GET | `/alerts?status=OPEN` | Alerts, optionally filtered by status |
| GET | `/alerts/{id}` | One alert |
| PATCH | `/alerts/{id}/status` | Triage an alert |
| GET | `/cases?status=OPEN` | Cases, optionally filtered by status |
| GET | `/cases/{id}` | One case |
| POST | `/cases` | Open a case (ANALYST, OFFICER, ADMIN) |
| PATCH | `/cases/{id}` | Update status, findings, priority or SAR recommendation |
| GET | `/customers` | Customer KYC profiles |
| POST | `/customers` | Create a customer (ADMIN, ANALYST) |
| GET | `/accounts` | Accounts |
| POST | `/accounts` | Create an account (ADMIN, ANALYST) |
| PATCH | `/accounts/{id}/status` | Change account status (ADMIN, OFFICER) |
| GET | `/risk-assessments` | Stored risk assessments |
| GET | `/rules` | Monitoring rules |
| PATCH | `/rules/{id}` | Update a rule (ADMIN) |
| POST | `/ai/chat` | Ask the AML assistant |
| GET | `/reports/summary` | Compliance summary (ADMIN, ANALYST, OFFICER) |
| GET | `/reports/export/transactions.csv` | Transaction CSV export |
| GET | `/reports/export/cases.csv` | Case and SAR CSV export |
 
### Administration
 
| Method | Path | Description |
|---|---|---|
| GET | `/users` | List users (ADMIN) |
| PATCH | `/users/{id}/role` | Change a user's role (ADMIN) |
| PATCH | `/users/{id}/status` | Activate or deactivate a user (ADMIN) |
| GET | `/audit` | Recent audit log (ADMIN, COMPLIANCE_OFFICER) |
 
### Example: screen a transaction
 
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"analyst1","password":"Analyst@123"}' | jq -r '.data.token')
 
curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
        "sourceAccount": "ACC-CH-449102",
        "destinationAccount": "ACC-KY-882310",
        "sourceCountry": "CH",
        "destinationCountry": "KY",
        "amount": 84500.00,
        "currency": "USD",
        "transactionType": "WIRE_TRANSFER"
      }'
```
 
---
 
## 🧪 Running Tests
 
```bash
cd backend
mvn test
```
 
The suite covers context loading, JWT generation and validation, high-risk wire detection and alert creation, clean payments, dashboard metrics, the AI assistant, 401 and 403 responses, admin-only CSV export, and PEP risk assessment.
 
---
 
## ⚠️ Known Limitations
 
This is a learning and prototype project. It is not ready for production use. Known gaps:
 
- Public registration accepts a role from the client. Registration should always create a basic role.
- Transaction, dashboard and AI endpoints are reachable without authentication.
- A default JWT signing secret is present in the source. It must be overridden.
- The H2 console is enabled and frame protection is disabled.
- Amounts are not converted to a common currency before threshold checks.
- Sanctions screening is limited to a fixed list of jurisdictions.
- The schema is managed by `ddl-auto=update`; no migration tool is used.
 
---
 
## 🗺️ Roadmap
 
- [ ] Lock down public endpoints and fix role assignment at registration
- [ ] Move secrets to environment variables and remove the default JWT secret
- [ ] Add Flyway migrations and switch to schema validation
- [ ] Add currency conversion before rule evaluation
- [ ] Add refresh tokens and server-side token revocation
- [ ] Add React component tests and end-to-end tests
- [ ] Add pagination and filtering to list endpoints
- [ ] Explore a machine-learning model that complements the explainable rules
 
---
 
## 📄 License
 
This project is released under the terms of the [LICENSE](LICENSE) file.
 
---
 
<p align="center">
  <strong>FINAUSENTRY</strong><br/>
  Detect Financial Threats. Analyze Risk. Protect Financial Trust.
</p>
 
