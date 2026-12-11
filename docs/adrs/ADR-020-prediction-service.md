
# ADR-020: Isolated Prediction Service for Forecasting and Optimization

- **Status:** Proposed
- **Date:** 2026-10-13
- **Decision owners:** Data/ML Platform and Marketplace Architecture

## Context

DGCM may use forecasts for workload demand, capacity supply, expected job duration, or pricing inputs. Model inference and feature processing have different scaling, reliability, and deployment requirements from core transactional services.

## Decision

Provide prediction capabilities through a separately deployable service with versioned input/output schemas, model-version tracking, observability, and explicit fallback behavior.

Prediction results are advisory inputs to policy-constrained decisions. The service must not independently authorize allocations, bypass scheduler eligibility, or override approved pricing limits.

## Rationale

Separating prediction workloads allows independent scaling, model rollout, evaluation, and failure isolation while keeping business decisions in their authoritative services.

## Alternatives Considered

- **Embed models in every service:** can reduce network calls but duplicates runtime and model management.
- **One centralized synchronous model call for every decision:** simplifies model access but creates a critical-path dependency.
- **Offline predictions only:** reduces serving complexity but may be insufficient for some time-sensitive use cases.

## Consequences

Positive:
- Independent model deployment and scaling.
- Explicit model and feature versioning.
- Better monitoring of inference latency and prediction quality.

Trade-offs:
- Adds a network dependency and operational surface.
- Stale or unavailable predictions need defined fallback behavior.
- Model drift can degrade downstream decisions.
- Model outputs require validation and governance.

## Operational Requirements

- Version schemas, models, and feature definitions.
- Monitor latency, error rates, freshness, drift, and model quality.
- Define timeouts and safe fallback behavior.
- Validate output ranges and reject malformed predictions.
- Keep hard allocation, security, quota, and pricing controls in authoritative services.
- Test model rollback and serving failure.
- Evaluate downstream decision quality, not inference speed alone.

## Revisit When

Revisit based on prediction use cases, model serving volume, latency requirements, quality evidence, and operating cost.
