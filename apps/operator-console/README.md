# DGCM Operator Console

The Operator Console provides an internal interface for monitoring and operating
the Dynamic GPU Cluster & AI Compute Marketplace.

## Features

- Platform dashboard and aggregate operational metrics
- Service health visibility
- Provider and cluster inventory
- GPU inventory and reported health
- Workload execution status
- Incident visibility
- Audit log review
- Operator session details and local dashboard preferences
- Reusable tables, status badges, form controls, and error states

## Technology

- React 18
- TypeScript
- Vite
- React Router
- Tailwind CSS

## Prerequisites

- Node.js 22 or a compatible supported Node.js release
- npm
- A running DGCM API gateway and identity service
- An operator account provisioned by the backend

## Required project files

This batch provides the requested operator pages and components. To run the
console as a standalone application, the project also needs:

- `src/main.tsx` to mount React and configure `BrowserRouter`
- `package.json` with React, React DOM, React Router, Vite, TypeScript,
  Tailwind CSS, and the build scripts
- `tsconfig.json` and `vite.config.ts`
- Tailwind and PostCSS configuration
- A route integration that makes `LoginPage` accessible before authentication

These files are not included in this batch.

## Configuration

Set `VITE_API_BASE_URL` to the API gateway origin if the API is not served from
the same origin as the frontend.

Example:

```bash
VITE_API_BASE_URL=http://localhost:8080

Only public frontend configuration belongs in VITE_* variables. Do not store
secrets or private credentials in them.
Expected API contracts
The current UI expects these endpoints:
Endpoint	Purpose
POST /v1/identity/login	Authenticate an operator
GET /v1/operator/dashboard	Aggregate dashboard summary
GET /v1/operator/metrics	Platform metrics
GET /v1/operator/services	Service status
GET /v1/operator/providers	Provider inventory
GET /v1/operator/clusters	Cluster inventory
GET /v1/operator/gpus	GPU inventory
GET /v1/operator/workloads	Workload inventory
GET /v1/operator/incidents	Incident list
GET /v1/operator/audit-logs	Audit events

These are frontend expectations, not confirmation that backend routes already
exist. Align endpoint paths, query parameters, authorization rules, pagination,
and response schemas with the implemented gateway and service controllers.

Collection endpoints should return either a JSON array or an object containing
an items or content array. Dashboard and metrics endpoints should return
the fields represented by the respective page interfaces.
Authentication and authorization
The login page expects a response shaped like:
{
  "accessToken": "<access-token>",
  "user": {
    "id": "operator-id",
    "email": "operator@example.com",
    "displayName": "Platform Operator",
    "roles": ["OPERATOR"]
  }
}


The frontend stores the access token and basic user profile in
sessionStorage. This is a client-side convenience, not a security boundary.
Use HTTPS in deployed environments, apply short-lived credentials and an
appropriate token lifecycle, and enforce operator roles on the backend for
every privileged endpoint.

The login page performs a client-side role check to improve usability. The
backend must independently authorize each request. If the identity service
uses different role names or response fields, update the frontend contract.

For stronger protection against token theft, consider a server-managed session
using secure, HttpOnly, SameSite cookies where compatible with the deployment
architecture.
Route integration
The existing Batch 17 routes.tsx does not yet register the Metrics, Settings,
or Login pages. Add routes for /metrics and /settings, and expose /login
before applying the authenticated console shell.

The existing Batch 17 App.tsx checks authentication before rendering its
routes. Without a public login route, an unauthenticated user cannot reach
LoginPage within the application. Update that guard when integrating this
batch.

AppShell, Navbar, and Sidebar are reusable layout components. If the
existing OperatorRoutes continues to render its own header and navigation,
avoid wrapping it in AppShell as well, since that would duplicate the layout.
Development and validation
Once the remaining project configuration and entry point are present:
npm install
npm run dev
npm run build
npm test


The exact available scripts depend on the package.json supplied by the
configuration batch.
Operational considerations
- Treat audit records as sensitive operational data and enforce access controls.
- Avoid exposing secrets, credentials, or sensitive tenant payloads in tables.
- Add pagination and server-side filtering for large inventories and audit logs.
- Use explicit loading, empty, and error states when displaying API data.
- Do not infer healthy service status when the monitoring endpoint is unavailable.
- Add automated tests for route guards, role restrictions, API error handling,
  and component rendering before production release.