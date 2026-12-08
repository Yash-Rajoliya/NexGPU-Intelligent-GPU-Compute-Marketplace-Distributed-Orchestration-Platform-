# Subnet Design

## 1. Purpose

Define subnet placement for the DGCM VPC, supporting Kubernetes services, managed data systems, external connectivity, and GPU workloads.

## 2. Placement model

| Subnet tier | Workloads | Routing |
|---|---|---|
| Public | Approved internet-facing load balancers | Internet Gateway |
| Private application | Kubernetes worker nodes and internal endpoints | Private routes; controlled NAT or VPC endpoints |
| Private data | Database and broker subnets | Private routes; no direct public ingress |
| Isolated compute (optional) | Tenant GPU workloads or dedicated compute pools | Explicitly controlled egress |

A managed service's subnet requirements may differ from ordinary EC2 placement. Use the provider's supported subnet-group configuration for each managed service.

## 3. Availability Zone layout

Create corresponding subnet tiers across each selected Availability Zone. Avoid placing all application capacity or all critical data resources in one zone.

For production, distribute node pools and stateless service replicas across zones. Confirm that the chosen managed database and messaging configuration supports the intended zone-failure behavior.

## 4. CIDR allocation

Allocate subnet ranges from the environment VPC CIDR with room for growth. The exact subnet sizes depend on node count, pod networking, GPU capacity, load balancers, interface endpoints, and managed service requirements.

Before deployment:

1. Calculate peak node and pod IP consumption.
2. Include surge capacity for rolling deployments.
3. Reserve space for autoscaling and future GPU pools.
4. Check ranges against VPN, provider, and peered-network CIDRs.
5. Document ownership and allocation for every subnet.

## 5. Kubernetes networking

Confirm whether the cluster CNI assigns VPC IPs directly to pods or uses a different model. For VPC-routed pod IPs, subnet sizing and prefix delegation settings may be critical to scaling.

Use separate node groups or equivalent scheduling boundaries for system services and tenant GPU workloads when required by security or capacity needs. Apply taints, tolerations, node selectors, and workload policies consistently.

## 6. Data subnet controls

Data subnets should not have direct internet ingress. Permit application access through narrowly scoped security-group rules and service identities. Use private DNS and private routing to avoid unnecessary public endpoints.

## 7. Egress

Private application subnets may use NAT or controlled egress gateways for software updates and approved external APIs. Tenant workload egress should be stricter than platform egress. Where possible, route cloud API access through VPC endpoints and apply endpoint policies.

## 8. Validation

- [ ] Every subnet is associated with the intended route table.
- [ ] Public IP assignment is disabled for private workloads.
- [ ] Database and broker subnet groups span the required zones.
- [ ] Pod IP and node IP capacity is sufficient.
- [ ] Cross-AZ data transfer costs are considered.
- [ ] No unintended route bypasses tenant isolation.
- [ ] Subnet and NAT utilization are monitored.
