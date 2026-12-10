# Supply-Chain Security

## 1. Purpose

Protect DGCM against compromise of source code, dependencies, build systems, registries, deployment artifacts, and external service integrations.

## 2. Scope

The software supply chain includes application repositories, package registries, base images, compiler/toolchain images, CI runners, artifact storage, Helm charts, Terraform modules, Kubernetes manifests, provider-agent binaries, and model/runtime packages used for AI workloads.

## 3. Source control

- Require authenticated access and least-privilege repository permissions.
- Protect release branches and require review for sensitive changes.
- Require status checks before merging to protected branches.
- Review changes to CI workflows, deployment permissions, and dependency lockfiles.
- Prevent untrusted pull requests from accessing production secrets.
- Maintain traceability between source commits and released artifacts.

## 4. Build integrity

Use controlled and reproducible build practices where feasible. Build runners should be ephemeral or regularly rebuilt, isolated between trust domains, and prohibited from retaining unnecessary credentials or artifacts.

Record builder identity, source revision, dependencies, build parameters, and artifact digests. Sign release artifacts using protected signing identities.

## 5. Dependency provenance

- Use approved package registries and mirrors.
- Pin versions and maintain lockfiles.
- Review new direct and transitive dependencies.
- Scan for known vulnerabilities and suspicious packages.
- Detect dependency confusion and typosquatting risks.
- Avoid unreviewed dependencies from arbitrary repositories.
- Establish a process for urgent dependency removal or replacement.

## 6. Artifact attestation

Produce SBOMs and provenance attestations for release artifacts. Verify them at deployment time rather than merely storing them. Policies should define acceptable signer identities, source repositories, build workflows, and exception handling.

## 7. Infrastructure as code

Treat Terraform, Helm, Kubernetes YAML, and CI configuration as privileged code. Review IAM policies, public exposure, secret handling, network rules, and destructive operations. Run static checks before deployment and separate plan review from apply authorization for production.

## 8. Provider and accelerator ecosystem

Track trusted sources and versions for GPU drivers, device plugins, runtime components, Kubernetes add-ons, and Ray integration packages. Verify downloads and signatures where available. Test updates in a representative staging environment before production rollout.

## 9. Compromise response

If a dependency, builder, registry, or signing identity is compromised:

1. Freeze affected releases and revoke compromised credentials.
2. Identify all artifacts produced or consumed during the exposure window.
3. Compare digests and provenance records.
4. Rebuild affected artifacts using trusted infrastructure.
5. Rotate credentials accessible to the compromised component.
6. Deploy remediated artifacts and monitor for persistence.
7. Preserve evidence and document the supply-chain incident.

## 10. Validation criteria

- Production artifacts have traceable provenance.
- Critical dependencies are locked and scanned.
- CI secret exposure is restricted.
- Release signatures are verified by policy.
- Infrastructure changes receive review and automated checks.
- A compromised dependency or signing key can be traced to affected deployments.