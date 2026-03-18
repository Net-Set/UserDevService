# 🚀 User Metadata Service + Deployment Portal

This repository contains two backend services built as part of an SRE / Platform Engineering assignment.

The goal is to demonstrate both:

* **Application-level reliability (User Service)**
* **Platform automation (Deployment Portal)**

---

# 📦 Project Structure

```
repo/
├── user-metadata-service/     # Backend service (Spring Boot)
├── deployment-portal/         # Platform automation service
├── terraform/                 # Infrastructure as Code
├── templates/                 # Generated YAML templates
├── Jenkinsfile                # CI/CD pipeline
└── README.md
```

---

# 🧩 Services Overview

## 1. User Metadata Service

A resilient backend service to store and fetch user data.

### Features

* Create user (`POST /user`)
* Get user (`GET /user/{id}`)
* Idempotency support (no duplicate requests)
* Retry with exponential backoff
* Circuit breaker for DB failures
* Metrics tracking
* Structured logging

---

## 2. Deployment Portal Backend

A self-service platform for developers to register new microservices.

### Features

* Register service (`POST /services`)
* Automatically provisions:

  * AWS ECR repository
  * IAM role
  * Kubernetes deployment YAML
  * CI/CD pipeline configuration

---

# 🛠️ Tech Stack

* Java (Spring Boot)
* Resilience4j (Retry, Circuit Breaker)
* H2 / MySQL (DB)
* Terraform (Infrastructure as Code)
* Docker
* Jenkins (CI/CD)

---

# ▶️ How to Run

## 1. User Service

```
cd user-metadata-service
mvn clean install
java -jar target/*.jar
```

Runs on: `http://localhost:8080`

---

## 2. Deployment Portal

```
cd deployment-portal
mvn clean install
java -jar target/*.jar
```

---

# 🧪 API Examples

## Create User

```
POST /user
Header: Idempotency-Key: 123
```

## Get User

```
GET /user/{id}
```

## Register Service

```
POST /services
{
  "serviceName": "order-service",
  "teamName": "payments",
  "repoUrl": "https://github.com/example/repo"
}
```

---

# ⚙️ Infrastructure (Terraform)

Terraform scripts will:

* Create ECR repository
* Create IAM role

Run manually:

```
cd terraform
terraform init
terraform apply
```

---

# 🐳 Docker

```
docker build -t user-service .
docker run -p 8080:8080 user-service
```

---

# 💡 Notes

* H2 is used for simplicity (in-memory DB)
* Can be easily switched to MySQL
* Deployment portal uses basic file generation (can be extended to Helm/ArgoCD)

---

# 🚀 Future Improvements

* Add authentication (JWT)
* Use Redis for idempotency
* Add Prometheus & Grafana
* Use Helm charts instead of raw YAML
* GitOps (ArgoCD)

---

# 👨‍💻 Author

Suman Numrewar

---

# ⭐ Summary

This project demonstrates:

* Reliable backend design
* Resilience patterns (retry, circuit breaker)
* Platform engineering mindset
* Infrastructure automation

---
