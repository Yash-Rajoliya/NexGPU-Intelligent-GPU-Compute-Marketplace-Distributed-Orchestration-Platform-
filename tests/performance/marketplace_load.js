import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter, Trend } from 'k6/metrics';

const BASE_URL = __ENV.DGCM_GATEWAY_URL || 'http://localhost:8080';
const TOKEN = __ENV.DGCM_TEST_TOKEN || '';
const PROFILE = (__ENV.DGCM_PERF_PROFILE || 'baseline').toLowerCase();

const marketplaceReadDuration = new Trend('marketplace_read_duration_ms', true);
const marketplaceReadSuccess = new Counter('marketplace_read_success_total');

const PROFILES = {
  baseline: {
    rate: 20,
    duration: '3m',
    preAllocatedVUs: 10,
    maxVUs: 60,
    p95: 600,
    p99: 1200,
    maxErrRate: 0.02,
  },
  peak: {
    rate: 60,
    duration: '4m',
    preAllocatedVUs: 25,
    maxVUs: 140,
    p95: 900,
    p99: 1800,
    maxErrRate: 0.03,
  },
  extreme: {
    rate: 150,
    duration: '4m',
    preAllocatedVUs: 60,
    maxVUs: 300,
    p95: 1500,
    p99: 3000,
    maxErrRate: 0.05,
  },
};

const activeProfile = PROFILES[PROFILE] || PROFILES.baseline;

export const options = {
  scenarios: {
    marketplace_reads: {
      executor: 'constant-arrival-rate',
      rate: activeProfile.rate,
      timeUnit: '1s',
      duration: activeProfile.duration,
      preAllocatedVUs: activeProfile.preAllocatedVUs,
      maxVUs: activeProfile.maxVUs,
    },
  },
  thresholds: {
    http_req_failed: [`rate<${activeProfile.maxErrRate}`],
    http_req_duration: [`p(95)<${activeProfile.p95}`, `p(99)<${activeProfile.p99}`],
    marketplace_read_duration_ms: [`p(95)<${activeProfile.p95}`, `p(99)<${activeProfile.p99}`],
  },
};

export default function () {
  const response = http.get(`${BASE_URL}/api/v1/marketplace/offers`, {
    headers: {
      ...(TOKEN ? { Authorization: `Bearer ${TOKEN}` } : {}),
    },
    tags: { endpoint: 'marketplace_offers', profile: PROFILE },
  });

  marketplaceReadDuration.add(response.timings.duration);

  const ok = check(response, {
    'offers endpoint responds successfully': (r) => r.status === 200,
    'response is JSON': (r) =>
      (r.headers['Content-Type'] || '').includes('application/json'),
  });

  if (ok) {
    marketplaceReadSuccess.add(1);
  }

  sleep(0.05);
}