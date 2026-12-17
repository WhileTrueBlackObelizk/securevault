# DEPLOYMENT.md - Comprehensive Deployment Guide

## Table of Contents

- [Local Development](#local-development)
- [Docker Deployment](#docker-deployment)
- [Cloud Deployment](#cloud-deployment)
- [Monitoring & Maintenance](#monitoring--maintenance)
- [Troubleshooting](#troubleshooting)

---

## Local Development

### Initial Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-org/securevault.git
   cd securevault
   ```

2. **Generate secrets**
   ```bash
   # Create .env file with generated keys
   cp .env.example .env
   
   # Generate keys
   ENCRYPTION_KEY=$(openssl rand -base64 32)
   JWT_SECRET=$(openssl rand -base64 64)
   
   # Update .env
   sed -i.bak "s|your-base64-encoded-32-byte-key-here|$ENCRYPTION_KEY|" .env
   sed -i.bak "s|your-base64-encoded-jwt-secret-here|$JWT_SECRET|" .env
   ```

3. **Build and run**
   ```bash
   mvn clean package -DskipTests
   export $(cat .env | xargs)
   mvn spring-boot:run
   ```

4. **Access the application**
   - Visit: https://localhost:8443
   - Create an account
   - Start storing encrypted passwords

---

## Docker Deployment

### Single Container (Local/Testing)

```bash
# Make sure you have .env with your values
docker compose up --build

# Verify it's running
curl https://localhost:8443/api/health

# View logs
docker compose logs -f

# Stop
docker compose down
```

### Production Deployment

**Step 1: Prepare environment**
```bash
# Create production .env
cat > .env.prod << EOF
SPRING_PROFILES_ACTIVE=prod
ENCRYPTION_KEY=$(openssl rand -base64 32)
JWT_SECRET=$(openssl rand -base64 64)
LOGGING_LEVEL_ROOT=WARN
LOGGING_LEVEL_COM_SECUREVAULT=INFO
EOF

# Secure permissions
chmod 600 .env.prod
```

**Step 2: Build image**
```bash
docker build -t securevault:1.0.0 .
```

**Step 3: Run container**
```bash
docker run -d \
  --name securevault \
  --restart unless-stopped \
  -p 8443:8443 \
  -v vault-data:/app/data \
  --env-file .env.prod \
  securevault:1.0.0

# Verify health
docker exec securevault curl http://localhost:8443/api/health
```

**Step 4: Setup monitoring**
```bash
# View logs
docker logs -f securevault

# Prune old images
docker image prune -f
```

---

## Cloud Deployment

### Azure Container Instances

```bash
# Create Azure resource group
az group create --name securevault-rg --location eastus

# Build and push to Azure Container Registry
az acr build \
  --registry myregistry \
  --image securevault:latest .

# Deploy container
az container create \
  --resource-group securevault-rg \
  --name securevault \
  --image myregistry.azurecr.io/securevault:latest \
  --cpu 1 --memory 1 \
  --port 8443 \
  --environment-variables \
    SPRING_PROFILES_ACTIVE=prod \
    ENCRYPTION_KEY=$ENCRYPTION_KEY \
    JWT_SECRET=$JWT_SECRET
```

### Kubernetes (Helm)

Create `helm/values.yaml`:
```yaml
image:
  repository: securevault
  tag: latest
  
replicaCount: 2

resources:
  limits:
    cpu: 500m
    memory: 512Mi

env:
  - name: SPRING_PROFILES_ACTIVE
    value: prod
  - name: ENCRYPTION_KEY
    valueFrom:
      secretKeyRef:
        name: securevault-secrets
        key: encryption-key
  - name: JWT_SECRET
    valueFrom:
      secretKeyRef:
        name: securevault-secrets
        key: jwt-secret

persistence:
  enabled: true
  size: 10Gi
```

Deploy:
```bash
# Create secrets
kubectl create secret generic securevault-secrets \
  --from-literal=encryption-key="$ENCRYPTION_KEY" \
  --from-literal=jwt-secret="$JWT_SECRET"

# Deploy with Helm
helm install securevault ./helm
```

---

## Monitoring & Maintenance

### Health Checks

```bash
# Check application health
curl https://localhost:8443/api/health

# Check database connectivity (H2 console - dev only)
curl https://localhost:8443/h2-console

# View logs
docker logs securevault --tail 100 -f
```

### Backups

```bash
# Backup data volume
docker volume inspect vault-data

# Create backup
docker run --rm -v vault-data:/data -v $(pwd):/backup \
  alpine tar czf /backup/vault-backup-$(date +%Y%m%d).tar.gz -C /data .

# Restore from backup
docker run --rm -v vault-data:/data -v $(pwd):/backup \
  alpine tar xzf /backup/vault-backup-latest.tar.gz -C /data
```

### Updates

```bash
# Pull latest code
git pull origin main

# Rebuild and restart
docker compose up -d --build

# Verify
curl https://localhost:8443/api/health
```

---

## Troubleshooting

### Application won't start

```bash
# Check logs for errors
docker logs securevault

# Verify environment variables
docker exec securevault env | grep SECUREVAULT

# Check if port is in use
lsof -i :8443
```

### Database issues

```bash
# H2 console access (dev only)
curl https://localhost:8443/h2-console

# Reset database (⚠️ deletes all data)
docker volume rm vault-data
docker compose up -d
```

### SSL/Certificate errors

Local development uses self-signed certificates. If you need production certificates:

```bash
# Option 1: Use Let's Encrypt with Certbot
certbot certonly --standalone -d yourdomain.com

# Option 2: Create self-signed cert (testing only)
keytool -genkey -alias tomcat -storetype PKCS12 \
  -keyalg RSA -keysize 2048 \
  -keystore keystore.p12 -validity 365
```

Add to `application-prod.yml`:
```yaml
server:
  ssl:
    key-store: /app/keystore.p12
    key-store-password: ${KEYSTORE_PASSWORD}
    key-store-type: PKCS12
```

`KEYSTORE_PASSWORD` is required when running with the `prod` profile; there is no default, and the app will not start without it.

---

## Security Best Practices

✅ **DO:**
- [x] Generate unique keys for each deployment
- [x] Keep `.env` files out of version control
- [x] Use HTTPS in production
- [x] Regularly update dependencies
- [x] Monitor logs for security events
- [x] Use strong user passwords

❌ **DON'T:**
- [ ] Share encryption keys publicly
- [ ] Commit `.env` files to Git
- [ ] Use default credentials
- [ ] Run with root privileges in containers
- [ ] Expose debug endpoints in production
- [ ] Ignore security updates

---

## Performance Tuning

### JVM Memory

Edit `Dockerfile`:
```dockerfile
ENTRYPOINT [ \
    "java", \
    "-XX:+UseG1GC", \
    "-XX:MaxRAMPercentage=75.0", \
    "-XX:InitialRAMPercentage=25.0", \
    "-XX:NewRatio=2", \
    "-jar", \
    "app.jar" \
]
```

### Database Connection Pool

Edit `application-prod.yml`:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
```

---

## Support & Documentation

- 📖 [Spring Boot Docs](https://spring.io/projects/spring-boot)
- 🔐 [JWT Best Practices](https://tools.ietf.org/html/rfc8725)
- 🐳 [Docker Docs](https://docs.docker.com/)
- 📚 [AES Encryption Guide](https://en.wikipedia.org/wiki/Advanced_Encryption_Standard)
