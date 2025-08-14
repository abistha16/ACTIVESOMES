# Exosomes Commerce Platform (MVP)

End‑to‑end scaffold for a B2B exosomes ordering site with:
- Multi‑tenant product visibility (buyers only see products assigned to their company)
- OAuth2 login via Keycloak (or any OIDC)
- Stripe Payments (Payment Intents)
- FedEx shipping label stub with dry‑ice option (wire to FedEx REST)
- Kafka order events
- Docker + Kubernetes manifests

## Quick Start (Local, docker-compose)

1. Prereqs: Docker Desktop 4+, Node 18+, Java 21, Maven 3.9+
2. Copy env templates
   ```bash
   cp backend/.env.example backend/.env
   cp frontend/.env.example frontend/.env
   ```
   Edit the values (issuer, client IDs, Stripe keys, FedEx creds).
3. Start infra (Postgres, Keycloak, Kafka):
   ```bash
   docker compose -f docker-compose.yml up -d postgres keycloak zookeeper kafka
   ```
4. Initialize DB:
   ```bash
   docker compose exec postgres psql -U app -d exosomes -f /docker-entrypoint-initdb.d/01_seed.sql
   ```
5. Run backend (hot reload):
   ```bash
   cd backend && mvn spring-boot:run
   ```
6. Run frontend:
   ```bash
   cd ../frontend && npm install && npm run dev
   ```
7. Visit http://localhost:5173

## One-command (everything)
```bash
docker compose up --build
```
Then browse http://localhost (frontend proxied) and http://localhost:8080 (backend).

## Kubernetes (demo)
Edit `k8s/values.env` then apply:
```bash
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/backend.yaml
kubectl apply -f k8s/frontend.yaml
kubectl apply -f k8s/ingress.yaml
```

## Security Notes
- This repo is an MVP scaffold. Review compliance/PII handling, audit logging, and secrets management (use Vault/Secrets Manager) before production.
- Stripe: PCI is handled client-side with Stripe.js + Payment Intents; do not send raw card data to your backend.
- FedEx production requires certification; use their sandbox keys and ship service for dry ice (Dangerous Goods).

## Multi-tenancy Model
- Users are linked to a Company.
- JWT contains `company_id` claim (mapped via Keycloak protocol mapper).
- Backend filters products by `company_id` and enforces it at the repository layer.


## Identity (Keycloak)
- Import `infra/keycloak/exosomes-realm.json`
- Roles: `BUYER`, `ADMIN`
- Protocol Mapper: adds `company_id` claim to the access token.
Create users and set:
- Role mapping to BUYER or ADMIN
- Attribute `company_id` set to numeric company ID (or use a custom mapper to look up via user storage)

## Emails
Configure SMTP via env vars in `backend/.env` or k8s Secret (`MAIL_*`). For local dev, run a mail catcher (e.g., MailHog).

## FedEx
Set `FEDEX_BASE_URL`, `FEDEX_CLIENT_ID`, `FEDEX_CLIENT_SECRET`, and account number inside `FedExService`. Switch from sandbox to prod after certification.
