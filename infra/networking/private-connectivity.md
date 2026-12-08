# Private Connectivity

## 1. Purpose

Describe secure private connectivity between DGCM cloud resources, provider environments, and operational systems.

## 2. Connectivity options

| Option | Suitable use | Key considerations |
|---|---|---|
| VPC endpoints / PrivateLink | Access supported cloud services or expose selected services privately | Service support, endpoint policies, DNS |
| VPC peering | Connect specific VPCs | Non-transitive routing, CIDR overlap |
| Transit Gateway | Connect multiple VPCs and networks | Route-table segmentation, scale, cost |
| Site-to-site VPN | Encrypted connectivity to provider or enterprise networks | Availability, throughput, tunnel monitoring |
| Dedicated private circuit | Predictable enterprise or provider connectivity | Provisioning, redundancy, cost |
| Public HTTPS API | Providers without private network connectivity | Strong authentication, rate limits, TLS, abuse controls |

Choose connectivity based on provider capabilities, expected traffic, latency, cost, and security requirements.

## 3. Provider onboarding

Not every GPU provider will have a private connection to DGCM. Support an authenticated public HTTPS API path where necessary, with private connectivity as an option for trusted enterprise providers.

Provider agents should:

1. Authenticate using approved credentials.
2. Validate TLS certificates.
3. Send heartbeat and capacity information through documented endpoints.
4. Request only authorized workload and checkpoint operations.
5. Rotate credentials and report suspicious connectivity failures.

Do not require inbound SSH or arbitrary management ports from the public internet.

## 4. Routing and segmentation

- Avoid overlapping CIDRs between VPCs and provider networks.
- Keep routing explicit and scoped to necessary destinations.
- Do not assume VPC peering is transitive.
- Separate management traffic from tenant workload traffic.
- Restrict cross-account and cross-region routes.
- Document asymmetric routing and stateful firewall implications.

## 5. Private endpoints

Use private endpoints for supported cloud services where the security and cost model justify them. Apply endpoint policies where available, restrict DNS resolution to intended clients, and monitor endpoint usage.

Private connectivity does not replace IAM, application authorization, TLS, or workload identity.

## 6. Tenant isolation

Tenant workloads should not automatically inherit access to the platform's private networks. Use dedicated execution boundaries and explicit egress controls. If tenants need to access external datasets or registries, define a narrow and auditable access path.

## 7. Operations

Monitor VPN tunnel state, route changes, packet loss, throughput, endpoint errors, and private DNS resolution. Test failover for redundant links rather than assuming that a configured backup works.

## 8. Validation checklist

- [ ] Provider connectivity mode is documented per provider.
- [ ] CIDRs do not overlap.
- [ ] Private routes are limited to required destinations.
- [ ] Authentication and TLS work over each connectivity path.
- [ ] Tenant workloads cannot inherit unrestricted platform access.
- [ ] Redundant links and failover have been tested.
- [ ] Routing and endpoint changes are audited.
