# Inventory Management System

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=for-the-badge&logo=openjdk)
![Go](https://img.shields.io/badge/Go-1.21%2B-00ADD8?style=for-the-badge&logo=go)
![Vue.js](https://img.shields.io/badge/Vue.js-3.x-4FC08D?style=for-the-badge&logo=vue.js)
![Docker](https://img.shields.io/badge/Docker-Enabled-2496ED?style=for-the-badge&logo=docker)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-336791?style=for-the-badge&logo=postgresql)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

A production-grade, microservices-based Inventory Management System featuring a modern Vue.js frontend and a dual-backend architecture (Java/Spring Boot and Go/Gin). Designed for scalability, performance, and flexibility.

## 🚀 Overview

The Inventory Management System provides a robust solution for tracking products, managing stock levels across multiple locations, checking supplier performance, and automating purchase orders.

**Key Differentiator:** This system uniquely allows you to run **Java** and **Go** backends simultaneously or independently, enabling you to leverage the specific strengths of each ecosystem (e.g., Go for high-conformance API gateways, Java for complex enterprise business logic).

## 🏗️ Architecture

The system is containerized using Docker, orchestrating the following services:

| Service | TechnologyStack | Port | Description |
|---------|----------------|------|-------------|
| **Frontend** | Vue.js 3, TypeScript, Tailwind CSS | `3000` | Responsive SPA for user interaction. |
| **Backend A** | Go (Gin Framework) | `8000` | High-performance, low-latency REST API. |
| **Backend B** | Java (Spring Boot 3) | `8080` | Enterprise-grade, feature-rich REST API. |
| **Database** | PostgreSQL 15 | `5432` | Relational data persistence with advanced indexing. |

```mermaid
graph TD
    Client[Web Client / Mobile] --> FE[Vue.js Frontend]
    FE -->|API Requests| BG[Go Backend :8000]
    FE -->|API Requests| BJ[Java Backend :8080]
    BG --> DB[(PostgreSQL)]
    BJ --> DB
```

*(Note: In a typical production setup, an Nginx reverse proxy would unify these endpoints.)*

## ✨ Key Features

### 📦 Core Inventory
- **Product Lifecycle:** Create, update, soft-delete, and track products with multi-attribute support (SKU, barcode, dimensions).
- **Stock Movements:** Complete audit trail of all inventory changes (adjustments, transfers, reception).
- **Multi-Location:** Manage stock across different warehouses and retail stores.

### 🏢 Business Operations
- **Purchase Orders:** Automate restocking with supplier-specific pricing and order workflows.
- **Supplier Management:** Track supplier performance and contact details.
- **Low Stock Alerts:** Configurable reorder points that trigger notifications.

### 🛡️ Security & Access
- **RBAC:** Granular Role-Based Access Control (Admin, Manager, User, Read-Only).
- **Authentication:** Secure JWT (JSON Web Token) authentication with session management.
- **Audit Logging:** Detailed logs of all critical system actions.

## 🛠️ Getting Started

### Prerequisites
- [Docker](https://docs.docker.com/get-docker/) and [Docker Compose](https://docs.docker.com/compose/install/)

### Quick Start (Recommended)

Run the entire stack with a single command:

```bash
git clone <repository-url>
cd inventory-system
docker-compose up -d --build
```

Access the services:
- **Frontend Dashboard:** [http://localhost:3000](http://localhost:3000)
- **Go API Swagger:** [http://localhost:8000/swagger/index.html](http://localhost:8000/swagger/index.html)
- **Java API Swagger:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

**Default Credentials:**
- **Username:** `admin`
- **Password:** `admin123`
*(Please change these immediately in a production environment)*

### Manual / Modular Setup

You can run specific components if you only need part of the stack.

**Run only Go Backend & Frontend:**
```bash
docker-compose up -d postgres pgadmin backend-go frontend
```

**Run only Java Backend & Frontend:**
```bash
docker-compose up -d postgres pgadmin backend-java frontend
```

## 💻 Development Setup

### Java Backend
Located in `backend-java`. Requires JDK 17+.
```bash
cd backend-java
./mvnw clean install
./mvnw spring-boot:run
```

### Go Backend
Located in `backend-go`. Requires Go 1.21+.
```bash
cd backend-go
go mod tidy
go run main.go
```

### Vue.js Frontend
Located in `frontend-vue`. Requires Node.js 18+.
```bash
cd frontend-vue
npm install
npm run dev
```

## 📚 API Documentation

Both backends provide comprehensive, interactive API documentation.

- **Go Backend:** Uses Swagger/OpenAPI. Accessible at `/swagger/index.html`.
- **Java Backend:** Uses SpringDoc/Swagger UI. Accessible at `/swagger-ui.html`.

## 🤝 Contributing

1. Fork the repository.
2. Create your feature branch (`git checkout -b feature/AmazingFeature`).
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`).
4. Push to the branch (`git push origin feature/AmazingFeature`).
5. Open a Pull Request.

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.
