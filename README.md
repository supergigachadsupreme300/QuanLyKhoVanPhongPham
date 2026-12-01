# Quản Lý Kho Văn Phòng Phẩm (Office Supplies Inventory Management)

## Project Structure

```
.
├── frontend/          # Java Swing/JFrame Desktop Application
│   ├── src/main/java/com/quanlykhov/ui/
│   ├── src/main/resources/
│   └── pom.xml
├── backend/           # Java Backend Service
│   ├── src/main/java/com/quanlykhov/api/
│   ├── src/main/java/com/quanlykhov/dao/
│   ├── src/main/resources/
│   └── pom.xml
├── database/          # Database Scripts
│   └── sql/
├── pom.xml            # Parent Maven Configuration
└── README.md
```

## Setup Instructions

### Prerequisites
- Java 11+
- Maven 3.6+
- MySQL/SQL Server

### Database Setup
1. Navigate to `database/sql/`
2. Run the initialization scripts

### Run Frontend
```bash
cd frontend
mvn clean install
mvn exec:java
```

### Run Backend
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

## Run with Docker (full stack)

Prerequisites: Docker Desktop.

```bash
# Build and start all services (MySQL + backend + frontend)
docker compose up -d --build

# Check status
docker compose ps

# View logs
docker compose logs -f backend
```

Endpoints:
- Backend API: http://localhost:8080/api
- MySQL: localhost:3306 (root / root)
- Frontend (Swing via noVNC): http://localhost:6080

Stop:
```bash
docker compose down        # keep data
docker compose down -v     # remove data volume
```

## Team Members
- Trần Văn Quý - 3124410296
- Huỳnh Tấn Phát - 3122410292
- Lê Thị Phương Trinh - 3123480082
- Nguyễn Anh Thơ - 3123480069
- Phan Thế Bảo - 3124410017

## Features
- Inventory management
- Product tracking
- Stock reports
