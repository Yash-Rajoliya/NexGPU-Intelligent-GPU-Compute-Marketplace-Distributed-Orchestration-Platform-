# Network Security

## 1. Purpose

Define network controls that protect public APIs, internal services, provider infrastructure, GPU workloads, data stores, and cross-region communication.

## 2. Network zones

Separate network access into controlled zones, such as:
- Public ingress
- API gateway and edge services
- Internal application services
- Databases, caches, and message brokers
- Provider-managed compute nodes
- Tenant workload networks
- Observability and administrative systems
- Regional and external data services

Exact topology depends on the deployment environment, but every permitted path must have a documented purpose.

## 3. Default-deny policy

Deny inbound and outbound traffic unless explicitly allowed. Define rules by source identity or zone, destination, protocol, port, and operational purpose.

Avoid unrestricted east-west access between microservices merely because they share a cluster or virtual network.

## 4. External ingress

Expose only approved public endpoints through controlled ingress or gateway components. Apply TLS, authentication, rate limiting, request validation, and suitable denial-of-service protections.

Do not expose database, broker, internal metrics, provider-agent administration, or cluster-management endpoints publicly without a documented and tightly controlled requirement.

## 5. Service-to-service traffic

Authenticate internal service calls and use TLS or mutual TLS where supported. Restrict network paths to required service dependencies and validate caller identity at the application layer.

Network membership alone must not grant access to sensitive operations.

## 6. Provider-agent communication

Use authenticated outbound agent communication where feasible to reduce inbound exposure on provider infrastructure. Restrict agent permissions and allowed destinations.

A provider agent should not establish an unrestricted tunnel into the platform's administrative network.

## 7. Workload networking

Isolate tenant workloads and restrict egress according to workload policy. Prevent unauthorized access to host management services, internal service discovery, other tenants, and cloud metadata endpoints.

Where arbitrary Internet access is needed, consider controlled egress, DNS policy, and monitoring for abuse.

## 8. Data services

Limit database, cache, broker, and object-storage access to approved workloads. Require authentication, encryption in transit where supported, and scoped permissions.

Avoid publishing internal service ports through general-purpose ingress or load balancers.

## 9. Cross-region security

Use authenticated encrypted connections for inter-region replication and control-plane communication. Validate data residency requirements before moving workloads, checkpoints, logs, or datasets across regional boundaries.

Define behavior during network partitions so two controllers cannot independently commit conflicting ownership of the same allocation.

## 10. DNS and egress controls

Use trusted DNS configuration and monitor suspicious resolution patterns. Restrict access to internal address ranges and metadata services where unnecessary.

Validate callback and external URL destinations to reduce SSRF risk.

## 11. Administrative access

Use approved access paths, strong authentication, least privilege, and audit logging. Restrict direct host and cluster access and review emergency access after use.

## 12. Network observability

Collect flow logs and relevant firewall, gateway, DNS, and connection events. Monitor unexpected cross-zone traffic, denied connections, unusual egress volume, and repeated connection attempts.

Avoid logging sensitive payloads unnecessarily.

## 13. Resilience

Document dependencies on DNS, ingress, network policies, service discovery, and cross-region links. Test failure and recovery behavior without weakening security controls as a workaround.

## 14. Verification

Validate deployed security groups, firewall rules, Kubernetes NetworkPolicies, ingress configuration, service exposure, and egress rules. A written network policy is not evidence that the running infrastructure enforces it.