# Dependency Security

## 1. Purpose

Establish controls for third-party and internal dependencies used by DGCM services, frontends, agents, runtimes, and infrastructure automation.

## 2. Inventory

Maintain a dependency inventory covering:

- Java/Maven libraries.
- JavaScript/TypeScript packages.
- Python packages.
- Go modules.
- Container base images and operating-system packages.
- GPU drivers and device plugins.
- Kubernetes and Helm dependencies.
- Terraform providers and modules.
- Model-serving and AI framework dependencies.

Track direct and transitive dependencies, versions, source registries, and owning teams.

## 3. Selection and pinning

- Prefer maintained packages with clear ownership and release practices.
- Pin dependency versions and commit lockfiles.
- Verify package names and registry origins before adoption.
- Review license compatibility.
- Avoid dependencies that are abandoned, unmaintained, or unnecessary.
- Use internal mirrors or proxies for controlled dependency resolution where practical.

## 4. Scanning

Integrate software composition analysis into CI. Scan lockfiles, built artifacts, container images, and infrastructure dependencies. Findings should include package, affected version, vulnerability identifier, severity, exploitability context, and remediation recommendation.

Scanning must not be treated as proof that a package is safe. Unknown vulnerabilities and malicious packages may not appear in vulnerability databases.

## 5. Remediation policy

Set remediation targets by severity, exposure, and business impact. A recommended starting policy is:

- Critical, actively exploited vulnerability: assess immediately and mitigate as soon as operationally safe.
- Critical vulnerability without known exploitation: prioritize emergency assessment and a rapid patch.
- High severity: schedule prompt remediation with explicit ownership.
- Medium/low severity: address through normal maintenance based on exposure and risk.

Exact deadlines should be defined by the organization's approved vulnerability policy.

## 6. Exceptions

Every exception must identify the affected package and version, justification, compensating controls, accountable owner, approval, and expiry date. Expired exceptions must be re-evaluated; they must not silently become permanent.

## 7. Updates

Use automated update proposals where practical, but require review and tests for high-impact dependency changes. Validate API compatibility, security settings, performance, and rollback procedures. GPU drivers, CUDA libraries, and device plugins require compatibility testing against supported hardware and runtime versions.

## 8. Validation criteria

- Lockfiles are committed and checked for drift.
- CI scans direct and transitive dependencies.
- Vulnerability findings have owners and due dates.
- Exceptions expire and are reviewed.
- Dependency updates run relevant tests.
- Released artifacts can be mapped to their dependency inventory.