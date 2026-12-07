import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter, Trend } from 'k6/metrics';

const BASE_URL = __ENV.DGCM_CAPACITY_URL || 'http://localhost:8084';
const TOKEN = __ENV.DGCM_TEST_PROVIDER_TOKEN || '';
const PROVIDER_ID = __ENV.DGCM_TEST_PROVIDER_ID || 'load-test-provider';
const PROFILE = (__ENV.DGCM_PERF_PROFILE || 'baseline').toLowerCase();

const heartbeatDuration = new Trend('capacity_heartbeat_duration_ms', true);
const heartbeatAccepted = new Counter('capacity_heartbeat_accepted_total');

const PROFILES = {
  baseline: {
    rate: 10,
    duration: '3m',
    preAllocatedVUs: 10,
    maxVUs: 50,
    p95: 600,
    p99: 1200,
    maxErrRate: 0.02,
  },
  peak: {
    rate: 35,
    duration: '4m',
    preAllocatedVUs: 20,
    maxVUs: 100,
    p95: 900,
    p99: 1800,
    maxErrRate: 0.03,
  },
  extreme: {
    rate: 90,
    duration: '4m',
    preAllocatedVUs: 40,
    maxVUs: 200,
    p95: 1500,
    p99: 3000,
    maxErrRate: 0.05,
  },
};

const activeProfile = PROFILES[PROFILE] || PROFILES.baseline;

export const options = {
  scenarios: {
    capacity_heartbeat_ingestion: {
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
    capacity_heartbeat_duration_ms: [`p(95)<${activeProfile.p95}`, `p(99)<${activeProfile.p99}`],
  },
};

export default function () {
  const payload = JSON.stringify({
    providerId: PROVIDER_ID,
    agentVersion: 'k6-load-test',
    status: 'HEALTHY',
    reportedAt: new Date().toISOString(),
    nodes: [
      {
        nodeId: `load-node-${__VU}`,
        gpus: [
          {
            gpuId: `load-gpu-${__VU}`,
            type: 'A100-80GB',
            memoryGiB: 80,
          },
        ],
      },
    ],
  });

  const response = http.post(
    `${BASE_URL}/api/v1/capacity/heartbeats`,
    payload,
    {
      headers: {
        'Content-Type': 'application/json',
        ...(TOKEN ? { Authorization: `Bearer ${TOKEN}` } : {}),
      },
      tags: { endpoint: 'capacity_heartbeat', profile: PROFILE },
    },
  );

  heartbeatDuration.add(response.timings.duration);

  const ok = check(response, {
    'heartbeat accepted': (r) => [200, 201, 202, 204].includes(r.status),
  });

  if (ok) {
    heartbeatAccepted.add(1);
  }

  sleep(0.05);
}