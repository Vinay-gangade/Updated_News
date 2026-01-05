# Deployment Guide - News Crawler Application

This guide covers various deployment scenarios for the News Crawler application.

## Table of Contents
1. [Local Development Setup](#local-development-setup)
2. [Docker Deployment](#docker-deployment)
3. [Production Deployment](#production-deployment)
4. [Troubleshooting](#troubleshooting)

---

## Local Development Setup

### Prerequisites
- Java 21 JDK
- Maven 3.9+
- MongoDB (running locally)
- Chrome/Chromium browser

### Step-by-Step Setup

#### 1. Install MongoDB Locally

**Using Docker** (Recommended):
```bash
docker run -d \
  --name news-crawler-mongodb \
  -p 27017:27017 \
  -e MONGO_INITDB_ROOT_USERNAME=admin \
  -e MONGO_INITDB_ROOT_PASSWORD=password \
  mongo:7.0-alpine
```

**Using Homebrew** (macOS):
```bash
brew install mongodb-community
brew services start mongodb-community
```

**Using Package Manager** (Linux):
```bash
sudo apt-get install mongodb
sudo systemctl start mongodb
```

#### 2. Configure Application

Edit `src/main/resources/application.properties`:
```properties
spring.application.name=newscrawler
server.port=8080
spring.data.mongodb.uri=mongodb://admin:password@localhost:27017/news_crawler?authSource=admin
spring.data.mongodb.database=news_crawler
```

#### 3. Build the Project

```bash
mvn clean install
```

#### 4. Run the Application

```bash
mvn spring-boot:run
```

The application will be available at `http://localhost:8080`

#### 5. Test the API

```bash
curl "http://localhost:8080/news/api/v1/scrap?companyName=Apple&duration=90d"
```

---

## Docker Deployment

### Quick Start (All-in-One)

The simplest way to deploy the entire application:

```bash
# Navigate to project root
cd News-Crawler-rubixds

# Start all services
docker-compose up -d

# Check service status
docker-compose ps

# View logs
docker-compose logs -f news-crawler-app
```

### Accessing the Application

```bash
# Test the API
curl "http://localhost:8080/news/api/v1/scrap?companyName=Tesla&duration=180d"
```

### Stopping Services

```bash
# Stop and remove containers
docker-compose down

# Remove volumes (careful - deletes MongoDB data)
docker-compose down -v

# Stop without removing
docker-compose stop

# Start again
docker-compose start
```

### Verifying MongoDB Data

```bash
# Connect to MongoDB
docker-compose exec mongodb mongosh -u admin -p password

# List databases
show dbs

# Use news_crawler database
use news_crawler

# Query articles
db.articles.find().pretty()

# Count articles
db.articles.countDocuments()
```

---

## Production Deployment

### Option 1: Docker Container on Cloud Server

#### Prerequisites
- Docker & Docker Compose installed on server
- Open ports for MongoDB (27017) and Application (8080)
- Persistent storage for MongoDB data

#### Deployment Steps

1. **Clone the repository**:
```bash
git clone <repository-url>
cd News-Crawler-rubixds
```

2. **Configure environment variables**:
Create `.env` file:
```env
MONGO_INITDB_ROOT_USERNAME=prodadmin
MONGO_INITDB_ROOT_PASSWORD=strongpassword123
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=8080
```

3. **Update docker-compose.yml** for production:
```yaml
version: '3.8'
services:
  mongodb:
    image: mongo:7.0-alpine
    restart: always
    environment:
      MONGO_INITDB_ROOT_USERNAME: ${MONGO_INITDB_ROOT_USERNAME}
      MONGO_INITDB_ROOT_PASSWORD: ${MONGO_INITDB_ROOT_PASSWORD}
    volumes:
      - mongodb_prod_data:/data/db
    networks:
      - news-crawler-network

  news-crawler-app:
    build: .
    restart: always
    ports:
      - "${SERVER_PORT}:8080"
    environment:
      SPRING_PROFILES_ACTIVE: ${SPRING_PROFILES_ACTIVE}
      SPRING_DATA_MONGODB_URI: mongodb://prodadmin:${MONGO_INITDB_ROOT_PASSWORD}@mongodb:27017/news_crawler?authSource=admin
    depends_on:
      - mongodb
    networks:
      - news-crawler-network

volumes:
  mongodb_prod_data:

networks:
  news-crawler-network:
```

4. **Deploy**:
```bash
docker-compose -f docker-compose.yml up -d
```

### Option 2: Kubernetes Deployment

#### Prerequisites
- Kubernetes cluster (EKS, AKS, GKE, etc.)
- kubectl configured
- Container registry access

#### Create Kubernetes manifests

**1. MongoDB Deployment** (`k8s-mongodb.yaml`):
```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: mongodb-config
data:
  MONGO_INITDB_ROOT_USERNAME: admin
  MONGO_INITDB_DATABASE: news_crawler

---
apiVersion: apps/v1
kind: StatefulSet
metadata:
  name: mongodb
spec:
  serviceName: mongodb
  replicas: 1
  selector:
    matchLabels:
      app: mongodb
  template:
    metadata:
      labels:
        app: mongodb
    spec:
      containers:
      - name: mongodb
        image: mongo:7.0-alpine
        ports:
        - containerPort: 27017
        env:
        - name: MONGO_INITDB_ROOT_USERNAME
          valueFrom:
            configMapKeyRef:
              name: mongodb-config
              key: MONGO_INITDB_ROOT_USERNAME
        - name: MONGO_INITDB_ROOT_PASSWORD
          valueFrom:
            secretKeyRef:
              name: mongodb-secret
              key: password
        volumeMounts:
        - name: mongodb-storage
          mountPath: /data/db
  volumeClaimTemplates:
  - metadata:
      name: mongodb-storage
    spec:
      accessModes: [ "ReadWriteOnce" ]
      resources:
        requests:
          storage: 10Gi

---
apiVersion: v1
kind: Service
metadata:
  name: mongodb
spec:
  selector:
    app: mongodb
  ports:
  - port: 27017
    targetPort: 27017
  clusterIP: None
```

**2. News Crawler App Deployment** (`k8s-app.yaml`):
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: news-crawler-app
spec:
  replicas: 2
  selector:
    matchLabels:
      app: news-crawler-app
  template:
    metadata:
      labels:
        app: news-crawler-app
    spec:
      containers:
      - name: news-crawler-app
        image: news-crawler:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATA_MONGODB_URI
          value: "mongodb://admin:$(MONGO_PASSWORD)@mongodb:27017/news_crawler?authSource=admin"
        - name: MONGO_PASSWORD
          valueFrom:
            secretKeyRef:
              name: mongodb-secret
              key: password
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 20
          periodSeconds: 5

---
apiVersion: v1
kind: Service
metadata:
  name: news-crawler-service
spec:
  type: LoadBalancer
  selector:
    app: news-crawler-app
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
```

#### Deploy to Kubernetes

```bash
# Create secret for MongoDB password
kubectl create secret generic mongodb-secret --from-literal=password=yourstrongpassword

# Deploy MongoDB
kubectl apply -f k8s-mongodb.yaml

# Deploy Application
kubectl apply -f k8s-app.yaml

# Check status
kubectl get pods
kubectl get svc
```

### Option 3: AWS EC2 Deployment

#### Prerequisites
- EC2 instance with Ubuntu 22.04 LTS
- Security group with ports 8080, 27017 open
- SSH access to instance

#### Setup Steps

```bash
# SSH into instance
ssh -i your-key.pem ubuntu@your-instance-ip

# Install Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh
sudo usermod -aG docker ubuntu

# Install Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/download/v2.20.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

# Clone repository
git clone <repository-url>
cd News-Crawler-rubixds

# Create .env file
cat > .env << EOF
MONGO_INITDB_ROOT_USERNAME=admin
MONGO_INITDB_ROOT_PASSWORD=changeme123
SERVER_PORT=8080
EOF

# Start services
docker-compose up -d

# Verify
docker-compose ps
curl http://localhost:8080/news/api/v1/scrap?companyName=Amazon&duration=30d
```

---

## Monitoring and Maintenance

### Monitor Application Health

```bash
# Check application logs
docker-compose logs news-crawler-app

# Check MongoDB status
docker-compose logs mongodb

# Monitor resource usage
docker stats

# View detailed container info
docker-compose ps -a
```

### Backup MongoDB Data

```bash
# Create backup
docker-compose exec mongodb mongodump --out /data/backup --username admin -p

# Restore from backup
docker-compose exec mongodb mongorestore /data/backup
```

### Update Application

```bash
# Pull latest code
git pull origin main

# Rebuild and deploy
docker-compose up -d --build

# Verify deployment
docker-compose logs -f news-crawler-app
```

---

## Troubleshooting

### MongoDB Connection Error

**Error**: `MongoCommandException: command failed`

**Solution**:
```bash
# Verify MongoDB is running
docker-compose ps mongodb

# Check MongoDB logs
docker-compose logs mongodb

# Restart MongoDB
docker-compose restart mongodb
```

### Application Won't Start

**Error**: `Application failed to start`

**Solution**:
```bash
# Check application logs
docker-compose logs news-crawler-app

# Verify environment variables
docker-compose config | grep -A5 "environment:"

# Rebuild container
docker-compose build --no-cache news-crawler-app
docker-compose up -d
```

### High Memory Usage

**Solution**:
```bash
# Check memory usage
docker stats

# Adjust resource limits in docker-compose.yml
# Add under news-crawler-app service:
# deploy:
#   resources:
#     limits:
#       memory: 1G
```

### Selenium WebDriver Issues

**Error**: `Chrome driver executable not found`

**Solution**:
Add Chrome installation to Dockerfile:
```dockerfile
RUN apt-get update && apt-get install -y chromium-browser
ENV CHROMEDRIVER_VERSION=121.0.0
```

---

## Performance Optimization

### Database Indexing

```bash
# Connect to MongoDB
docker-compose exec mongodb mongosh

# Create indexes
use news_crawler
db.articles.createIndex({ "url": 1 })
db.articles.createIndex({ "title": 1, "publishedTime": 1 })
```

### Connection Pooling

Update `application.properties`:
```properties
spring.data.mongodb.maxPoolSize=100
spring.data.mongodb.minPoolSize=20
spring.data.mongodb.maxIdleTime=60000
```

### Caching

Add Redis for caching (optional):
```yaml
redis:
  image: redis:7-alpine
  ports:
    - "6379:6379"
```

---

## Security Best Practices

1. **Change Default Credentials**:
   - MongoDB username and password
   - Use strong, unique passwords

2. **Network Security**:
   - Use environment variables for sensitive data
   - Implement firewall rules
   - Use VPN for remote access

3. **HTTPS/TLS**:
   - Add reverse proxy (Nginx)
   - Configure SSL certificates

4. **Backups**:
   - Regular MongoDB backups
   - Test restore procedures

---

For additional support, refer to the main README.md file.
