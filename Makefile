.PHONY: setup build test lint up down logs seed import-sample e2e clean help

MVN ?= mvn
COMPOSE ?= docker compose
BACKEND_POM ?= backend/pom.xml

help:
	@echo "Transit Air Quality"
	@echo "  make setup | build | test | lint | up | down | logs | seed | import-sample | e2e | clean"

setup:
	@echo "==> Checking toolchain"
	@command -v java >/dev/null || (echo "Java 21+ required" && exit 1)
	@command -v $(MVN) >/dev/null || (echo "Maven required" && exit 1)
	@java -version 2>&1 | head -1
	@$(MVN) -version | head -1
	@command -v docker >/dev/null && docker --version || echo "WARN: Docker not installed — compose targets need Docker Desktop/Colima"
	@test -f .env || (cp .env.example .env && echo "Created .env from .env.example")
	@echo "==> Setup OK"

build:
	$(MVN) -f $(BACKEND_POM) -B -DskipTests compile

test:
	$(MVN) -f $(BACKEND_POM) -B test

lint:
	$(MVN) -f $(BACKEND_POM) -B -DskipTests compile

up:
	$(COMPOSE) up --build -d
	@echo "Kafka UI: http://localhost:$${KAFKA_UI_PORT:-8088}"
	@echo "Postgres: localhost:$${POSTGRES_PORT:-5432}"

down:
	$(COMPOSE) down

logs:
	$(COMPOSE) logs -f --tail=200

seed:
	@echo "Synthetic samples under backend/datasets/samples/"
	@find backend/datasets/samples -type f | sort

import-sample:
	@echo "POST sample CSV to ingestion-service (must be running on :8082)"
	@curl -sf -F file=@backend/datasets/samples/telemetry/synthetic_iot_telemetry_metrics.csv \
		http://localhost:8082/api/v1/imports/telemetry || echo "ingestion-service not reachable"

e2e:
	@echo "Playwright: cd frontend && npm run e2e"

clean:
	$(MVN) -f $(BACKEND_POM) -B clean
