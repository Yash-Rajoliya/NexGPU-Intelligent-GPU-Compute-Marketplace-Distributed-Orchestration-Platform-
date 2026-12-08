# Security Groups

## 1. Objective

Define stateful network boundaries for DGCM infrastructure. Security groups complement, but do not replace, Kubernetes NetworkPolicies, workload authentication, TLS, and application authorization.

## 2. Recommended groups

| Security group | Inbound | Outbound |
|---|---|---|
| Public load balancer | Approved HTTPS traffic from intended client ranges | Gateway or ingress target ports |
| Kubernetes nodes | Required cluster and node communication only | Approved internal services, DNS, endpoints, and controlled egress |
| PostgreSQL | Database port from approved application security groups | Required managed-service responses and dependencies |
| Kafka | Broker listener from approved producer/consumer groups | Required broker and managed-service communication |
| Redis | Cache port from approved application groups | Required managed-service responses |
| Provider nodes | Explicitly approved management and agent traffic | Authenticated control-plane APIs and approved telemetry |
| Tenant compute | No broad inbound management access | Explicit workload-specific egress |

The table is logical guidance. Actual rules must match the chosen cluster and managed-service architecture.

## 3. Rule design

- Prefer source security-group references over large CIDR allowlists.
- Restrict public ingress to the actual listener ports.
- Never expose PostgreSQL, Redis, Kafka, node SSH, or internal service ports directly to the internet.
- Permit administrative access only through approved access paths, such as a managed session service, VPN, or controlled bastion.
- Avoid broad outbound rules where enforceable egress requirements are known.
- Document any temporary exception with an owner, expiry date, and rollback plan.

## 4. Application-to-data flows

Application security groups should reach only the required data services and listener ports. Do not grant every service access to every database by default. Use distinct groups for sensitive services where practical, and enforce tenant-level authorization in the application.

## 5. Provider connectivity

Provider agents should make outbound connections to documented DGCM APIs whenever possible. Do not require arbitrary inbound connections to provider nodes. Rotate credentials and use TLS. If private connectivity is used, scope routes and security-group rules to the participating networks.

## 6. GPU workloads

Treat user-supplied workloads as untrusted. Avoid broad east-west connectivity between tenant nodes and platform nodes. Restrict access to metadata endpoints, cluster management interfaces, and private service networks. Use separate node pools or network boundaries where the threat model requires them.

## 7. Change management

For each rule change, record:

- Business or operational purpose.
- Source, destination, protocol, and port.
- Resource owner.
- Expected traffic volume and direction.
- Validation test and rollback procedure.
- Review or expiry date for temporary rules.

## 8. Monitoring

Alert on unexpected public ingress, broad port ranges, new rules allowing administrative access, and changes to critical data-service groups. Review security-group changes through code review and infrastructure plans.
