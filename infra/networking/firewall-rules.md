# Firewall Rules and Network Access Matrix

## 1. Purpose

Define the expected traffic classes for DGCM. This document is a logical policy baseline; exact IP ranges, ports, and security-group identities must be confirmed in the deployed environment.

## 2. Traffic matrix

| Source | Destination | Protocol/port | Policy |
|---|---|---|---|
| External clients | Public load balancer | TCP 443 | Allow approved HTTPS ingress |
| Public load balancer | Ingress or gateway | Configured target port | Allow only from load-balancer sources |
| Gateway | Internal application services | Configured service ports | Allow within the application trust boundary |
| Application services | PostgreSQL | TCP 5432, if configured | Allow only from authorized service identities/groups |
| Application services | Kafka | Actual TLS listener, commonly TCP 9094 on MSK IAM configurations | Allow only authorized producers and consumers |
| Application services | Redis | Configured TLS or non-TLS port | Allow only authorized clients |
| Application services | DNS resolver | UDP/TCP 53 | Allow required name resolution |
| Checkpoint service | Object storage | HTTPS TCP 443 | Prefer private endpoint and scoped IAM |
| Provider agent | DGCM API endpoints | HTTPS TCP 443 | Allow authenticated outbound API calls |
| Monitoring collectors | Metrics endpoints | Configured metrics port | Allow only from monitoring components |
| Tenant workload | Public internet | HTTPS TCP 443, if required | Deny by default; allow through controlled egress |
| Tenant workload | Cloud metadata endpoint | Provider-specific | Block unless explicitly required and safely mediated |
| Tenant workload | Platform control-plane ports | Internal service ports | Deny by default |

## 3. Enforcement layers

Use multiple controls:

1. VPC route tables to constrain reachable networks.
2. Security groups for stateful resource-level access.
3. Network ACLs only for additional subnet-level controls where operationally justified.
4. Kubernetes NetworkPolicies for pod ingress and egress.
5. Application authorization and service authentication for identity-aware access.
6. Egress proxy or CNI-specific policy for FQDN-aware restrictions where needed.

Do not assume that a Kubernetes NetworkPolicy can filter traffic by DNS name. Standard NetworkPolicy rules use pod selectors, namespace selectors, IP blocks, and ports.

## 4. Default-deny approach

Begin with a documented traffic inventory. Apply default-deny policies only after required DNS, database, messaging, cache, object-storage, telemetry, and control-plane flows have explicit allow rules.

A default-deny egress policy without required allow rules can make services appear unhealthy even though their pods are running. Test readiness, migrations, message consumption, checkpoint operations, and monitoring after applying policy changes.

## 5. Change validation

For every policy update:

- Test the allowed flow from the expected source.
- Test a prohibited flow and confirm it fails.
- Inspect firewall or CNI logs.
- Check application logs for connection timeouts and DNS failures.
- Confirm policy enforcement is enabled in the selected CNI.
- Keep a rollback path for production changes.

## 6. Emergency access

Emergency access must be authenticated, time-limited, audited, and revoked after use. Avoid permanent broad firewall exceptions as an incident workaround.
