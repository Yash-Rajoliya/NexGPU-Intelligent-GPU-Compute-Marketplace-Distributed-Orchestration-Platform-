import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.DGCM_CHECKPOINT_URL || 'http://localhost:8087';
const TOKEN = __ENV.DGCM_TEST_TOKEN || '';
const WORKLOAD_ID = __ENV.DGCM_CHECKPOINT_TEST_WORKLOAD_ID || '';

export const options = {
  scenarios: {
    checkpoint_creation: {
      executor: 'constant-arrival-rate',
      rate: 2,
      timeUnit: '1s',
      duration: '2m',
      preAllocatedVUs: 5,
      maxVUs: 20,
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.05'],
    http_req_duration: ['p(95)<5000', 'p(99)<10000'],
  },
};

export default function () {
  if (!WORKLOAD_ID) {
    throw new Error(
      'Set DGCM_CHECKPOINT_TEST_WORKLOAD_ID to a valid, checkpointable test workload',
    );
  }

  const response = http.post(
    `${BASE_URL}/api/v1/workloads/${WORKLOAD_ID}/checkpoints`,
    JSON.stringify({ reason: 'k6-throughput-test' }),
    {
      headers: {
        'Content-Type': 'application/json',
        ...(TOKEN ? { Authorization: `Bearer ${TOKEN}` } : {}),
      },
      tags: { endpoint: 'checkpoint_creation' },
    },
  );

  check(response, {
    'checkpoint request accepted': (r) => [200, 201, 202].includes(r.status),
  });

  sleep(0.2);
}