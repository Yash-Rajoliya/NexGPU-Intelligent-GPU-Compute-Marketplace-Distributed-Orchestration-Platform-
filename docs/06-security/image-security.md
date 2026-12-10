# Image Security

## 1. Purpose

Define security requirements for container images used by DGCM services and tenant workloads, from build through admission, execution, and retirement.

## 2. Image provenance

Every production image should be traceable to:

- Source repository and commit.
- Build pipeline and builder identity.
- Base image digest.
- Dependency lockfiles.
- Build timestamp and release version.
- Vulnerability scan results.
- SBOM and provenance attestation.
- Signature identity and verification policy.

Tags are mutable labels and must not be treated as cryptographic identity. Deploy by immutable digest where practical.

## 3. Build controls

- Use isolated, maintained build runners.
- Pin base images and critical build dependencies.
- Avoid downloading arbitrary scripts during production builds.
- Do not include credentials in build arguments, environment variables that persist in layers, or copied files.
- Use multi-stage builds to minimize runtime content.
- Generate SBOMs and provenance records.
- Scan images before publication and deployment.
- Restrict who can publish to trusted registries.

## 4. Registry controls

- Require authenticated registry access.
- Apply role-based push, pull, delete, and retention permissions.
- Separate trusted platform images from tenant-submitted images.
- Enable immutable release tags or digest-based references.
- Log image publication and deletion.
- Replicate images only through approved mechanisms.
- Protect registry credentials and rate-limit unauthenticated access.

## 5. Admission verification

Before deployment, verify:

1. The image comes from an allowed registry.
2. The referenced digest exists and matches the approved artifact.
3. The signature is valid and issued by an approved identity.
4. Provenance satisfies policy.
5. The vulnerability policy is met or an approved exception exists.
6. Runtime security constraints are compatible with the workload's trust class.

A failed verification must deny admission and record the reason.

## 6. Tenant-provided images

Tenant images are untrusted inputs. Run them in an appropriate isolation class, prohibit privileged execution, restrict networking and mounted credentials, and enforce resource quotas. Scanning an image reduces known risks but does not prove it is benign.

## 7. Vulnerability response

When a new vulnerability affects an approved image:

- Identify deployed workloads by digest.
- Assess exploitability and exposure.
- Prioritize internet-facing and high-privilege components.
- Rebuild from patched bases and dependencies.
- Test and publish a replacement image.
- Roll out with health checks and rollback controls.
- Document exceptions and expiration dates.

## 8. Validation criteria

- Image digests are recorded in deployment metadata.
- Untrusted publishers cannot overwrite trusted releases.
- Signature failures block deployment.
- Tenant images cannot bypass runtime policy.
- Deployed images can be mapped to SBOM and source revision.
- Critical vulnerability remediation is tracked to closure.