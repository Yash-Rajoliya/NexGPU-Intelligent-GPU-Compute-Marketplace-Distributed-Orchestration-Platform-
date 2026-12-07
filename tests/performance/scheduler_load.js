import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.DGCM_GATEWAY_URL || 'http://localhost:8080';
const TOKEN = __ENV.DGCM_TEST_TOKEN || '';

export const options = {
  scenarios: {
    scheduler_requests: {
      executor: 'ramping-arrival-rate',
      startRate: 2,
      timeUnit: '1s',
      preAllocatedVUs: 10,
      maxVUs: 50,
      stages: [
        { target: 5, duration: '1m' },
        { target: 15, duration: '2m' },
        { target: 3, duration: '1m' },
      ],
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.02'],
    http_req_duration: ['p(95)<1500', 'p(99)<3000'],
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
    tags: { endpoint: 'scheduler_submission' },
  });

  check(response, {
    'scheduler request accepted': (r) => [200, 201, 202].includes(r.status),
  });

  sleep(0.1);
}