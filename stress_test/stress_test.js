/**
 * Savera Backend Stress Test — UGAL-UGALAN MODE
 * Direct ke Laravel port 2026 (bypass Nginx rate limit)
 * 6 akun real, masing-masing punya token + employee_id + MAC sendiri
 *
 * Usage:
 *   k6 run stress_test.js
 *   k6 run --vus 500 --duration 60s stress_test.js   (custom VU/durasi)
 */

import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend, Counter } from 'k6/metrics';

// ─── Konfigurasi ──────────────────────────────────────────────────────────────
// Langsung ke Laravel port 2026 — BYPASS Nginx rate limit
const BASE_URL = __ENV.BASE_URL || 'http://192.168.151.20:2026/api';

// ─── Custom Metrics ───────────────────────────────────────────────────────────
const summaryFailRate = new Rate('summary_fail_rate');
const detailFailRate  = new Rate('detail_fail_rate');
const summaryDuration = new Trend('summary_duration_ms');
const detailDuration  = new Trend('detail_duration_ms');
const totalRequests   = new Counter('total_requests');

// ─── Skenario Load Test ───────────────────────────────────────────────────────
export const options = {
  stages: [
    { duration: '10s', target: 500  },
    { duration: '20s', target: 2000 },
    { duration: '90s', target: 2000 },
    { duration: '10s', target: 0    },
  ],
  thresholds: {},  // NO thresholds — ugal-ugalan total
  noConnectionReuse: false,
  insecureSkipTLSVerify: true,
};

// ─── Setup: Login sekali, distribusi token ke semua VU ───────────────────────
export function setup() {
  const users = [
    { nik: '503242041',  password: '123456' },
    { nik: '507231099',  password: '123456' },
    { nik: '50123592',   password: '123456' },
    { nik: '504253183',  password: '123456' },
    { nik: '50223663',   password: '123456' },
    { nik: '24011950928',password: '123456' },
  ];

  const sessions = [];
  for (const u of users) {
    let loginRes = null;
    // retry login sampai 3x
    for (let attempt = 0; attempt < 3; attempt++) {
      try {
        loginRes = http.post(
          `${BASE_URL}/login`,
          JSON.stringify({ username: u.nik, email: u.nik, password: u.password }),
          { headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' }, timeout: '15s' }
        );
        if (loginRes && loginRes.status === 200) break;
      } catch (e) {
        console.warn(`Login attempt ${attempt+1} failed for ${u.nik}: ${e}`);
      }
      sleep(2);
    }

    if (!loginRes || loginRes.status !== 200) {
      console.error(`Login GAGAL ${u.nik}: HTTP ${loginRes ? loginRes.status : 'no response'}`);
      continue;
    }

    let body;
    try { body = JSON.parse(loginRes.body); } catch(e) {
      console.error(`Parse login response gagal ${u.nik}: ${e}`);
      continue;
    }

    const profRes = http.get(`${BASE_URL}/profile`, {
      headers: {
        'Accept': 'application/json',
        'Authorization': `Bearer ${body.token}`,
        'company': body.company?.code || 'UDU',
      },
      timeout: '10s',
    });

    let prof;
    try { prof = JSON.parse(profRes.body); } catch(e) {
      console.error(`Parse profile gagal ${u.nik}`);
      continue;
    }

    sessions.push({
      token:       body.token,
      company:     body.company?.code || 'UDU',
      employee_id: prof.employee?.id,
      mac:         prof.device?.mac_address,
      nik:         u.nik,
    });
    console.log(`Setup OK: ${u.nik} emp=${prof.employee?.id} mac=${prof.device?.mac_address}`);
    sleep(0.5);
  }

  console.log(`Setup selesai: ${sessions.length} sesi aktif`);
  return { sessions };
}

// ─── Helper ───────────────────────────────────────────────────────────────────
function randomItem(arr) {
  return arr[Math.floor(Math.random() * arr.length)];
}

// Timestamp acak dalam 30 hari terakhir — bypass queue lock per-employee per-date
function randomPastTimestamp() {
  const now = Date.now();
  const daysAgo = Math.floor(Math.random() * 30);        // 0–30 hari lalu
  const hoursAgo = Math.floor(Math.random() * 24);       // jam acak
  const minsAgo = Math.floor(Math.random() * 60);        // menit acak
  const t = new Date(now - daysAgo * 86400000 - hoursAgo * 3600000 - minsAgo * 60000);
  return t.toISOString().replace('T', ' ').substring(0, 19);
}

// ─── Main VU function ─────────────────────────────────────────────────────────
export default function (data) {
  if (!data || !data.sessions || data.sessions.length === 0) {
    sleep(1);
    return;
  }

  // Setiap VU pakai salah satu sesi secara acak
  const sess = randomItem(data.sessions);

  const headers = {
    'Content-Type':  'application/json',
    'Accept':        'application/json',
    'Authorization': `Bearer ${sess.token}`,
    'company':       sess.company,
  };

  const now = randomPastTimestamp();  // timestamp acak — bypass queue lock

  // ── UPLOAD SUMMARY ──────────────────────────────────────────────────────────
  const sStart = Date.now();
  const sRes = http.post(`${BASE_URL}/summary`, JSON.stringify({
    active:      Math.floor(Math.random() * 120),
    steps:       Math.floor(Math.random() * 12000) + 500,
    heart_rate:  Math.floor(Math.random() * 40) + 60,
    distance:    +(Math.random() * 10 + 0.5).toFixed(2),
    calories:    Math.floor(Math.random() * 600) + 100,
    spo2:        Math.floor(Math.random() * 5) + 95,
    stress:      Math.floor(Math.random() * 100),
    sleep:       Math.floor(Math.random() * 480) + 120,
    device_time: now,
    mac_address: sess.mac,
    employee_id: sess.employee_id,
  }), { headers, tags: { name: 'summary' } });
  summaryDuration.add(Date.now() - sStart);
  totalRequests.add(1);
  summaryFailRate.add(!check(sRes, { 'summary 2xx': r => r.status >= 200 && r.status < 300 }));

  sleep(Math.random() * 0.3 + 0.1);

  // ── UPLOAD DETAIL ───────────────────────────────────────────────────────────
  const dStart = Date.now();
  const dRes = http.post(`${BASE_URL}/detail`, JSON.stringify({
    device_time:  now,
    mac_address:  sess.mac,
    employee_id:  sess.employee_id,
  }), { headers, tags: { name: 'detail' } });
  detailDuration.add(Date.now() - dStart);
  totalRequests.add(1);
  detailFailRate.add(!check(dRes, { 'detail 2xx': r => r.status >= 200 && r.status < 300 }));

  sleep(Math.random() * 0.5 + 0.1);
}
