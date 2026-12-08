# Dynamic GPU Marketplace — Web Console

The web console is the tenant-facing UI for submitting AI workloads, browsing GPU
capacity, bidding on marketplace listings, tracking checkpoints, and reviewing billing.

## Technology

- React and TypeScript
- Vite
- Tailwind CSS
- Vitest and React Testing Library
- Fetch-based API client

## Requirements

- Node.js 22+
- npm 10+
- A running API gateway and identity service for end-to-end functionality

## Local development

From this directory:

```bash
npm ci
cp .env.example .env.local
npm run dev