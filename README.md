<p align="center">
  <img src="https://img.icons8.com/3d-fluency/94/lock-2.png" width="80" alt="SecureVault Logo"/>
</p>

<h1 align="center">SecureVault</h1>

<p align="center">
  <strong>Encrypted Password & Notes Manager</strong><br>
  <em>AES-256-GCM encrypted · JWT authenticated · Locally hosted · Encrypted at rest</em>
</p>

<p align="center">
  <a href="https://github.com/WhileTrueBlackObelizk/securevault/actions/workflows/ci.yml"><img src="https://github.com/WhileTrueBlackObelizk/securevault/actions/workflows/ci.yml/badge.svg" alt="CI"/></a>
  <img src="https://img.shields.io/badge/Java-17+-orange?style=flat-square&logo=openjdk" alt="Java 17+"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?style=flat-square&logo=spring-boot" alt="Spring Boot 3.2"/>
  <img src="https://img.shields.io/badge/License-MIT-blue?style=flat-square" alt="MIT License"/>
  <img src="https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square&logo=apache-maven" alt="Maven"/>
</p>

---

## Overview

SecureVault is a self-hosted password and notes manager that encrypts every entry with **AES-256-GCM** before it reaches the database. It runs entirely on your machine — no cloud, no third-party access, no telemetry.

Built as a full-stack Spring Boot application with a modern dark-themed SPA frontend, it demonstrates clean architecture, security best practices, and production-grade Java development.

---

## Features

| Feature | Description |
|---|---|
| 🔐 **AES-256-GCM Encryption** | The content of every entry is encrypted with a unique IV — identical plaintext produces different ciphertext |
| 🎫 **JWT Authentication** | Stateless auth with HMAC-signed tokens (24h expiry) |
| 🔒 **BCrypt Password Hashing** | 12-round BCrypt for user passwords — never stored in plain text |
| 📂 **Category Organization** | Passwords, Notes, Cards, Identity — with instant filtering |
| 🎨 **Modern Dark UI** | Glassmorphism design, smooth animations, fully responsive |
| 🐳 **Docker Ready** | Multi-stage build, non-root container, one-command deployment |
| ✅ **Tested** | Unit + integration tests with JUnit 5, MockMvc, and Spring Security Test |
| ⚡ **CI/CD** | GitHub Actions pipeline — build, test, report on every push |

---

## Security model

- **What is encrypted:** the `content` field of each vault entry is encrypted with AES-256-GCM (128-bit tag) before it is persisted. Title, category and URL are stored unencrypted.
- **IV handling:** a fresh random 12-byte IV (`SecureRandom`) is generated for every encryption and stored Base64-encoded next to the ciphertext.
- **Key location:** the AES key is supplied to the server via the `ENCRYPTION_KEY` environment variable. Anyone who controls the server or this key can decrypt all entries — this is encryption at rest, not zero-knowledge.
- **Password hashing:** user passwords are hashed with BCrypt (strength 12).
- **JWT:** stateless tokens signed with an HMAC key derived from `JWT_SECRET` (jjwt selects the HMAC-SHA variant by key length; the documented 64-byte secret yields HS512), valid for 24 hours.
- **Possible next step:** derive the vault key client-side from the master password (e.g. Argon2/PBKDF2) for true zero-knowledge.

---

## Tech Stack

```
Backend          Frontend         Infrastructure
─────────────    ──────────────   ───────────────
Java 17          HTML5 / CSS3     Docker
Spring Boot 3.2  Vanilla JS       GitHub Actions
Spring Security  CSS Variables    H2 (embedded DB)
Spring Data JPA  Fetch API        Maven
JJWT 0.12        Responsive SPA
Lombok
```

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Browser (SPA)                            │
│   index.html  ←→  app.js  ←→  Fetch API + JWT Bearer Token      │
└──────────────────────────┬──────────────────────────────────────┘
                           │ HTTPS
┌──────────────────────────▼──────────────────────────────────────┐
│                    Spring Boot Application                      │
│                                                                 │
│  ┌──────────────┐   ┌───────────────┐   ┌───────────────────┐   │
│  │  Controllers │──▶│   Services    │──▶│   Repositories    │   │
│  │  (REST API)  │   │               │   │   (Spring Data)   │   │
│  └──────────────┘   │  VaultService │   └────────┬──────────┘   │
│         ▲           │  AuthService  │            │              │
│         │           │  EncryptionSvc│            ▼              │
│  ┌──────┴────────┐  └───────────────┘    ┌───────────────────┐  │
│  │ JWT Filter    │                       │    H2 Database    │  │
│  │ SecurityConfig│                       │  (file-based)     │  │
│  └───────────────┘                       └───────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Environment - Local Development

### Prerequisites

- **Java 17+** — [Download](https://adoptium.net/)
- **Maven 3.8+** — [Download](https://maven.apache.org/)
- **OpenSSL** (macOS/Linux include it; Windows: Git Bash or WSL
```bash
# Generate AES-256 encryption key (32 bytes, Base64)
ENCRYPTION_KEY=$(openssl rand -base64 32)
echo "ENCRYPTION_KEY: $ENCRYPTION_KEY"

# Generate JWT secret (64 bytes, Base64)
JWT_SECRET=$(openssl rand -base64 64)
echo "JWT_SECRET: $JWT_SECRET"
```

### 2. Setup Environment

```bash
# Copy example config
cp .env.example .env

# Edit .env and paste your generated keys
# Also set SPRING_PROFILES_ACTIVE=dev for development
nano .env
```

**⚠️ Important**: Never commit real `.env` files to version control.

### Prerequisites

- **Java 17+** — [Download](https://adoptium.net/)
- **Maven 3.8+** — [Download](https://maven.apache.org/) (or use the wrapper)

### 1. Generate Security Keys

```bash
# Generate AES-256 encryption key (32 bytes, Base64)
ENCRYPTION_KEY=$(openssl rand -base64 32)
echo "ENCRYPTION_KEY: $ENCRYPTION_KEY"
.

> ⚠️ First run: You'll get a self-signed certificate warning. This is normal for local development. Click "Accept" or "Proceed Anyway".

### 4. Run with Docker

```bash
# Build and start (uses .env file for secrets)
### 2. Setup Environment

```bash
# Copy example config
cp .env.example .env

# Edit .env and paste your generated keys
# Also set SPRING_PROFILES_ACTIVE=dev for development
nano .env
```

### 3. Run Locally

```bash
# Build with Maven
mvn clean package -DskipTests

# Run with dev profile (H2 console enabled)
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run
```

Open **https://localhost:8443** in your browser (self-signed cert warning is normal for local dev).

### 4. Run with Docker

```bash
# Build and start
docker compose up --build

# Stop
docker compose down

# View logs
docker compose logs -f securevault
```

---

## Deployment to Production

### Prerequisites

- Fresh environment with Java 17+
- SSL/TLS certificate (or generate self-signed for testing)
- Strong encryption key and JWT secret (use the `openssl` commands above)

### Quick Start (Docker)

```bash
# Clone repository
git clone https://github.com/your-org/securevault.git
cd securevault

# Create .env with production values
cat > .env << EOF
SPRING_PROFILES_ACTIVE=prod
ENCRYPTION_KEY=$(openssl rand -base64 32)
JWT_SECRET=$(openssl rand -base64 64)
LOGGING_LEVEL_ROOT=WARN
LOGGING_LEVEL_COM_SECUREVAULT=INFO
EOF

# Review settings
cat .env

# Start container
docker compose up -d

# Verify health
curl https://localhost:8443/api/health

# Check logs
docker compose logs securevault
```

### Using Environment Variables (without .env file)

```bash
docker run -d \
  --name securevault \
  -p 8443:8443 \
  -v vault-data:/app/data \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e ENCRYPTION_KEY="your-base64-key" \
  -e JWT_SECRET="your-base64-secret" \
  securevault:latest
```

### Health Check

```bash
curl https://localhost:8443/api/health
# Returns 200 OK if running
```

---

## API Reference

All `/api/vault/**` endpoints require a `Authorization: Bearer <token>` header.

### Authentication

| Method | Endpoint | Body | Description |
|--------|----------|------|-------------|
| `POST` | `/api/auth/register` | `{ username, email, password }` | Create account, receive JWT |
| `POST` | `/api/auth/login` | `{ username, password }` | Authenticate, receive JWT |

### Vault Entries

| Method | Endpoint | Body | Description |
|--------|----------|------|-------------|
| `GET` | `/api/vault` | — | List all entries (decrypted) |
| `GET` | `/api/vault?category=password` | — | Filter by category |
| `GET` | `/api/vault/{id}` | — | Get single entry |
| `POST` | `/api/vault` | `{ title, category, content, url? }` | Create new entry |
| `PUT` | `/api/vault/{id}` | `{ title, category, content, url? }` | Update entry |
| `DELETE` | `/api/vault/{id}` | — | Delete entry |

### Example — cURL

```bash
# Register
TOKEN=$(curl -s -X POST http://localhost:8443/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","email":"demo@test.com","password":"password123"}' \
  | jq -r '.token')

# Create an entry
curl -X POST http://localhost:8443/api/vault \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"GitHub","category":"password","content":"ghp_abc123","url":"https://github.com"}'

# List all entries
curl -H "Authorization: Bearer $TOKEN" http://localhost:8443/api/vault
```

---

## Project Structure

```
securevault/
├── .github/workflows/ci.yml       # GitHub Actions CI pipeline
├── src/
│   ├── main/
│   │   ├── java/com/securevault/
│   │   │   ├── config/             # Security configuration
│   │   │   ├── controller/         # REST endpoints
│   │   │   ├── exception/          # Global error handling
│   │   │   ├── model/              # JPA entities
│   │   │   │   └── dto/            # Request/Response DTOs
│   │   │   ├── repository/         # Spring Data repositories
│   │   │   ├── security/           # JWT filter & provider
│   │   │   └── service/            # Business logic & encryption
│   │   └── resources/
│   │       ├── application.yml     # App configuration
│   │       └── static/             # Frontend SPA
│   │           ├── index.html
│   │           ├── css/style.css
│   │           └── js/app.js
│   └── test/                       # Unit & integration tests
├── Dockerfile                      # Multi-stage container build
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

## Security Design

| Layer | Implementation |
|-------|----------------|
| **Encryption at rest** | AES-256-GCM with random 12-byte IV per entry |
| **Password storage** | BCrypt (cost factor 12) |
| **Authentication** | JWT with HMAC-SHA256, 24h expiry |
| **Session management** | Fully stateless — no server-side sessions |
| **Input validation** | Jakarta Bean Validation on all DTOs |
| **Error handling** | Global exception handler — no stack traces leak to clients |
| **CORS / CSRF** | CSRF disabled (stateless JWT), same-origin SPA |
| **Container security** | Non-root user in Docker image |

> ⚠️ **Production Note:** The keys in `application.yml` are for development only. In production, inject secrets via environment variables or a secrets manager.

---

## Running Tests

```bash
mvn test
```

Tests include:

- **EncryptionServiceTest** — round-trip, random IV, unicode, edge cases
- **AuthControllerTest** — registration, login, validation, duplicate handling
- **SecureVaultApplicationTests** — Spring context loading

---

## Configuration

| Property | Default | Description |
|----------|---------|-------------|
| `server.port` | `8443` | Application port |
| `securevault.encryption.key` | dev key | Base64-encoded 32-byte AES key |
| `securevault.jwt.secret` | dev key | Base64-encoded HMAC secret |
| `securevault.jwt.expiration-ms` | `86400000` | Token validity (24h) |

Override via environment variables:

```bash
export SECUREVAULT_ENCRYPTION_KEY=<your-base64-key>
export SECUREVAULT_JWT_SECRET=<your-base64-secret>
```

---

## Screenshots

<p align="center">
  <img src="screenshots/login.png" width="45%" alt="Login Screen"/>
  &nbsp;&nbsp;
  <img src="screenshots/vault.png" width="45%" alt="Vault Dashboard"/>
</p>

---

## Contributing

Contributions are welcome! Please open an issue first to discuss what you'd like to change.

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## License

Distributed under the MIT License. See [LICENSE](LICENSE) for details.

---

<p align="center">
  Built with ☕ Java 17 and Spring Boot 3.2
</p>
