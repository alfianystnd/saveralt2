const http = require('http');
const fs = require('fs');
const path = require('path');
const url = require('url');

const PORT = Number(process.env.PORT || 8088);
const ROOT_DIR = __dirname;
const METRICS_DIR = path.resolve(process.env.METRICS_DIR || path.join(ROOT_DIR, '..', 'mobile_metrics'));

function sendJson(res, code, data) {
  const body = JSON.stringify(data);
  res.writeHead(code, {
    'Content-Type': 'application/json; charset=utf-8',
    'Content-Length': Buffer.byteLength(body),
    'Cache-Control': 'no-store',
  });
  res.end(body);
}

function sendText(res, code, text, contentType = 'text/plain; charset=utf-8') {
  res.writeHead(code, {
    'Content-Type': contentType,
    'Content-Length': Buffer.byteLength(text),
    'Cache-Control': 'no-store',
  });
  res.end(text);
}

function readJsonSafe(filePath) {
  try {
    if (!fs.existsSync(filePath)) return [];
    const raw = fs.readFileSync(filePath, 'utf8').trim();
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function isJsonFile(fileName) {
  return fileName.toLowerCase().endsWith('.json');
}

function walkFiles(dir) {
  const out = [];
  if (!fs.existsSync(dir)) return out;
  const stack = [dir];
  while (stack.length) {
    const current = stack.pop();
    const entries = fs.readdirSync(current, { withFileTypes: true });
    for (const entry of entries) {
      const p = path.join(current, entry.name);
      if (entry.isDirectory()) stack.push(p);
      else if (entry.isFile()) out.push(p);
    }
  }
  return out;
}

function toSeconds(ts) {
  const n = Number(ts || 0);
  if (!Number.isFinite(n) || n <= 0) return 0;
  return n > 1000000000000 ? Math.floor(n / 1000) : Math.floor(n);
}

function normalizeSeries(rows, valueKeys) {
  const map = new Map();
  for (const row of rows || []) {
    const ts = toSeconds(row.timestamp);
    if (!ts) continue;
    let val = null;
    for (const key of valueKeys) {
      if (row[key] !== undefined && row[key] !== null) {
        val = Number(row[key]);
        if (Number.isFinite(val)) break;
      }
    }
    if (val === null || !Number.isFinite(val)) val = 0;
    map.set(ts, val);
  }
  return Array.from(map.entries())
    .sort((a, b) => a[0] - b[0])
    .map(([timestamp, value]) => ({ timestamp, value }));
}

function normalizeActivity(rows) {
  const map = new Map();
  for (const row of rows || []) {
    const ts = toSeconds(row.timestamp);
    if (!ts) continue;
    const heartRate = Number(row.heartRate ?? row.heart_rate ?? 0);
    const hrValid = Boolean(row.hr_valid);
    const rawKindCandidate = Number(row.rawKind ?? row.raw_kind);
    const kindCandidate = Number(row.kind);
    const kind = Number.isFinite(rawKindCandidate)
      ? rawKindCandidate
      : (Number.isFinite(kindCandidate) ? kindCandidate : 0);
    const stress = Number(row.stress ?? 0);
    const spo2 = Number(row.spo2 ?? 0);
    map.set(ts, {
      timestamp: ts,
      heartRate: Number.isFinite(heartRate) ? heartRate : 0,
      hrValid,
      kind: Number.isFinite(kind) ? kind : 0,
      stress: Number.isFinite(stress) ? stress : 0,
      spo2: Number.isFinite(spo2) ? spo2 : 0,
    });
  }
  return Array.from(map.values()).sort((a, b) => a.timestamp - b.timestamp);
}

function userFileName(userId) {
  const idNum = Number(userId || 0);
  if (!Number.isFinite(idNum) || idNum < 0) return '';
  return String(Math.floor(idNum)).padStart(20, '0') + '.json';
}

function datePath(date) {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(String(date || ''))) return null;
  const [y, m, d] = date.split('-');
  return path.join(y, m, d);
}

function metricFile(category, date, userId) {
  const dp = datePath(date);
  if (!dp) return null;
  const fn = userFileName(userId);
  if (!fn) return null;
  return path.join(METRICS_DIR, category, dp, fn);
}

function getLatestActivityUser() {
  const files = walkFiles(path.join(METRICS_DIR, 'data_activity')).filter((p) => isJsonFile(path.basename(p)));
  let latest = null;
  for (const f of files) {
    const base = path.basename(f, '.json');
    if (!/^\d+$/.test(base)) continue;
    let stat;
    try {
      stat = fs.statSync(f);
    } catch {
      continue;
    }
    if (!latest || stat.mtimeMs > latest.mtimeMs) {
      latest = { userId: String(Number(base)), mtimeMs: stat.mtimeMs };
    }
  }
  return latest ? latest.userId : null;
}

function listUsers(singleMode = false) {
  if (singleMode) {
    const latest = getLatestActivityUser();
    return latest ? [latest] : [];
  }

  const files = walkFiles(path.join(METRICS_DIR, 'data_activity')).filter((p) => isJsonFile(path.basename(p)));
  const set = new Set();
  for (const f of files) {
    const base = path.basename(f, '.json');
    if (/^\d+$/.test(base)) {
      set.add(String(Number(base)));
    }
  }
  return Array.from(set).sort((a, b) => Number(a) - Number(b));
}

function listDatesForUser(userId) {
  const fn = userFileName(userId);
  if (!fn) return [];
  const base = path.join(METRICS_DIR, 'data_activity');
  if (!fs.existsSync(base)) return [];
  const out = [];
  const years = fs.readdirSync(base, { withFileTypes: true }).filter((e) => e.isDirectory());
  for (const y of years) {
    const yPath = path.join(base, y.name);
    const months = fs.readdirSync(yPath, { withFileTypes: true }).filter((e) => e.isDirectory());
    for (const m of months) {
      const mPath = path.join(yPath, m.name);
      const days = fs.readdirSync(mPath, { withFileTypes: true }).filter((e) => e.isDirectory());
      for (const d of days) {
        const candidate = path.join(mPath, d.name, fn);
        if (fs.existsSync(candidate)) out.push(`${y.name}-${m.name}-${d.name}`);
      }
    }
  }
  return out.sort();
}

function buildSeries(userId, date) {
  const activity = normalizeActivity(readJsonSafe(metricFile('data_activity', date, userId) || ''));
  const sleep = readJsonSafe(metricFile('data_sleep', date, userId) || '');
  const spo2Raw = normalizeSeries(readJsonSafe(metricFile('data_spo2', date, userId) || ''), ['spo2', 'value']);
  const stressRaw = normalizeSeries(readJsonSafe(metricFile('data_stress', date, userId) || ''), ['stress', 'value']);

  const hr = activity.map((r) => ({ timestamp: r.timestamp, value: r.heartRate, hrValid: r.hrValid }));
  const sleepKind = activity.map((r) => ({ timestamp: r.timestamp, value: r.kind }));

  const activityTs = new Set(activity.map((r) => r.timestamp));
  const spo2Map = new Map(spo2Raw.map((r) => [r.timestamp, r.value]));
  const stressMap = new Map(stressRaw.map((r) => [r.timestamp, r.value]));

  const alignedSpo2 = activity.map((r) => ({ timestamp: r.timestamp, value: spo2Map.has(r.timestamp) ? spo2Map.get(r.timestamp) : r.spo2 || 0 }));
  const alignedStress = activity.map((r) => ({ timestamp: r.timestamp, value: stressMap.has(r.timestamp) ? stressMap.get(r.timestamp) : r.stress || 0 }));

  const spo2OffTimeline = spo2Raw.filter((r) => !activityTs.has(r.timestamp));
  const stressOffTimeline = stressRaw.filter((r) => !activityTs.has(r.timestamp));

  return {
    meta: {
      userId: String(userId),
      date,
      counts: {
        activity: activity.length,
        sleep: Array.isArray(sleep) ? sleep.length : 0,
        heartRate: hr.length,
        spo2Raw: spo2Raw.length,
        stressRaw: stressRaw.length,
        spo2Aligned: alignedSpo2.length,
        stressAligned: alignedStress.length,
        spo2OffTimeline: spo2OffTimeline.length,
        stressOffTimeline: stressOffTimeline.length,
      },
    },
    activity,
    sleep,
    hr,
    sleepKind,
    spo2Raw,
    stressRaw,
    spo2Aligned: alignedSpo2,
    stressAligned: alignedStress,
    spo2OffTimeline,
    stressOffTimeline,
  };
}

function serveStatic(reqPath, res) {
  const safe = reqPath === '/' ? '/index.html' : reqPath;
  const filePath = path.normalize(path.join(ROOT_DIR, safe));
  if (!filePath.startsWith(ROOT_DIR)) {
    sendText(res, 403, 'Forbidden');
    return;
  }
  if (!fs.existsSync(filePath) || !fs.statSync(filePath).isFile()) {
    sendText(res, 404, 'Not found');
    return;
  }
  const ext = path.extname(filePath).toLowerCase();
  const ct = {
    '.html': 'text/html; charset=utf-8',
    '.js': 'application/javascript; charset=utf-8',
    '.css': 'text/css; charset=utf-8',
    '.json': 'application/json; charset=utf-8',
  }[ext] || 'application/octet-stream';
  const data = fs.readFileSync(filePath);
  res.writeHead(200, { 'Content-Type': ct, 'Content-Length': data.length });
  res.end(data);
}

const server = http.createServer((req, res) => {
  try {
    const parsed = url.parse(req.url, true);
    const pathname = parsed.pathname || '/';

    if (pathname === '/api/health') {
      return sendJson(res, 200, {
        ok: true,
        metricsDir: METRICS_DIR,
        exists: fs.existsSync(METRICS_DIR),
      });
    }

    if (pathname === '/api/users') {
      const singleMode = String(parsed.query.single || '').trim() === '1';
      return sendJson(res, 200, { users: listUsers(singleMode), singleMode });
    }

    if (pathname === '/api/dates') {
      const user = String(parsed.query.user || '').trim();
      if (!user) return sendJson(res, 400, { message: 'user is required' });
      return sendJson(res, 200, { user, dates: listDatesForUser(user) });
    }

    if (pathname === '/api/series') {
      const user = String(parsed.query.user || '').trim();
      const date = String(parsed.query.date || '').trim();
      if (!user || !date) return sendJson(res, 400, { message: 'user and date are required' });
      return sendJson(res, 200, buildSeries(user, date));
    }

    return serveStatic(pathname, res);
  } catch (err) {
    return sendJson(res, 500, { message: 'Internal error', error: String(err && err.message || err) });
  }
});

server.listen(PORT, () => {
  console.log(`Local graph tester running on http://localhost:${PORT}`);
  console.log(`Reading metrics from: ${METRICS_DIR}`);
});
