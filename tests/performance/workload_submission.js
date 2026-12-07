import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.DGCM_GATEWAY_URL || 'http://localhost:8080';
const TOKEN = __ENV.DGCM_TEST_TOKEN || '';

export const options = {
  scenarios: {
    workload_submission: {
      executor: 'ramping-arrival-rate',
      startRate: 2,
      timeUnit: '1s',
      preAllocatedVUs: 10,
      maxVUs: 50,
      stages: [
        { target: 5, duration: '1m' },
        { target: 10, duration: '2m' },
        { target: 2, duration: '1m' },
      ],
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.02'],
    http_req_duration: ['p(95)<1000', 'p(99)<2000'],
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
    tags: { endpoint: 'workload_submission' },
  });

  check(response, {
    'submission accepted': (r) => [200, 201, 202].includes(r.status),
    'response has a body': (r) => r.body !== null && r.body.length > 0,
  });

  sleep(0.2);
}