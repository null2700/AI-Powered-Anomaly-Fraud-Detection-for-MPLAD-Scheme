# AI-Powered Anomaly & Fraud Detection for MPLAD Scheme (Local Version)

A beginner-friendly, full-stack web application built with **Java (Spring Boot)**, **Python (FastAPI + Scikit-Learn Isolation Forest)**, **MySQL**, and **React (Vite)**—designed to run completely locally without Docker or AWS.

---

## 1. Architecture & How Everything Connects

```
[ React Frontend ]  --->  HTTP + JWT (port 5173 -> 8080)  --->  [ Spring Boot Backend ]
                                                                     |          |
                             HTTP JSON (port 8080 -> 8000) <---------+          +---> JDBC / JPA (port 3306)
                                     |                                                   |
                                     v                                                   v
                        [ Python FastAPI + ML ]                                   [ MySQL Database ]
                        (IsolationForest Model)                                   (mplad_fraud_db)
```

1. **User logs in** on React (`http://localhost:5173`).
2. **Spring Boot (`http://localhost:8080`)** checks MySQL (`users` table), creates a **JWT token** with the user's role (`ROLE_AUDITOR` or `ROLE_OFFICER`), and sends it back.
3. When a user uploads a **CSV sheet**:
   - `CsvBatchValidationService` uses an **`ExecutorService`** thread pool to validate rows in parallel and catches bad data with **`MalformedRecordException`**.
   - Valid rows are saved to **MySQL** (`mplad_works`), and duplicate `bill_number`s are flagged using **Java Streams + `Map`**.
   - `AiClientService` sends those works to **Python FastAPI (`http://localhost:8000/predict-batch`)**, where **Scikit-Learn `IsolationForest`** checks cost spikes, delayed milestones, and suspicious vendor patterns.
4. **Scheduled Audit (`@Scheduled`)**: `AuditSchedulerService` periodically re-scans all records and writes `AuditAlert` and `AuditRunLog` entries.

---

## 2. Folder & File Guide

### `database/` (MySQL)
- `schema.sql` — SQL statements to create `mplad_fraud_db` and the 6 tables.
- `seed_data.sql` — Optional sample constituencies & vendors (Spring Boot also auto-seeds on startup).

### `ai-service/` (Python FastAPI + Scikit-Learn)
- `model.py` — Trains a Scikit-Learn `IsolationForest` model on `(cost_ratio, delay_days, vendor_work_count)` and returns `is_anomaly`, `anomaly_score`, and human-readable `reason`.
- `main.py` — FastAPI server on port `8000` exposing `/health`, `/predict`, and `/predict-batch`.
- `requirements.txt` — Python dependencies.

### `backend/` (Java 17 + Spring Boot)
- `pom.xml` — Maven dependencies (Web, JPA, Security, MySQL Driver, JJWT).
- `src/main/resources/application.properties` — Local MySQL username/password, port `8080`, JWT secret, and Python AI URL (`http://localhost:8000`).
- `entity/` — Database tables mapped as Java classes (`User`, `Constituency`, `Vendor`, `MpladWork`, `AuditAlert`, `AuditRunLog`).
- `repository/` — Spring Data JPA interfaces + JPQL `JOIN` and `GROUP BY` queries (`MpladWorkRepository`).
- `exception/` — Custom `MalformedRecordException`, `ResourceNotFoundException`, and `GlobalExceptionHandler`.
- `security/` — `JwtUtil`, `JwtFilter`, `CustomUserDetailsService`, and `SecurityConfig` (RBAC: Auditors vs Officers).
- `service/`
  - `CsvBatchValidationService.java` — `ExecutorService` parallel CSV validation + duplicate checks + AI call.
  - `AnalyticsService.java` — Java **Streams API**, **`Map`**, and **`PriorityQueue`** for KPI totals, constituency grouping, and top risky works.
  - `AiClientService.java` — `RestTemplate` client calling Python FastAPI.
  - `AuditSchedulerService.java` — `@Scheduled` background audit job + manual audit + alert resolution.
  - `AuthService.java` — Login & registration.
- `controller/` — REST endpoints (`AuthController`, `WorkController`, `AuditController`).
- `config/DataInitializer.java` — Seeds default users (`auditor`/`auditor123`, `officer`/`officer123`) and sample works automatically if DB is empty.

### `frontend/` (React + Vite)
- `src/api.js` — `fetch` helper that attaches the JWT token to requests.
- `src/components/Login.jsx` — Login screen with 1-click demo buttons.
- `src/components/Dashboard.jsx` — KPIs, Constituency Breakdown, and Top Risky Works.
- `src/components/UploadSheet.jsx` — CSV upload form showing parallel validation & AI results.
- `src/components/WorksTable.jsx` — Filterable list of all works & flags.
- `src/components/AuditAlerts.jsx` — Auditor-only Run Audit & Resolve buttons + Run History.

### `sample-data/`
- `mplad_works_sample.csv` — Ready-to-upload CSV containing normal works, a cost spike, a delayed milestone, a duplicate bill, and repeated vendor entries.
- `mplad_works_with_errors.csv` — CSV with intentional bad rows to test `MalformedRecordException`.

---

## 3. How to Run Locally (Step by Step)

### Step 1: MySQL Setup
1. Make sure MySQL Server is running on `localhost:3306`.
2. Update `spring.datasource.username` and `spring.datasource.password` in `backend/src/main/resources/application.properties` if your MySQL password is not `root`.
3. (Optional) Run `database/schema.sql` in MySQL Workbench. *(Spring Boot will also auto-create the database and tables on first run.)*

### Step 2: Start Python AI Microservice (Port 8000)
```powershell
cd ai-service
python -m pip install -r requirements.txt
python -m uvicorn main:app --reload --port 8000
```
Check in browser: `http://localhost:8000/health`

### Step 3: Start Spring Boot Backend (Port 8080)
> **Note:** Spring Boot 3.2 requires **JDK 17+** and **Maven**.
> If `java -version` shows Java 8, set `JAVA_HOME` to a JDK 17 folder before running Maven (for example, your IDE's JBR or an installed JDK 17).
```powershell
cd backend
mvn spring-boot:run
```

### Step 4: Start React Frontend (Port 5173)
```powershell
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173` and log in using the quick demo buttons:
- **Auditor (`auditor` / `auditor123`)**: Full access (upload CSVs, run audits, resolve alerts).
- **Officer (`officer` / `officer123`)**: Can view dashboards and upload CSVs, but cannot resolve alerts or trigger audits (RBAC enforced).
