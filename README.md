![build]
(https://github.com/<username>/payflow/actions/workflows/build.yml/badge.svg)

# PayFlow

Digital wallet and payments platform built as Spring Boot microservices.

## Architecture

(diagram added at Stage 4)

## Services

| Service      | Port | Responsibility                                   |
|--------------|------|--------------------------------------------------|
| auth-service | 8081 | Users, roles, JWT (RS256 + JWKS), refresh tokens |

## Run locally

1. Generate signing keys: see docs/keys.md
2. docker compose -f infra/docker-compose.yml up -d
3. ./mvnw -pl auth-service spring-boot:run
4.

## API

See docs/api.http for ready-to-run requests.

## Design decisions

(one line per decision, added each stage)