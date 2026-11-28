[![build](https://github.com/virtual424/payflow/actions/workflows/build.yml/badge.svg)](https://github.com/virtual424/payflow/actions/workflows/build.yml)

# PayFlow

Digital wallet and payments platform built as Spring Boot microservices.

## Architecture

(diagram added at Stage 4)

## Services

| Service      | Port | Responsibility                                   |
|--------------|------|--------------------------------------------------|
| auth-service | 8081 | Users, roles, JWT (RS256 + JWKS), refresh tokens |

## Run locally

1. Generate the JWT signing keys (never committed):
   ```bash
   mkdir -p auth-service/src/main/resources/keys && cd auth-service/src/main/resources/keys
   openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out private.pem
   openssl rsa -in private.pem -pubout -out public.pem
   ```
2. Start the infrastructure: `docker compose -f infra/docker-compose.yml up -d`
3. Start config-server (8888), then discovery-server (8761): `./mvnw -pl config-server spring-boot:run`, `./mvnw -pl discovery-server spring-boot:run`
4. Start auth-service: `./mvnw -pl auth-service spring-boot:run`

## API

### auth-service (`/api/v1`)

| # | Method + path              | Auth           | Purpose                                   | Success          |
|---|----------------------------|----------------|-------------------------------------------|------------------|
| 1 | `POST /auth/register`      | public         | Create a USER or MERCHANT account          | 201 + `Location` |
| 2 | `POST /auth/login`         | public         | Email + password → access + refresh token | 200              |
| 3 | `POST /auth/refresh`       | public (refresh token in body) | Rotate the token pair     | 200              |
| 4 | `POST /auth/logout`        | Bearer         | Revoke the access token and refresh family | 204              |
| 5 | `GET /users/me`            | Bearer         | Current user's profile                    | 200              |
| 6 | `GET /users`               | ADMIN, SUPPORT | Search users, paged, multi-sort           | 200              |

Public signing keys for other services: `GET /.well-known/jwks.json`.

## Design decisions

- **RS256 + JWKS:** only auth-service holds the private key and signs tokens; every other service verifies them with the public key published at `/.well-known/jwks.json`, so no other service can mint tokens and keys can be rotated by `kid`.
- **Refresh rotation with reuse detection:** each refresh token works once and is stored only as a SHA-256 hash; presenting an already-used token revokes its whole token family, so a stolen refresh token is detected and cut off.
