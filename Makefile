
.DEFAULT_GOAL := help

SHELL := /usr/bin/env bash
.SHELLFLAGS := -eu -o pipefail -c

ROOT_DIR := $(abspath $(dir $(lastword $(MAKEFILE_LIST))))
SCRIPTS := $(ROOT_DIR)/scripts
COMPOSE_FILE ?= docker-compose.yml

IMAGE_REGISTRY ?= ghcr.io/REPLACE_WITH_ORG/dynamic-gpu-marketplace
IMAGE_TAG ?= dev
NAMESPACE ?= dynamic-gpu-marketplace
RELEASE_NAME ?= dgcm
VALUES_FILE ?= infra/helm/dynamic-gpu-marketplace/values-dev.yaml
TERRAFORM_ENV ?= dev

export IMAGE_REGISTRY IMAGE_TAG NAMESPACE RELEASE_NAME VALUES_FILE
export COMPOSE_FILE

.PHONY: help check-tools build test lint format format-check \
        proto events migrate seed dev-up dev-down dev-stop dev-reset \
        compose-config compose-logs images push-images health \
        helm-lint helm-template deploy rollback terraform-fmt \
        terraform-validate terraform-plan terraform-apply clean

help: ## Show available targets
	@awk 'BEGIN {FS = ":.*## "} /^[a-zA-Z0-9_.-]+:.*## / {printf "%-22s %s\n", $$1, $$2}' $(MAKEFILE_LIST)

check-tools: ## Check core development tools
	@command -v bash >/dev/null
	@command -v docker >/dev/null
	@command -v git >/dev/null
	@echo "Core tools found."

build: ## Build available project components
	@bash "$(SCRIPTS)/build.sh"

test: ## Run project tests
	@bash "$(SCRIPTS)/test.sh"

lint: ## Run linters and Helm validation
	@bash "$(SCRIPTS)/lint.sh"

format: ## Format supported source files
	@bash "$(SCRIPTS)/format.sh"

format-check: ## Check formatting without changing files
	@CHECK=1 bash "$(SCRIPTS)/format.sh"

proto: ## Generate or validate Protobuf definitions
	@bash "$(SCRIPTS)/generate-protos.sh"

events: ## Validate JSON event files and generate event catalog
	@bash "$(SCRIPTS)/generate-events.sh"

migrate: ## Apply SQL migrations (requires DATABASE_URL)
	@: "$${DATABASE_URL:?Set DATABASE_URL before running make migrate}"
	@bash "$(SCRIPTS)/migrate-db.sh"

seed: ## Apply SQL seeds (requires DATABASE_URL)
	@: "$${DATABASE_URL:?Set DATABASE_URL before running make seed}"
	@bash "$(SCRIPTS)/seed-db.sh"

compose-config: ## Validate Compose configuration
	@docker compose -f "$(COMPOSE_FILE)" config --quiet

dev-up: ## Start local development dependencies
	@bash "$(SCRIPTS)/start-dev.sh"

dev-down: ## Stop containers and preserve volumes
	@bash "$(SCRIPTS)/stop-dev.sh"

dev-stop: dev-down ## Alias for dev-down

dev-reset: ## Destructively reset local Compose data (CONFIRM_RESET=yes required)
	@bash "$(SCRIPTS)/reset-dev.sh"

compose-logs: ## Follow local Compose logs
	@docker compose -f "$(COMPOSE_FILE)" logs --tail=200 -f

images: ## Build container images
	@bash "$(SCRIPTS)/build-images.sh"

push-images: ## Push images (requires registry login and configured registry)
	@bash "$(SCRIPTS)/push-images.sh"

health: ## Run configured HTTP health checks
	@bash "$(SCRIPTS)/health-check.sh"

helm-lint: ## Lint the Helm chart
	@helm lint infra/helm/dynamic-gpu-marketplace

helm-template: ## Render Helm manifests locally
	@helm template "$(RELEASE_NAME)" infra/helm/dynamic-gpu-marketplace \
		--namespace "$(NAMESPACE)" \
		--values "$(VALUES_FILE)"

deploy: ## Deploy Helm release (review values and cluster first)
	@RELEASE_NAME="$(RELEASE_NAME)" \
		NAMESPACE="$(NAMESPACE)" \
		VALUES_FILE="$(VALUES_FILE)" \
		IMAGE_TAG="$(IMAGE_TAG)" \
		bash "$(SCRIPTS)/deploy.sh"

rollback: ## Roll back Helm release (optional REVISION=N)
	@RELEASE_NAME="$(RELEASE_NAME)" \
		NAMESPACE="$(NAMESPACE)" \
		REVISION="$${REVISION:-}" \
		bash "$(SCRIPTS)/rollback.sh"

terraform-fmt: ## Format Terraform files
	@terraform fmt -recursive infra/terraform

terraform-validate: ## Validate Terraform root for TERRAFORM_ENV
	@root="infra/terraform/environments/$(TERRAFORM_ENV)"; \
	test -f "$$root/main.tf" || { echo "Missing $$root/main.tf" >&2; exit 1; }; \
	terraform -chdir="$$root" init -backend=false -input=false; \
	terraform -chdir="$$root" validate

terraform-plan: ## Create Terraform plan for TERRAFORM_ENV
	@root="infra/terraform/environments/$(TERRAFORM_ENV)"; \
	test -f "$$root/main.tf" || { echo "Missing $$root/main.tf" >&2; exit 1; }; \
	terraform -chdir="$$root" init -input=false; \
	terraform -chdir="$$root" plan -input=false

terraform-apply: ## Apply Terraform for TERRAFORM_ENV (review plan first)
	@root="infra/terraform/environments/$(TERRAFORM_ENV)"; \
	test -f "$$root/main.tf" || { echo "Missing $$root/main.tf" >&2; exit 1; }; \
	terraform -chdir="$$root" init -input=false; \
	terraform -chdir="$$root" apply

clean: ## Remove local build/cache artifacts
	@bash "$(SCRIPTS)/cleanup.sh"
