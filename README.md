<div align="center">

# 🛕 Devotee Connect
### Shree Mahakaleshwar Temple — Digital Management System

A full-stack, microservice-based temple management platform for Darshan Pass booking, Aarti & Pooja reservations, accommodation, donations, and secure online payments.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.14-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18.2-61DAFB?logo=react&logoColor=black)
![.NET](https://img.shields.io/badge/.NET-10-512BD4?logo=dotnet&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![Razorpay](https://img.shields.io/badge/Payments-Razorpay-0C2451?logo=razorpay&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

</div>

---

## 📖 About The Project

**Devotee Connect** is a CDAC final-year project that digitizes core temple operations for **Shree Mahakaleshwar Temple**. Devotees can book Darshan Passes, reserve Aarti seats, schedule Poojas, book accommodation, and make donations — all with secure Razorpay payments and real-time admin oversight.

The system is built as **four independent, communicating services** rather than one monolith, mirroring how real-world temple/enterprise systems separate concerns for scalability and maintainability.

---

## 🏗️ Architecture

```
┌─────────────────────┐        ┌──────────────────────────┐
│   React Frontend     │──────▶│   Main Application         │
│   (Vite, port 5173)  │◀──────│   Spring Boot, port 8080   │
└─────────────────────┘        │   • Auth (JWT) & RBAC      │
          │                    │   • Bookings & Donations   │
          │                    │   • Admin Dashboard         │
          │                    └───────────┬────────────────┘
          │                                │  internal API key
          │                                ▼
          │                    ┌──────────────────────────┐
          └───────────────────▶│   Payment Service           │
                                │   Spring Boot, port 8081   │
                                │   • Razorpay order/verify   │
                                │   • Revenue stats           │
                                └───────────┬────────────────┘
                                            │  fire-and-forget logs
                                            ▼
                                ┌──────────────────────────┐
                                │   Logging Service           │
                                │   .NET 10, port 5050       │
                                │   • Serilog + SQLite        │
                                └──────────────────────────┘
```

| Service | Tech | Port | Responsibility |
|---|---|---|---|
| **Frontend** | React 18 + Vite | `5173` | Devotee & Admin UI |
| **Main App** | Spring Boot 3.5 | `8080` | Auth, bookings, donations, dashboard |
| **Payment Service** | Spring Boot 3.5 | `8081` | Razorpay integration, revenue stats |
| **Logging Service** | .NET 10 | `5050` | Centralized structured logging |

Services talk to each other over REST, secured with a shared **internal API key** for machine-to-machine calls and **JWT** for user-facing calls.

---

## ✨ Key Features

🔐 **Secure Authentication** — JWT-based login with role hierarchy (`USER` → `ADMIN` → `SUPER_ADMIN`)
✅ **Admin Approval Workflow** — new admin signups require Super Admin approval before login
🙏 **Darshan Pass Booking** — slot-based booking with capacity control
🪔 **Aarti Reservations** — including Bhasma Aarti with daily seat-capacity limits
🕉️ **Pooja Booking** — schedule temple poojas online
🏨 **Accommodation Booking** — room booking with check-in/check-out tracking
💰 **Donations** — with PAN-threshold handling and receipt generation
💳 **Razorpay Payments** — unified checkout flow for every booking type
📊 **Admin Dashboard** — live stats: bookings, revenue, occupancy, pending confirmations
📧 **Email OTP** — forgot-password flow via Gmail SMTP
📝 **Centralized Logging** — every request/response logged to a dedicated .NET microservice

---

## 🛠️ Tech Stack

**Backend**
- Java 21, Spring Boot 3.5 (Web, Data JPA, Security, Validation, Actuator)
- MySQL 8 with Hibernate
- JWT (`jjwt`) for stateless auth
- ModelMapper for DTO mapping
- Razorpay Java SDK for payments

**Logging Microservice**
- .NET 10, ASP.NET Core Web API
- Serilog (console + rolling file sink)
- EF Core with SQLite

**Frontend**
- React 18 + Vite
- React Router DOM
- Axios

---

## 🚀 Getting Started

### Prerequisites

| Tool | Version |
|---|---|
| JDK | 21+ |
| Maven | 3.8+ |
| Node.js | 18+ |
| .NET SDK | 10 |
| MySQL | 8.0+ |

### 1️⃣ Clone the repository

```bash
git clone https://github.com/Kunalpawar78/DEVOTEE-CONNECT.git
cd DEVOTEE-CONNECT
```

### 2️⃣ Set up MySQL

Two databases are auto-created on first run if they don't exist — just make sure MySQL is running and the credentials in each `application.properties` match your local setup:

```properties
spring.datasource.username=root
spring.datasource.password=<your-mysql-password>
```

### 3️⃣ Start the Payment Service (port 8081)

```bash
cd MahakalTemplePaymentService
./mvnw spring-boot:run
```

### 4️⃣ Start the Main Application (port 8080)

```bash
cd MahakalTempleManagement
./mvnw spring-boot:run
```

> A default **Super Admin** account is seeded automatically on first startup — see `application.properties` for credentials.

### 5️⃣ Start the Logging Service (port 5050)

```bash
cd MS.NET/MahakalLoggingService
dotnet run
```

### 6️⃣ Start the Frontend (port 5173)

```bash
cd frontend
npm install
npm run dev
```

### 7️⃣ Open the app

Visit **http://localhost:5173** 🎉

> ⚠️ **Startup order matters:** MySQL → Payment Service → Main App → Logging Service → Frontend.
> The Main App and Payment Service both degrade gracefully if the Logging Service or each other are briefly unreachable, so a slightly different order won't crash anything — but this order avoids any startup warnings.

---

## 📁 Project Structure

```
DEVOTEE-CONNECT/
├── MahakalTempleManagement/     # Main Spring Boot service (auth, bookings, admin)
├── MahakalTemplePaymentService/ # Razorpay payment microservice
├── MS.NET/MahakalLoggingService/# .NET centralized logging microservice
└── frontend/                    # React + Vite devotee & admin UI
```

---

## 🔒 Security Notes

- Passwords are hashed with Spring Security's `PasswordEncoder` — never stored in plaintext.
- Inter-service calls (e.g. revenue stats, booking confirmation) are authenticated via a shared `X-Internal-Api-Key` header, separate from user-facing JWTs.
- `application.properties` in this repo contains **local development credentials only**. For any real deployment, move secrets (DB password, JWT secret, mail password, Razorpay keys) into environment variables.

---

## 🤝 Contributing

This is an academic project built for CDAC. Suggestions and pull requests are welcome — feel free to open an issue to discuss what you'd like to change.

---

## 📄 License

Distributed under the MIT License.

---

<div align="center">

**Built with 🙏 for Shree Mahakaleshwar Temple**

</div>
