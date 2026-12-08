# Load-Balancing Design

## 1. Purpose

Define load balancing for external API traffic, Kubernetes services, and internal application requests.

## 2. Traffic path

```text
Client
  |
Public DNS
  |
Cloud Load Balancer
  |
Kubernetes Ingress Controller
  |
API Gateway
  |
Internal Kubernetes Services
```

The exact topology may differ if the cloud load balancer integrates directly with Kubernetes Services or if a service mesh is introduced.

## 3. External traffic

Terminate external TLS at an approved load-balancing or ingress layer. Enforce HTTPS, appropriate request-size limits, connection timeouts, and rate limiting. Forward traffic only to intended gateway or console backends.

Do not expose internal application Services directly through public load balancers unless an explicit architecture decision authorizes it.

## 4. Kubernetes Services

Use ClusterIP Services for internal service discovery and traffic distribution. The service selector must match the corresponding workload labels, and `targetPort` must match a port actually exposed by the container.

Readiness probes should remove unready pods from normal Service traffic. Liveness probes should detect unrecoverable process failures rather than transient dependency outages.

## 5. Health checks

Configure health checks appropriate to each component:

- Gateway: HTTP health and readiness endpoints.
- Java services: Spring Boot Actuator endpoints, if enabled in the application.
- Prediction service: actual health endpoints implemented by the application.
- Provider agent: only configure network health checks if the agent exposes a listener.

A manifest's health-check path is not proof that the application implements that endpoint. Validate paths and status codes against the built container image.

## 6. Timeouts and retries

Set gateway, ingress, and client timeouts consistently with workload behavior. Avoid retries for non-idempotent operations unless the request includes an idempotency mechanism. Keep total retry time below the end-to-end deadline.

Long-running training jobs should be represented as asynchronous resources, not held open as long-running HTTP requests.

## 7. Scaling

Use HPA for stateless services when metrics and resource requests are configured. Select scaling signals based on the workload: CPU, memory, request rate, queue depth, and scheduling backlog can have different implications.

The scheduler requires coordination and atomic reservation semantics before horizontal scaling. More replicas without coordination can cause duplicate placements or over-allocation of GPU capacity.

## 8. Availability

Distribute critical stateless replicas across Availability Zones using topology spread constraints or equivalent scheduling rules. Configure disruption budgets where appropriate and ensure capacity is available for safe rolling updates.

Load balancing alone does not provide durable state, cross-region failover, or data consistency.

## 9. Security

- Restrict gateway access to approved ingress sources.
- Preserve client identity through trusted proxy headers only.
- Never accept user-supplied forwarding headers as authoritative without validation.
- Apply rate limits and authentication at the intended enforcement points.
- Keep internal health and administrative endpoints from public exposure.

## 10. Validation checklist

- [ ] Backend selectors and target ports match the workloads.
- [ ] Health endpoints exist and return expected results.
- [ ] TLS and host routing are tested.
- [ ] Timeout and retry policies are documented.
- [ ] Load tests cover expected peak request rates.
- [ ] Rolling updates do not cause avoidable downtime.
- [ ] Scheduler scaling has been validated against concurrency and reservation requirements.
