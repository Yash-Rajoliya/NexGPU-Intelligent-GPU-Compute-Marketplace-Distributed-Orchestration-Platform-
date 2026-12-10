# Authentication

## 1. Purpose

Define how human users, tenants, providers, provider agents, services, and workloads establish identity before accessing platform resources.

Authentication establishes who or what is making a request. Authorization determines what that identity is allowed to do.

## 2. Principal types

- **Tenant user:** A human acting within a tenant account.
- **Tenant workload identity:** A workload-scoped identity for authorized service access.
- **Provider user:** An operator acting for a registered provider.
- **Provider agent:** An enrolled agent reporting and managing provider infrastructure.
- **Service identity:** A machine identity used by a platform service.
- **Platform operator:** A privileged identity for approved operational tasks.

These identities must not share unrestricted credentials.

## 3. Authentication methods

Use an established identity provider or standards-based authentication flow where appropriate. Browser sessions and delegated sign-in should use secure redirect, state, and nonce validation as applicable.

For APIs, support a documented token or credential scheme with issuer, audience, expiry, and signature validation. For service-to-service traffic, use short-lived workload credentials and mutually authenticated transport where supported.

## 4. Token validation

Validate:
- Signature against an approved key set
- Expected issuer and audience
- Expiration and not-before times
- Required subject and tenant claims
- Token type and intended use
- Revocation or session status where required

Do not trust identity claims supplied as ordinary headers unless they are derived from a verified credential by a trusted component and protected against direct client injection.

## 5. Provider-agent authentication

Enroll agents to a specific provider and cluster. Bind credentials to the expected identity and restrict them to approved reporting and operational functions.

Agent credentials must be unique, revocable, and rotatable. An agent must not gain administrative privileges or access another provider's resources by changing request parameters.

## 6. Service authentication

Every internal service must verify the caller's service identity and authorize the requested operation. Private network access alone is insufficient.

Use workload identity or managed credentials rather than static secrets embedded in source code, images, or repository configuration.

## 7. Session security

Use secure, HTTP-only cookies where appropriate, correct SameSite settings, CSRF defenses for cookie-authenticated state-changing requests, session expiry, and explicit logout/revocation behavior.

Protect account recovery and credential reset with equivalent security to the initial authentication process.

## 8. Credential lifecycle

Define issuance, storage, rotation, revocation, expiration, and emergency replacement. Revoke credentials promptly when an identity is disabled or compromise is suspected.

Never log access tokens, refresh tokens, passwords, private keys, or full authentication secrets.

## 9. Abuse protection

Apply rate limits and monitoring to login, token issuance, account recovery, agent enrollment, and credential verification. Detect repeated failures and suspicious authentication patterns without exposing account existence unnecessarily.

## 10. Audit

Record authentication successes and failures, identity enrollment, token or credential lifecycle events, privileged sign-ins, and security-relevant session changes. Avoid storing sensitive token contents.

## 11. Testing

Test expired tokens, wrong audiences, invalid signatures, revoked credentials, tenant-claim tampering, direct-header injection, clock skew, and service-identity misuse.