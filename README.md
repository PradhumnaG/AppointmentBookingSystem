# 🏥 Appointment Booking Microservices System

> **Developer:** Pradhumna Gaudel | Java Backend Developer  
> **Stack:** Spring Boot 3 · Spring Cloud · Netflix Eureka · JWT · Redis · Docker · AWS EC2  
> **Timeline:** Jan 2025 – Jun 2025

---

## 🏗 Architecture Overview

```
Client
  └─► API Gateway (8080)  ◄──── JWT Validation, Rate Limiting, Routing
        ├─► user-service        (8081) — Auth, JWT issuance, RBAC
        ├─► doctor-service      (8082) — Doctor profiles, time slots
        ├─► appointment-service (8083) — Book/manage appointments
        └─► notification-service(8084) — Email alerts, retry scheduler

Infrastructure:
  ├── Netflix Eureka       (8761) — Service Discovery
  ├── MySQL 8              (3306) — Primary DB
  └── Redis 7              (6379) — Cache (10-min TTL)
```

---

## 📂 Project Structure

```
appointment-booking-system/
├── docker-compose.yml          ← One-command startup
├── init.sql                    ← DB schema + seed data
├── .gitlab-ci.yml              ← Full CI/CD pipeline
│
├── eureka-server/              ← Service registry
├── api-gateway/                ← Spring Cloud Gateway + JWT filter
├── user-service/               ← Auth, Registration, RBAC
├── doctor-service/             ← Doctors, time slots management
├── appointment-service/        ← Booking engine (Feign clients)
└── notification-service/       ← Email sender + retry scheduler
```

---

## 🚀 Quick Start

### Prerequisites
- Java 17+, Maven 3.9+, Docker & Docker Compose

### Option 1 — Docker Compose (recommended)

```bash
git clone <repo-url>
cd appointment-booking-system

# Start everything
docker-compose up --build -d

# Verify all services running
docker-compose ps
```

| Service             | URL                              |
|---------------------|----------------------------------|
| Eureka Dashboard    | http://localhost:8761            |
| API Gateway         | http://localhost:8080            |
| User Service Swagger| http://localhost:8081/swagger-ui |
| Doctor Swagger      | http://localhost:8082/swagger-ui |
| Appointment Swagger | http://localhost:8083/swagger-ui |

### Option 2 — Run Locally

```bash
# 1. Start MySQL + Redis
docker-compose up mysql redis -d

# 2. Start Eureka
cd eureka-server && mvn spring-boot:run &

# 3. Start all services (in separate terminals)
cd user-service        && mvn spring-boot:run &
cd doctor-service      && mvn spring-boot:run &
cd appointment-service && mvn spring-boot:run &
cd notification-service && mvn spring-boot:run &

# 4. Start Gateway last
cd api-gateway && mvn spring-boot:run
```

---

## 🔐 Authentication Flow

```
POST /api/auth/register  →  Create account → returns JWT
POST /api/auth/login     →  Login         → returns JWT

# All subsequent requests:
Authorization: Bearer <jwt_token>
```

### Roles & Access
| Role      | Permissions                                           |
|-----------|-------------------------------------------------------|
| `PATIENT` | Book/cancel own appointments, view own profile        |
| `DOCTOR`  | View assigned appointments, mark completed            |
| `ADMIN`   | Full access — manage users, doctors, all appointments |

---

## 📡 API Reference

### Auth
```
POST /api/auth/register        — Register (PATIENT / DOCTOR / ADMIN)
POST /api/auth/login           — Login, receive JWT
```

### Users  `[JWT Required]`
```
GET  /api/users/profile        — Own profile
PUT  /api/users/profile        — Update name/phone
PUT  /api/users/profile/password — Change password
GET  /api/users/admin/all      — [ADMIN] List all users
```

### Doctors  `[public GET, JWT for POST/PUT]`
```
GET  /api/doctors/public/available           — All available doctors
GET  /api/doctors/public/specializations     — List specializations
GET  /api/doctors/public/by-specialization?specialization=Cardiology
GET  /api/doctors/public/{id}                — Doctor detail
GET  /api/doctors/public/{id}/slots?date=2025-06-15  — Available slots
POST /api/doctors                            — [ADMIN] Create doctor
PUT  /api/doctors/{id}                       — Update doctor
POST /api/doctors/slots                      — Create single slot
POST /api/doctors/slots/bulk                 — Bulk generate slots
```

### Appointments  `[JWT Required]`
```
POST /api/appointments                        — Book appointment
GET  /api/appointments/my                     — My appointments
GET  /api/appointments/doctor/{doctorId}      — Doctor's appointments
GET  /api/appointments/{id}                   — Get by ID
PUT  /api/appointments/{id}/status            — Update status
GET  /api/appointments/status/{status}        — [ADMIN] By status
```

---

## 🧪 Sample Request Flow

### 1. Register a Patient
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "Password@123",
    "role": "PATIENT",
    "phone": "9876543210"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"john@example.com","password":"Password@123"}'
# → {"accessToken": "eyJhbG..."}
```

### 3. Book Appointment
```bash
curl -X POST http://localhost:8080/api/appointments \
  -H "Authorization: Bearer eyJhbG..." \
  -H "Content-Type: application/json" \
  -d '{"doctorId": 1, "slotId": 5, "reason": "Routine checkup"}'
```

---

## ⚡ Performance Features

| Feature | Implementation | Gain |
|---------|---------------|------|
| Redis Caching | `@Cacheable` on doctors, slots, user profiles (10-min TTL) | **30% DB fetch reduction** |
| DB Indexing | Composite indexes on `(doctor_id, slot_date)`, `patient_id`, `status` | Fast filtered queries |
| Connection Pooling | HikariCP (max 10 connections) | No connection starvation |
| Load Testing | JMeter test plan targeting all critical endpoints | **20% latency reduction, P95 ≤ 250ms** |
| Stateless Auth | JWT — no session storage needed | Horizontal scaling friendly |

---

## 🔄 CI/CD Pipeline (GitLab)

```
git push main
    │
    ▼
[Build]   mvn clean package -DskipTests  (all 6 services in parallel)
    │
    ▼
[Test]    mvn test  (JUnit + Mockito)
    │
    ▼
[Docker]  docker build → push to GitLab Registry
    │
    ▼
[Deploy]  SSH to AWS EC2 → docker-compose pull && up -d
```

---

## 🧪 Running Tests

```bash
# All services
for dir in user-service appointment-service; do
  cd $dir && mvn test && cd ..
done

# Single service
cd user-service && mvn test
```

---

## 🐳 Docker Commands

```bash
docker-compose up --build     # Build and start all
docker-compose down -v        # Stop and remove volumes
docker-compose logs -f api-gateway user-service   # Tail logs
docker stats                  # Resource usage
```

---

## 🌍 Environment Variables

| Variable                  | Default                              | Description          |
|---------------------------|--------------------------------------|----------------------|
| `JWT_SECRET`              | `MyS3cr3t...`                        | JWT signing key (256-bit) |
| `SPRING_DATASOURCE_URL`   | `jdbc:mysql://localhost:3306/...`    | MySQL connection     |
| `SPRING_REDIS_HOST`       | `localhost`                          | Redis host           |
| `EUREKA_URI`              | `http://localhost:8761/eureka`       | Eureka server        |
| `MAIL_HOST`               | `smtp.gmail.com`                     | SMTP for emails      |
| `AWS_EC2_HOST`            | —                                    | GitLab CI deploy target |

---

## 📦 Tech Stack Summary

| Layer          | Technology                              |
|----------------|-----------------------------------------|
| Language       | Java 17 (Streams, Multithreading)       |
| Framework      | Spring Boot 3.2, Spring Cloud 2023      |
| Security       | Spring Security, JWT (JJWT 0.11)        |
| Service Mesh   | Netflix Eureka, Spring Cloud Gateway    |
| Inter-service  | OpenFeign with fallback (circuit breaker)|
| Persistence    | Spring Data JPA, Hibernate, MySQL 8     |
| Caching        | Redis 7 (Spring Cache abstraction)      |
| Containerization| Docker, Docker Compose                 |
| CI/CD          | GitLab CI/CD → AWS EC2                 |
| API Docs       | SpringDoc OpenAPI (Swagger UI)          |
| Testing        | JUnit 5, Mockito                        |
| Build          | Maven 3.9                              |
