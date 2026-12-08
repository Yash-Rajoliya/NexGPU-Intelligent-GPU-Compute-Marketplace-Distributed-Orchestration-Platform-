# DNS Design

## 1. Purpose

Define DNS naming and resolution for public DGCM endpoints, Kubernetes service discovery, private infrastructure, and provider connectivity.

## 2. DNS zones

Maintain separate responsibilities for:

- **Public zone:** public API and approved console hostnames.
- **Private zone:** internal cloud endpoints and private service names where custom DNS is needed.
- **Kubernetes DNS:** discovery of Services and cluster-local endpoints.
- **Provider DNS:** resolution of the DGCM API endpoint from provider networks.

Use a domain controlled by the organization. Example hostnames in this document are placeholders.

## 3. Public names

Examples:

| Name | Purpose | Exposure |
|---|---|---|
| `api.example.com` | Public API | Public HTTPS endpoint |
| `operator.example.com` | Operator console | Restricted access recommended |
| `provider.example.com` | Provider-facing API, if separately exposed | Authenticated HTTPS |
| `status.example.com` | Optional status page | Public, non-sensitive status only |

Public DNS records should point to approved load-balancer or edge endpoints. Do not publish private node addresses, database endpoints, broker endpoints, or internal service IPs.

## 4. Kubernetes service discovery

Internal applications should use Kubernetes Service DNS rather than pod IPs. For example:

```text
<release-fullname>-identity.<namespace>.svc.cluster.local
<release-fullname>-workload.<namespace>.svc.cluster.local
<release-fullname>-scheduler.<namespace>.svc.cluster.local
```

The precise Service names must match the Helm release fullname, chart values, and deployed namespace.

Do not rely on a fixed release name in application configuration unless the release name is enforced operationally.

## 5. Private DNS

Use private hosted zones and private DNS for managed services when supported. Confirm VPC association, resolver behavior, forwarding rules, and cross-account access for every connected environment.

Private endpoints should resolve to private addresses from the intended network. Validate resolution from both application pods and operational tooling.

## 6. TLS and certificates

- Use valid certificates for all public HTTPS endpoints.
- Store Kubernetes TLS secrets in the namespace where the corresponding Ingress resides.
- Automate certificate renewal and alert on impending expiry.
- Use certificate validation for internal TLS connections as well.
- Avoid disabling certificate verification to work around DNS or trust-chain errors.

## 7. Caching and availability

DNS caching can delay endpoint changes. Choose TTLs according to failover needs and provider behavior; a short TTL does not guarantee immediate global convergence.

For multi-region failover, define health checks, routing policies, DNS TTLs, application recovery behavior, and database consistency requirements together.

## 8. Security

- Restrict who can modify public DNS records.
- Log and review DNS changes.
- Restrict tenant DNS egress according to the execution model.
- Prevent tenant workloads from resolving or reaching internal endpoints unnecessarily.
- Monitor suspicious DNS patterns and unexpected outbound destinations.

## 9. Validation checklist

- [ ] Public records point only to approved edge endpoints.
- [ ] Private zones resolve from the intended VPCs.
- [ ] Kubernetes Service names match deployed resources.
- [ ] TLS certificates are valid and renew automatically.
- [ ] DNS egress rules permit required resolver traffic.
- [ ] Failover and caching behavior have been tested.
- [ ] DNS changes are audited.
