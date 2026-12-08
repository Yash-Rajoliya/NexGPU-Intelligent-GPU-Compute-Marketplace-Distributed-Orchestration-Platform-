# Networking Architecture

## 1. Purpose

This document defines the network architecture for the Dynamic GPU Cluster & AI Compute Marketplace (DGCM). The design separates public API access, internal control-plane traffic, provider connectivity, data services, and tenant workload traffic.

## 2. Design principles

- **Private by default:** application services, databases, Kafka, Redis, and GPU nodes should not be publicly reachable unless explicitly required.
- **Layered controls:** use VPC routing, security groups, Kubernetes NetworkPolicies, workload identity, TLS, and application authorization together.
- **Least privilege:** permit only documented source-to-destination flows and required ports.
- **Tenant isolation:** separate tenant execution environments from marketplace and platform control-plane services.
- **Observable traffic:** record load-balancer access, flow logs, network-denial events, and relevant application traces.
- **Resilient connectivity:** avoid routing all service-to-service traffic through a single public endpoint.
- **Infrastructure as code:** version network resources and policy changes alongside application releases.

## 3. Logical topology

```text
Internet / Provider Clients
          |
     DNS + TLS
          |
   Public Load Balancer
          |
   Ingress / API Gateway
          |
  Kubernetes Private Subnets
   |        |         |
 Identity  Workload  Marketplace
   |        |         |
   +--- Internal Services ---+
          |
   Private Data Subnets
   PostgreSQL / Kafka / Redis
          |
   Object Storage via Private
   Endpoint where supported

Provider GPU Nodes / Agent
          |
Authenticated Private API
or controlled public API
          |
Capacity / Workload / Checkpoint

Tenant GPU Workloads
          |
Isolated execution networks
and controlled egress
```

## 4. Network zones

| Zone | Purpose | Exposure |
|---|---|---|
| Public edge | DNS, TLS termination, public load balancers | Internet-facing, tightly restricted |
| Application | Gateway and internal services | Private subnets |
| Data | PostgreSQL, Kafka, Redis | Private subnets; no public IPs |
| Provider | Provider agent and GPU node management | Private or explicitly allowlisted connectivity |
| Tenant execution | User-submitted AI/ML workloads | Isolated, controlled egress |
| Operations | Monitoring, logging, administration | Restricted operator access |
| Management | Cloud APIs, secrets, control-plane access | IAM and private endpoints where possible |

## 5. Traffic classes

### North-south traffic

External requests enter through DNS, TLS, a load balancer, and the API gateway. Direct internet access to internal service ports is prohibited.

### East-west traffic

Services use Kubernetes Service DNS names and authenticated application protocols. Use TLS or mTLS where supported, especially across trust boundaries.

### Data traffic

Applications access databases, Kafka, Redis, and object storage using private endpoints or private routing where available. Credentials are retrieved from the approved secret-management mechanism.

### Provider traffic

Provider agents authenticate with short-lived or rotated credentials and use only the APIs required for registration, heartbeat, capacity reporting, and workload coordination. Publicly exposing node-management ports is prohibited.

### Tenant traffic

Tenant workloads must not access cloud metadata services, control-plane endpoints, other tenants, or internal service networks unless a narrowly scoped capability explicitly permits it.

## 6. AWS VPC baseline

- Deploy application and data workloads in private subnets across at least two Availability Zones.
- Place internet-facing load balancers in public subnets only when public access is required.
- Use NAT gateways or controlled egress infrastructure for workloads that need outbound internet access.
- Prefer VPC endpoints for supported AWS services.
- Use security groups as stateful boundaries and Kubernetes NetworkPolicies for pod-level traffic control.
- Enable VPC Flow Logs and retain them according to security and operational requirements.
- Use separate development, staging, and production environments and isolate their credentials and network resources.

## 7. Availability and failure domains

Spread stateless services across Availability Zones. Use managed database and messaging configurations that support the required availability target. Ensure subnet sizing allows for node pools, pod IP allocation, rolling updates, and autoscaling.

Do not assume that multiple Kubernetes replicas automatically make the scheduler safe for concurrent placement. Scheduling requires durable state, atomic resource reservation, idempotency, and leader election or distributed leases where appropriate.

## 8. Security controls

1. TLS for external API access.
2. Authentication and authorization for provider and tenant API calls.
3. Private data endpoints and restrictive security groups.
4. Default-deny Kubernetes NetworkPolicies with reviewed allow rules.
5. DNS and egress restrictions for tenant workloads.
6. Cloud IAM roles and workload identity rather than embedded long-lived cloud keys.
7. Auditable changes to routes, firewall rules, security groups, and policies.
8. Periodic connectivity tests and security reviews.

## 9. Operational requirements

Monitor load-balancer health, DNS resolution, connection failures, dropped packets, connection saturation, NAT utilization, pod network errors, and data-service reachability. Alert on unexpected public endpoints, broad ingress rules, and denied control-plane traffic.

## 10. Implementation checklist

- [ ] VPC CIDR and subnet sizing reviewed.
- [ ] Public and private route tables separated.
- [ ] Databases and brokers have no public exposure.
- [ ] Security groups follow least privilege.
- [ ] Kubernetes NetworkPolicies tested against actual CNI behavior.
- [ ] Provider access path and credential rotation documented.
- [ ] Tenant workload egress restricted and tested.
- [ ] Private endpoints configured where appropriate.
- [ ] Flow logs, metrics, and alerts enabled.
- [ ] Disaster recovery and multi-region requirements documented.

## 11. Assumptions

This is a reference design. Final CIDRs, ports, AWS services, DNS zones, Kubernetes CNI, compliance requirements, and availability targets must be confirmed for the deployment environment.
