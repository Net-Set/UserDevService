# User Metadata Service & Deployment Portal

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-brightgreen)
![Terraform](https://img.shields.io/badge/IaC-Terraform-844FBA)
![Docker](https://img.shields.io/badge/Container-Docker-2496ED)
![Status](https://img.shields.io/badge/Status-Active-success)

Two complementary Spring Boot services that together demonstrate a small but realistic **Platform / Site Reliability Engineering (SRE)** stack: a resilient application service, and a self-service portal that automates onboarding new services onto that platform.

## 🎯 Product Use Case

Engineering teams that run more than a handful of microservices eventually hit the same two problems: individual services need to survive downstream failures gracefully, and *new* services take too long to onboard because every team reinvents CI/CD, cloud infrastructure, and Kubernetes manifests from scratch.

This repository addresses both:

- **`usermetadataservice`** shows how a single backend service should be built for production reliability — idempotent writes, retries with backoff, circuit breaking, and metrics/structured logging — using a simple user-profile API as the vehicle.
- **`deploymentportal`** is a self-service internal developer platform (IDP): a developer submits a service name and team via one API call, and the portal provisions the AWS ECR repository, IAM role, Kubernetes deployment manifest, and CI/CD pipeline wiring needed to stand it up — turning a multi-day onboarding checklist into a single request.

Together they're a compact reference for how a platform team can pair "make services resilient" with "make it fast to launch new services."

## ✨ Features

**User Metadata Service**
- `POST /user` — create a user, with `Idempotency-Key` header support to safely handle retried requests
- `GET /user/{id}` — fetch a user by ID
- Circuit breaker and retry-with-backoff (Resilience4j) around downstream/database calls
- Request-scoped metrics (success/failure/total counters) and structured, request-ID-tagged logging

**Deployment Portal**
- `POST /services` — register a new microservice by name, owning team, and repo URL
- Automated provisioning of an AWS ECR repository and IAM role via Terraform
- Generates Kubernetes deployment YAML and CI/CD pipeline configuration for the new service

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language / Framework | Java 17, Spring Boot |
| Resilience | Resilience4j (Retry, Circuit Breaker) |
| Persistence | H2 (dev), MySQL-ready |
| Infrastructure as Code | Terraform (AWS ECR, IAM) |
| Containerization | Docker |
| CI/CD | Jenkins (`Jenkinsfile` included) |

## 📁 Project Structure

```
UserDevService/
├── usermetadataservice/     # Resilient user profile API (Spring Boot)
│   ├── src/main/java/...    # Controller, service, repository, resilience & metrics
│   └── postman-file/        # Postman collection for manual API testing
├── deploymentportal/        # Self-service platform automation API
│   ├── src/main/java/...    # Controller, provisioning service
│   └── terraform/           # IaC for ECR + IAM provisioning
```

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven (or use the bundled `./mvnw`)
- Terraform CLI (only needed to actually run the deployment portal's provisioning step)
- Docker (optional, for containerized runs)

### Run the User Metadata Service
```bash
cd usermetadataservice
./mvnw clean install
java -jar target/*.jar
```
Runs on `http://localhost:8080` with an in-memory H2 database by default.

### Run the Deployment Portal
```bash
cd deploymentportal
./mvnw clean install
java -jar target/*.jar
```

### Run with Docker
```bash
cd usermetadataservice
docker build -t user-metadata-service .
docker run -p 8080:8080 user-metadata-service
```

## 🔌 API Examples

**Create a user (idempotent)**
```http
POST /user
Idempotency-Key: 123
Content-Type: application/json

{
  "name": "Jane Doe",
  "email": "jane@example.com"
}
```

**Fetch a user**
```http
GET /user/{id}
```

**Register a new service for onboarding**
```http
POST /services
Content-Type: application/json

{
  "serviceName": "order-service",
  "teamName": "payments",
  "repoUrl": "https://github.com/example/repo"
}
```

## ⚙️ Infrastructure (Terraform)

The deployment portal's provisioning step is backed by Terraform under `deploymentportal/terraform`:

```bash
cd deploymentportal/terraform
terraform init
terraform apply
```

This creates the ECR repository and IAM role for a newly registered service.

## 💡 Notes

- H2 is used out of the box for simplicity and can be swapped for MySQL via `application.properties`.
- The deployment portal currently generates raw Kubernetes YAML; Helm/ArgoCD support is a natural next step (see Roadmap).

## 🗺️ Roadmap

- [ ] JWT-based authentication on both services
- [ ] Redis-backed idempotency store (replacing the in-memory one)
- [ ] Prometheus & Grafana integration for metrics
- [ ] Helm charts in place of raw generated YAML
- [ ] GitOps-style delivery via ArgoCD

## 🤝 Contributing

Issues and pull requests are welcome. Please open an issue describing the change before submitting a large PR.

## 📝 License

No license file is currently included in this repository; all rights reserved by default unless a license is added.
