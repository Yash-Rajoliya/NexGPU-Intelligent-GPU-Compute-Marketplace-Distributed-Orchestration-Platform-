import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter, Trend } from 'k6/metrics';

const BASE_URL = __ENV.DGCM_CHECKPOINT_URL || 'http://localhost:8087';
const TOKEN = __ENV.DGCM_TEST_TOKEN || '';
const WORKLOAD_ID = __ENV.DGCM_CHECKPOINT_TEST_WORKLOAD_ID || 'ckpt-load-workload-01';
const PROFILE = (__ENV.DGCM_PERF_PROFILE || 'baseline').toLowerCase();

const checkpointDuration = new Trend('checkpoint_creation_duration_ms', true);
const checkpointAccepted = new Counter('checkpoint_creation_accepted_total');

const PROFILES = {
  baseline: {
    rate: 2,
    duration: '2m',
    preAllocatedVUs: 5,
    maxVUs: 25,
    p95: 5000,
    p99: 10000,
    maxErrRate: 0.05,
  },
  peak: {
    rate: 8,
    duration: '3m',
    preAllocatedVUs: 12,
    maxVUs: 60,
    p95: 7500,
    p99: 15000,
    maxErrRate: 0.06,
  },
  extreme: {
    rate: 20,
    duration: '3m',
    preAllocatedVUs: 25,
    maxVUs: 120,
    p95: 12000,
    p99: 20000,
    maxErrRate: 0.08,
  },
};

const activeProfile = PROFILES[PROFILE] || PROFILES.baseline;

export const options = {
  scenarios: {
    checkpoint_creation: {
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
    checkpoint_creation_duration_ms: [`p(95)<${activeProfile.p95}`, `p(99)<${activeProfile.p99}`],
  },
};

export default function () {
  const response = http.post(
    `${BASE_URL}/api/v1/workloads/${WORKLOAD_ID}/checkpoints`,
    JSON.stringify({ reason: 'k6-throughput-test', profile: PROFILE }),
    {
      headers: {
        'Content-Type': 'application/json',
        ...(TOKEN ? { Authorization: `Bearer ${TOKEN}` } : {}),
      },
      tags: { endpoint: 'checkpoint_creation', profile: PROFILE },
    },
  );

  checkpointDuration.add(response.timings.duration);

  const ok = check(response, {
    'checkpoint request accepted': (r) => [200, 201, 202].includes(r.status),
  });

  if (ok) {
    checkpointAccepted.add(1);
  }

  sleep(0.1);
}