import http from 'k6/http';
import { check, sleep } from 'k6';

const WEB_URL = __ENV.SAFECAR_WEB_URL || 'http://127.0.0.1:4173';
const API_URL = __ENV.SAFECAR_API_URL || 'http://localhost/SafeCar';

export const options = {
  stages: [
    { duration: '10s', target: Number(__ENV.K6_VUS || 5) },
    { duration: '20s', target: Number(__ENV.K6_VUS || 10) },
    { duration: '10s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.02'],
    http_req_duration: ['p(95)<1000'],
  },
};

export default function () {
  const webRes = http.get(WEB_URL);
  check(webRes, {
    'web status is 200': (r) => r.status === 200,
  });

  if (__ENV.INCLUDE_PHP_API === 'true') {
    const histRes = http.get(`${API_URL}/get_history.php?email=user@safecar.ai`);
    check(histRes, {
      'get_history status is 200': (r) => r.status === 200,
    });
  }

  sleep(1);
}
