# VPC Design

## 1. Objective

Provide isolated network infrastructure for the DGCM application, data services, provider integration, and tenant compute workloads.

## 2. Environment separation

Use separate AWS accounts or equivalent strong boundaries for development, staging, and production when practical. At minimum, separate VPCs, credentials, secrets, routing, and deployment permissions.

| Environment | Suggested CIDR example | Notes |
|---|---|---|
| Development | `10.10.0.0/16` | Non-production integrations and test workloads |
| Staging | `10.20.0.0/16` | Production-like validation |
| Production | `10.30.0.0/16` | Restricted access and change controls |

These are examples only. Check all existing corporate, VPN, provider, peered VPC, and on-premises ranges before selecting CIDRs.

## 3. Availability Zones

Use at least two Availability Zones for production; use three where the service availability and cost model justify it. Create public and private subnet tiers in each selected zone.

## 4. Subnet tiers

- **Public edge:** internet-facing load balancers and any explicitly required public ingress resources.
- **Private application:** Kubernetes worker nodes, internal services, and service endpoints.
- **Private data:** managed database and broker subnets, isolated from direct internet routes.
- **Optional isolated compute:** dedicated subnets or node pools for tenant GPU workloads, based on the chosen isolation model.

Do not place databases, Kafka brokers, Redis, or tenant execution nodes in public subnets.

## 5. Routing

Public route tables may use an Internet Gateway for approved public-edge resources. Private application subnets can use NAT gateways for controlled internet egress where required. Data subnets should avoid general-purpose internet routes unless a documented dependency requires them.

Prefer VPC endpoints for AWS services that support them. Keep route tables scoped to the minimum necessary destinations.

## 6. Security groups

Create purpose-specific security groups for the load balancer, Kubernetes nodes or control-plane access, database, broker, cache, and managed endpoints. Use references to source security groups instead of broad CIDR rules where possible.

Avoid unrestricted inbound rules such as `0.0.0.0/0` for SSH, database, broker, or cache ports.

## 7. DNS

Enable VPC DNS support and hostnames. Use private hosted zones for internal service discovery where appropriate. Public API hostnames should resolve only to approved edge endpoints.

## 8. Observability

Enable VPC Flow Logs for relevant VPC, subnet, or network-interface scopes. Export logs to the approved destination with retention, access control, and alerting.

## 9. Capacity and IP planning

Estimate addresses for worker nodes, pods, load balancers, interface endpoints, scaling events, and replacement capacity. If using an IP-per-pod CNI model, reserve sufficient subnet capacity for peak pod density and rolling deployments.

Revisit CIDR allocations before introducing additional clusters, provider networks, or cross-region connectivity.

## 10. Validation checklist

- [ ] CIDRs do not overlap with connected networks.
- [ ] Public and private subnet routes are reviewed.
- [ ] Data resources have no unintended public access.
- [ ] NAT and endpoint costs are understood.
- [ ] Security groups are reviewed against a documented traffic matrix.
- [ ] Flow Logs are enabled and accessible to operators.
- [ ] Subnet free-IP capacity is monitored.
- [ ] Terraform state and deployment permissions are secured.
