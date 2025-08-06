# Deployment Guide

## Overview

This guide covers deployment strategies for the Banking Microservices application from development to production environments.

## Deployment Environments

### Development

- Local machine with Maven
- H2 in-memory databases
- Single instance per service

### Staging

- Docker containers
- Shared databases
- Load balancing simulation

### Production

- Kubernetes orchestration
- External databases
- High availability setup

## Local Development Deployment

### Prerequisites

- Java 17+
- Maven 3.6+
- 8GB+ RAM recommended

### Quick Start

```bash
# Clone and build
git clone <repository-url>
cd banking-microservices
mvn clean install

# Start services
./start-services.sh
```

### Service Startup Order

1. **Eureka Server** (8761) - Service Discovery
2. **Config Server** (8888) - Configuration Management
3. **API Gateway** (8080) - Request Routing
4. **Core Services** (8081-8086) - Business Logic

### Verification

```bash
# Check Eureka dashboard
open http://localhost:8761

# Health checks
curl http://localhost:8080/user-service/actuator/health
curl http://localhost:8080/account-service/actuator/health
curl http://localhost:8080/transaction-service/actuator/health
curl http://localhost:8080/loan-service/actuator/health
```

## Docker Deployment

### Docker Images

#### Service Dockerfiles

Each service includes a Dockerfile:

```dockerfile
FROM openjdk:17-jre-slim

WORKDIR /app
COPY target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### Build Images

```bash
# Build all services
./build-docker-images.sh

# Or build individually
cd user-service
docker build -t banking/user-service:latest .
```

### Docker Compose

#### Development Compose

```yaml
version: "3.8"
services:
  eureka-server:
    image: banking/eureka-server:latest
    ports:
      - "8761:8761"
    environment:
      - SPRING_PROFILES_ACTIVE=docker

  user-service:
    image: banking/user-service:latest
    ports:
      - "8081:8081"
    depends_on:
      - eureka-server
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=http://eureka-server:8761/eureka
```

#### Production Compose with External Databases

```yaml
version: "3.8"
services:
  postgres:
    image: postgres:13
    environment:
      POSTGRES_DB: banking
      POSTGRES_USER: banking_user
      POSTGRES_PASSWORD: banking_pass
    volumes:
      - postgres_data:/var/lib/postgresql/data

  redis:
    image: redis:6-alpine
    ports:
      - "6379:6379"

  user-service:
    image: banking/user-service:latest
    environment:
      - SPRING_PROFILES_ACTIVE=production
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/banking
      - SPRING_DATASOURCE_USERNAME=banking_user
      - SPRING_DATASOURCE_PASSWORD=banking_pass
      - SPRING_REDIS_HOST=redis

volumes:
  postgres_data:
```

### Running with Docker Compose

```bash
# Development environment
docker-compose -f docker-compose.dev.yml up

# Production environment
docker-compose -f docker-compose.prod.yml up -d

# Scale services
docker-compose up --scale user-service=3 --scale account-service=2
```

## Kubernetes Deployment

### Prerequisites

- Kubernetes cluster (minikube, EKS, GKE, AKS)
- kubectl configured
- Docker images pushed to registry

### Namespace Setup

```yaml
apiVersion: v1
kind: Namespace
metadata:
  name: banking-microservices
```

### ConfigMaps and Secrets

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: banking-config
  namespace: banking-microservices
data:
  eureka.url: "http://eureka-server:8761/eureka"
  jwt.secret: "your-jwt-secret-key"

---
apiVersion: v1
kind: Secret
metadata:
  name: banking-secrets
  namespace: banking-microservices
type: Opaque
data:
  db.password: <base64-encoded-password>
```

### Service Deployments

#### Eureka Server

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: eureka-server
  namespace: banking-microservices
spec:
  replicas: 1
  selector:
    matchLabels:
      app: eureka-server
  template:
    metadata:
      labels:
        app: eureka-server
    spec:
      containers:
        - name: eureka-server
          image: banking/eureka-server:latest
          ports:
            - containerPort: 8761
          env:
            - name: SPRING_PROFILES_ACTIVE
              value: "kubernetes"

---
apiVersion: v1
kind: Service
metadata:
  name: eureka-server
  namespace: banking-microservices
spec:
  selector:
    app: eureka-server
  ports:
    - port: 8761
      targetPort: 8761
  type: ClusterIP
```

#### User Service with Auto-scaling

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: user-service
  namespace: banking-microservices
spec:
  replicas: 2
  selector:
    matchLabels:
      app: user-service
  template:
    metadata:
      labels:
        app: user-service
    spec:
      containers:
        - name: user-service
          image: banking/user-service:latest
          ports:
            - containerPort: 8081
          env:
            - name: SPRING_PROFILES_ACTIVE
              value: "kubernetes"
            - name: EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE
              valueFrom:
                configMapKeyRef:
                  name: banking-config
                  key: eureka.url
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
              port: 8081
            initialDelaySeconds: 60
            periodSeconds: 30
          readinessProbe:
            httpGet:
              path: /actuator/health
              port: 8081
            initialDelaySeconds: 30
            periodSeconds: 10

---
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: user-service-hpa
  namespace: banking-microservices
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: user-service
  minReplicas: 2
  maxReplicas: 10
  metrics:
    - type: Resource
      resource:
        name: cpu
        target:
          type: Utilization
          averageUtilization: 70
```

### Ingress Configuration

```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: banking-ingress
  namespace: banking-microservices
  annotations:
    kubernetes.io/ingress.class: "nginx"
    cert-manager.io/cluster-issuer: "letsencrypt-prod"
spec:
  tls:
    - hosts:
        - api.banking.example.com
      secretName: banking-tls
  rules:
    - host: api.banking.example.com
      http:
        paths:
          - path: /
            pathType: Prefix
            backend:
              service:
                name: api-gateway
                port:
                  number: 8080
```

### Database Setup

#### PostgreSQL

```yaml
apiVersion: apps/v1
kind: StatefulSet
metadata:
  name: postgres
  namespace: banking-microservices
spec:
  serviceName: postgres
  replicas: 1
  selector:
    matchLabels:
      app: postgres
  template:
    metadata:
      labels:
        app: postgres
    spec:
      containers:
        - name: postgres
          image: postgres:13
          env:
            - name: POSTGRES_DB
              value: "banking"
            - name: POSTGRES_USER
              value: "banking_user"
            - name: POSTGRES_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: banking-secrets
                  key: db.password
          volumeMounts:
            - name: postgres-storage
              mountPath: /var/lib/postgresql/data
  volumeClaimTemplates:
    - metadata:
        name: postgres-storage
      spec:
        accessModes: ["ReadWriteOnce"]
        resources:
          requests:
            storage: 10Gi
```

### Deployment Commands

```bash
# Apply all configurations
kubectl apply -f k8s/

# Check deployment status
kubectl get pods -n banking-microservices
kubectl get services -n banking-microservices

# Check logs
kubectl logs -f deployment/user-service -n banking-microservices

# Scale services
kubectl scale deployment user-service --replicas=5 -n banking-microservices
```

## Cloud Deployment

### AWS EKS

```bash
# Create EKS cluster
eksctl create cluster --name banking-cluster --region us-west-2

# Deploy application
kubectl apply -f k8s/

# Setup ALB ingress
kubectl apply -f https://raw.githubusercontent.com/kubernetes-sigs/aws-load-balancer-controller/v2.4.4/docs/install/iam_policy.json
```

### Google GKE

```bash
# Create GKE cluster
gcloud container clusters create banking-cluster --zone us-central1-a

# Get credentials
gcloud container clusters get-credentials banking-cluster --zone us-central1-a

# Deploy application
kubectl apply -f k8s/
```

### Azure AKS

```bash
# Create AKS cluster
az aks create --resource-group banking-rg --name banking-cluster --node-count 3

# Get credentials
az aks get-credentials --resource-group banking-rg --name banking-cluster

# Deploy application
kubectl apply -f k8s/
```

## Production Considerations

### Security

- Use secrets management (Vault, AWS Secrets Manager)
- Enable RBAC in Kubernetes
- Network policies for pod communication
- Regular security updates

### Monitoring

- Prometheus + Grafana for metrics
- ELK stack for logging
- Jaeger for distributed tracing
- Health checks and alerts

### Backup and Recovery

- Database backups
- Configuration backups
- Disaster recovery procedures

### Performance

- Resource limits and requests
- Auto-scaling policies
- Connection pooling
- Caching strategies

### High Availability

- Multi-zone deployment
- Database replication
- Load balancing
- Circuit breakers

## CI/CD Pipeline

### GitHub Actions Example

```yaml
name: Deploy Banking Microservices

on:
  push:
    branches: [main]

jobs:
  build-and-deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2

      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: "17"
          distribution: "adoptium"

      - name: Build with Maven
        run: mvn clean install

      - name: Build Docker images
        run: |
          docker build -t ${{ secrets.REGISTRY }}/user-service:${{ github.sha }} ./user-service
          docker build -t ${{ secrets.REGISTRY }}/account-service:${{ github.sha }} ./account-service

      - name: Push to registry
        run: |
          docker push ${{ secrets.REGISTRY }}/user-service:${{ github.sha }}
          docker push ${{ secrets.REGISTRY }}/account-service:${{ github.sha }}

      - name: Deploy to Kubernetes
        run: |
          kubectl set image deployment/user-service user-service=${{ secrets.REGISTRY }}/user-service:${{ github.sha }}
          kubectl set image deployment/account-service account-service=${{ secrets.REGISTRY }}/account-service:${{ github.sha }}
```

## Troubleshooting

### Common Issues

1. **Service Discovery Problems**

   - Check Eureka server status
   - Verify network connectivity
   - Check service registration

2. **Database Connection Issues**

   - Verify connection strings
   - Check database availability
   - Review connection pool settings

3. **Memory Issues**

   - Monitor heap usage
   - Adjust JVM settings
   - Scale resources

4. **Performance Issues**
   - Check resource utilization
   - Review slow queries
   - Optimize caching

### Monitoring Commands

```bash
# Check resource usage
kubectl top pods -n banking-microservices
kubectl top nodes

# View logs
kubectl logs -f deployment/user-service -n banking-microservices

# Describe pod issues
kubectl describe pod <pod-name> -n banking-microservices

# Check events
kubectl get events -n banking-microservices --sort-by=.metadata.creationTimestamp
```
