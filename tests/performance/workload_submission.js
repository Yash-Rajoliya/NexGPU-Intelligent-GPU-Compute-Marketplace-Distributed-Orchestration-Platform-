import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter, Trend } from 'k6/metrics';

const BASE_URL = __ENV.DGCM_GATEWAY_URL || 'http://localhost:8080';
const TOKEN = __ENV.DGCM_TEST_TOKEN || '';
const PROFILE = (__ENV.DGCM_PERF_PROFILE || 'baseline').toLowerCase();

const submissionDuration = new Trend('workload_submission_duration_ms', true);
const submissionAccepted = new Counter('workload_submission_accepted_total');

const PROFILES = {
  baseline: {
    startRate: 2,
    preAllocatedVUs: 10,
    maxVUs: 50,
    stages: [
      { target: 5, duration: '30s' },
      { target: 10, duration: '2m' },
      { target: 2, duration: '30s' },
    ],
    p95: 1200,
    p99: 2500,
    maxErrRate: 0.02,
  },
  peak: {
    startRate: 5,
    preAllocatedVUs: 25,
    maxVUs: 120,
    stages: [
      { target: 15, duration: '45s' },
      { target: 35, duration: '3m' },
      { target: 5, duration: '45s' },
    ],
    p95: 1800,
    p99: 3500,
    maxErrRate: 0.03,
  },
  extreme: {
    startRate: 10,
    preAllocatedVUs: 50,
    maxVUs: 250,
    stages: [
      { target: 30, duration: '1m' },
      { target: 75, duration: '3m' },
      { target: 10, duration: '1m' },
    ],
    p95: 3000,
    p99: 5500,
    maxErrRate: 0.05,
  },
};

const activeProfile = PROFILES[PROFILE] || PROFILES.baseline;

export const options = {
  scenarios: {
    workload_submission: {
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
    workload_submission_duration_ms: [`p(95)<${activeProfile.p95}`, `p(99)<${activeProfile.p99}`],
  },
};

export default function () {
  const payload = JSON.stringify({
    name: `load-test-${__VU}-${__ITER}`,
    image: 'busybox:1.36',
    command: ['sh', '-c', 'echo performance-test'],
    gpuCount: 1,
    maxRuntimeSeconds: 60,
  });

  const response = http.post(`${BASE_URL}/api/v1/workloads`, payload, {
    headers: {
      'Content-Type': 'application/json',
      ...(TOKEN ? { Authorization: `Bearer ${TOKEN}` } : {}),
    },
    tags: { endpoint: 'workload_submission', profile: PROFILE },
  });

  submissionDuration.add(response.timings.duration);

  const ok = check(response, {
    'submission accepted': (r) => [200, 201, 202].includes(r.status),
    'response has a body': (r) => r.body !== null && r.body.length > 0,
  });

  if (ok) {
    submissionAccepted.add(1);
  }

  sleep(0.05);
}