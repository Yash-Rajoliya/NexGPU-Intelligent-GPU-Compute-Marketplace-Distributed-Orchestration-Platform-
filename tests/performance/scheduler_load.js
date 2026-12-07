import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter, Trend } from 'k6/metrics';

const BASE_URL = __ENV.DGCM_GATEWAY_URL || 'http://localhost:8080';
const TOKEN = __ENV.DGCM_TEST_TOKEN || '';
const PROFILE = (__ENV.DGCM_PERF_PROFILE || 'baseline').toLowerCase();

const schedulerDuration = new Trend('scheduler_request_duration_ms', true);
const schedulerAccepted = new Counter('scheduler_request_accepted_total');

const PROFILES = {
  baseline: {
    startRate: 2,
    preAllocatedVUs: 10,
    maxVUs: 60,
    stages: [
      { target: 5, duration: '30s' },
      { target: 15, duration: '2m' },
      { target: 3, duration: '30s' },
    ],
    p95: 1500,
    p99: 3000,
    maxErrRate: 0.02,
  },
  peak: {
    startRate: 5,
    preAllocatedVUs: 25,
    maxVUs: 140,
    stages: [
      { target: 20, duration: '45s' },
      { target: 45, duration: '3m' },
      { target: 10, duration: '45s' },
    ],
    p95: 2200,
    p99: 4200,
    maxErrRate: 0.03,
  },
  extreme: {
    startRate: 10,
    preAllocatedVUs: 60,
    maxVUs: 280,
    stages: [
      { target: 40, duration: '1m' },
      { target: 100, duration: '3m' },
      { target: 15, duration: '1m' },
    ],
    p95: 3500,
    p99: 6500,
    maxErrRate: 0.05,
  },
};

const activeProfile = PROFILES[PROFILE] || PROFILES.baseline;

export const options = {
  scenarios: {
    scheduler_requests: {
      executor: 'ramping-arrival-rate',
      startRate: activeProfile.startRate,
      timeUnit: '1s',
      preAllocatedVUs: activeProfile.preAllocatedVUs,
      maxVUs: activeProfile.maxVUs,
      stages: activeProfile.stages,
    },
  },
  thresholds: {
    http_req_failed: [`rate<${activeProfile.maxErrRate}`],
    http_req_duration: [`p(95)<${activeProfile.p95}`, `p(99)<${activeProfile.p99}`],
    scheduler_request_duration_ms: [`p(95)<${activeProfile.p95}`, `p(99)<${activeProfile.p99}`],
  },
};

export default function () {
  const payload = JSON.stringify({
    name: `scheduler-load-${__VU}-${__ITER}`,
    image: 'busybox:1.36',
    command: ['sh', '-c', 'echo scheduler-load'],
    gpuCount: 1,
    constraints: { allowedRegions: ['test-region'] },
  });

  const response = http.post(`${BASE_URL}/api/v1/workloads`, payload, {
    headers: {
      'Content-Type': 'application/json',
      ...(TOKEN ? { Authorization: `Bearer ${TOKEN}` } : {}),
    },
    tags: { endpoint: 'scheduler_submission', profile: PROFILE },
  });

  schedulerDuration.add(response.timings.duration);

  const ok = check(response, {
    'scheduler request accepted': (r) => [200, 201, 202].includes(r.status),
  });

  if (ok) {
    schedulerAccepted.add(1);
  }

  sleep(0.05);
}