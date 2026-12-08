# DGCM Provider Console

The Provider Console lets GPU infrastructure providers inspect their profile,
clusters, GPUs, hosted workloads, and revenue.

## Stack

- React and TypeScript
- Vite
- React Router
- Tailwind CSS
- Vitest and React Testing Library

## Local development

From this directory:

```bash
npm install
npm run dev

The Vite development server listens on port 5174.
Configuration
Set VITE_API_BASE_URL to the API gateway base URL when the gateway is not
served from the same origin. Leave it empty to use relative API paths.

Example:
VITE_API_BASE_URL=http://localhost:8080 npm run dev


Vite variables are public client-side configuration. Never put secrets or
private credentials in VITE_* variables.
Build and test
npm run build
npm test


API expectations
The client currently expects endpoints for provider profile, metrics, clusters,
GPUs, workloads, and revenue under /v1. Align these paths and DTOs with the
actual API gateway routes before deployment.

The frontend does not replace backend authorization. Provider ownership,
tenant isolation, and access control must be validated by trusted backend
services for every request.
Container
Build from the repository root so the Dockerfile can access
apps/provider-console:
docker build -f apps/provider-console/Dockerfile -t dgcm-provider-console .


Current scope
This console uses the API contracts defined in this repository's frontend
types. Production deployment should add the repository-approved lockfile,
security headers, CSP, and environment-specific routing configuration.