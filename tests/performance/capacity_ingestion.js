import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.DGCM_CAPACITY_URL || 'http://localhost:8084';
const TOKEN = __ENV.DGCM_TEST_PROVIDER_TOKEN || '';
const PROVIDER_ID = __ENV.DGCM_TEST_PROVIDER_ID || 'load-test-provider';

export const options = {
  scenarios: {
    capacity_heartbeat_ingestion: {
      executor: 'constant-arrival-rate',
      rate: 10,
      timeUnit: '1s',
      duration: '3m',
      preAllocatedVUs: 10,
      maxVUs: 40,
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.02'],
    http_req_duration: ['p(95)<500', 'p(99)<1000'],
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
      tags: { endpoint: 'capacity_heartbeat' },
    },
  );

  check(response, {
    'heartbeat accepted': (r) => [200, 201, 202, 204].includes(r.status),
  });

  sleep(0.1);
}