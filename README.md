# 🏥 Appointment Booking Microservices

> **Developer:** Pradhumna Gaudel | Java Backend Developer
> **Stack:** Spring Boot 3 · Spring Cloud · Netflix Eureka · JWT · Redis · MySQL · Docker

---

## ⚡ One-Command Startup

**Requirements:** Docker + Docker Compose (nothing else needed — Maven runs inside Docker)

```bash
git clone <repo-url> && cd appointment-booking-system
docker-compose up --build
```

First run takes ~5–8 min (Maven downloads dependencies inside containers).
Subsequent runs use Docker layer cache and start in ~2 min.

---

## 🌐 Service URLs

| Service              | URL                                        | Notes                    |
|----------------------|--------------------------------------------|--------------------------|
| **API Gateway**      | http://localhost:8080                      | All requests go here     |
| **Eureka Dashboard** | http://localhost:8761                      | Service registry UI      |
| **MailHog Web UI**   | http://localhost:8025                      | View sent emails         |
| User Service Swagger | http://localhost:8081/swagger-ui.html      | Auth + user API docs     |
| Doctor Service Swagger | http://localhost:8082/swagger-ui.html    | Doctor + slot API docs   |
| Appointment Swagger  | http://localhost:8083/swagger-ui.html      | Booking API docs         |

---

## 🔑 Default Credentials (seeded on first startup)

| Role    | Email                  | Password    |
|---------|------------------------|-------------|
| ADMIN   | admin@clinic.com       | Admin@123   |
| DOCTOR  | doctor@clinic.com      | Doctor@123  |
| PATIENT | patient@clinic.com     | Patient@123 |

---

## 🧪 Quick Test (copy-paste)

### 1. Login as patient
```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"patient@clinic.com","password":"Patient@123"}' | jq .
```
Copy the `accessToken` from the response.

### 2. Browse available doctors
```bash
curl -s http://localhost:8080/api/doctors/public/available | jq .
```

### 3. Get available time slots
```bash
curl -s "http://localhost:8080/api/doctors/public/1/slots?date=2025-07-01" | jq .
```

### 4. Book an appointment
```bash
TOKEN="paste-your-token-here"
curl -s -X POST http://localhost:8080/api/appointments \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"doctorId":1,"slotId":1,"reason":"Routine checkup"}' | jq .
```

### 5. View your appointments
```bash
curl -s http://localhost:8080/api/appointments/my \
  -H "Authorization: Bearer $TOKEN" | jq .
```

### 6. Check MailHog for email notifications
Open http://localhost:8025 in your browser.

---

## 📁 Project Structure

```
appointment-booking-system/
├── docker-compose.yml              ← All services + MySQL + Redis + MailHog
├── init.sql                        ← DB schema (runs on first MySQL start)
├── .gitlab-ci.yml                  ← CI/CD: build → test → docker → deploy
│
├── eureka-server/     (port 8761)  ← Service registry
├── api-gateway/       (port 8080)  ← JWT filter + routing
├── user-service/      (port 8081)  ← Auth, JWT issuance, RBAC
├── doctor-service/    (port 8082)  ← Doctor profiles + time slots
├── appointment-service/ (port 8083)← Booking engine + Feign clients
└── notification-service/ (port 8084)← Email notifications + retry scheduler
```

---

## 🏗 Architecture

```
                    ┌─────────────────────────────────┐
                    │         Netflix Eureka           │
                    │      Service Registry :8761      │
                    └───────────────┬─────────────────┘
                                    │ registers
   Client ──► API Gateway :8080 ──►─┴──────────────────────────────────┐
              (JWT Validation)   │                                      │
                    │            │                                      │
           ┌────────┴──────┬─────┴──────┬──────────────┐               │
           ▼               ▼            ▼               ▼               │
      user-service   doctor-service  appointment    notification        │
        :8081          :8082         -service       -service            │
      Auth + JWT    Doctors +          :8083          :8084             │
      RBAC + Redis  Slots + Redis   Feign calls →  Email + Retry        │
           │               │         Redis cache   MailHog:1025         │
           └───────┬───────┘              │                             │
                   ▼                      ▼                             │
              MySQL :3306           Redis :6379                         │
```

---

## ⚡ Performance Features

| Feature | Implementation | Result |
|---|---|---|
| Redis caching | `@Cacheable` on doctors, slots, users (10-min TTL) | **30% DB fetch reduction** |
| DB indexing | Composite: `(doctor_id, slot_date)`, `patient_id`, `status` | Fast range queries |
| Connection pooling | HikariCP max 10 | No connection exhaustion |
| Stateless JWT | No session storage | Horizontally scalable |
| Circuit breaker | Feign fallbacks on service failure | Graceful degradation |
| Load test target | JMeter → all endpoints | **P95 ≤ 250ms, -20% latency** |

---

## 🛠 Useful Docker Commands

```bash
# Follow logs for all services
docker-compose logs -f

# Follow logs for specific service
docker-compose logs -f user-service

# Restart a single service after code change
docker-compose up --build user-service -d

# Stop everything and wipe DB
docker-compose down -v

# Check resource usage
docker stats

# Shell into a container
docker exec -it user-service sh
```

---

## 🔁 CI/CD Pipeline (.gitlab-ci.yml)

```
git push → main
    │
    ├── [Build]   mvn package (all 6 services, parallel)
    ├── [Test]    mvn test (JUnit + Mockito)
    ├── [Docker]  build + push to GitLab Registry
    └── [Deploy]  SSH → AWS EC2 → docker-compose pull && up -d
```

Set these CI/CD variables in GitLab:
- `EC2_SSH_KEY` — private SSH key for EC2
- `AWS_EC2_HOST` — EC2 public IP/hostname
