/**
 * Savera Payload Viewer — Local server
 * Reads http_payload_*.json files and serves visualization UI.
 * Also listens on POST /capture to save a new payload (for future intercept use).
 */
const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = 7788;
const ROOT = __dirname;
const PAYLOAD_DIR = path.resolve(ROOT, '..');

// ── helpers ────────────────────────────────────────────────────────────────────
function sendJson(res, code, data) {
  const body = JSON.stringify(data);
  res.writeHead(code, {
    'Content-Type': 'application/json; charset=utf-8',
    'Access-Control-Allow-Origin': '*',
    'Content-Length': Buffer.byteLength(body),
    'Cache-Control': 'no-store',
  });
  res.end(body);
}

function sendFile(res, filePath) {
  const ext = path.extname(filePath).toLowerCase();
  const mimeMap = { '.html': 'text/html', '.js': 'application/javascript', '.css': 'text/css', '.json': 'application/json' };
  const mime = mimeMap[ext] || 'text/plain';
  try {
    const data = fs.readFileSync(filePath);
    res.writeHead(200, { 'Content-Type': mime + '; charset=utf-8', 'Cache-Control': 'no-store' });
    res.end(data);
  } catch {
    res.writeHead(404); res.end('Not found');
  }
}

function safeParseJsonField(raw, fieldName) {
  if (!raw) return [];
  // field might be a JSON string (double-encoded) or already an array/object
  if (typeof raw === 'object') return Array.isArray(raw) ? raw : [raw];
  try { const p = JSON.parse(raw); return Array.isArray(p) ? p : (p ? [p] : []); } catch { return []; }
}

function readPayloadFile(fileName) {
  const filePath = path.join(PAYLOAD_DIR, fileName);
  if (!fs.existsSync(filePath)) return null;
  try {
    let raw = fs.readFileSync(filePath, 'utf8').trim();
    // Try parse as-is
    let parsed = null;
    try { parsed = JSON.parse(raw); return parsed; } catch { /* truncated */ }

    // File is truncated. Extract what we can field by field.
    const result = {};

    // Extract simple scalar fields using regex
    const scalarRe = /"([\w_]+)"\s*:\s*("([^"\\]*(\\.[^"\\]*)*)"|(-?\d+(?:\.\d+)?(?:[eE][+-]?\d+)?)|true|false|null)/g;
    let m;
    while ((m = scalarRe.exec(raw)) !== null) {
      const key = m[1];
      const val = m[2];
      if (val === 'true') result[key] = true;
      else if (val === 'false') result[key] = false;
      else if (val === 'null') result[key] = null;
      else if (val.startsWith('"')) {
        // string value — skip if it's a long JSON-encoded field (starts with "[{)
        const inner = val.slice(1, -1);
        if (!inner.startsWith('[{') && !inner.startsWith('{')) {
          result[key] = inner.replace(/\\"/g, '"').replace(/\\\\/g, '\\');
        }
      } else {
        result[key] = Number(val);
      }
    }

    // Extract user_activity array — it's a JSON string: "user_activity":"[{...}]"
    // or a direct array: "user_activity":[{...}]
    const extractArray = (key) => {
      // Try as direct array first
      const directRe = new RegExp(`"${key}"\\s*:\\s*(\\[)`);
      const dm = directRe.exec(raw);
      if (dm) {
        const start = dm.index + dm[0].length - 1;
        // Find the end of the array by bracket counting
        let depth = 0; let i = start;
        for (; i < raw.length; i++) {
          if (raw[i] === '[') depth++;
          else if (raw[i] === ']') { depth--; if (depth === 0) { i++; break; } }
        }
        const arrStr = depth === 0 ? raw.slice(start, i) : raw.slice(start); // might be truncated
        try { return JSON.parse(arrStr); } catch {
          // Try to fix by finding last }, and closing
          const lb = arrStr.lastIndexOf('}');
          if (lb > 0) {
            try { return JSON.parse(arrStr.slice(0, lb + 1) + ']'); } catch { /* ignore */ }
          }
          return [];
        }
      }
      // Try as JSON-encoded string
      const strRe = new RegExp(`"${key}"\\s*:\\s*"(\\[)`);
      const sm = strRe.exec(raw);
      if (sm) {
        // Get the encoded string content
        const start = sm.index + sm[0].length - 1;
        // Unescape and find end
        let i = start; let result2 = '';
        while (i < raw.length && raw[i] !== '"') {
          if (raw[i] === '\\' && i + 1 < raw.length) { result2 += raw[i + 1]; i += 2; }
          else { result2 += raw[i]; i++; }
        }
        // result2 might be truncated
        try { return JSON.parse(result2); } catch {
          const lb = result2.lastIndexOf('}');
          if (lb > 0) {
            try { return JSON.parse(result2.slice(0, lb + 1) + ']'); } catch { /* ignore */ }
          }
          return [];
        }
      }
      return null;
    };

    for (const key of ['user_activity', 'user_sleep', 'user_stress', 'user_spo2', 'user_heart_rate_max', 'user_heart_rate_resting', 'user_heart_rate_manual', 'sleep_sessions', 'heart_rate_max', 'heart_rate_resting', 'heart_rate_manual', 'stress_series', 'spo2_series', 'stress', 'spo2_data']) {
      const arr = extractArray(key);
      if (arr !== null) result[key] = arr;
    }

    return Object.keys(result).length > 0 ? result : null;
  } catch { return null; }
}

function normalizePayload(p) {
  if (!p) return null;
  return {
    device_time: p.device_time || '',
    mac_address: p.mac_address || '',
    app_version: p.app_version || '',
    user_id: p.user_id || p.userId || null,
    // summary fields
    steps: Number(p.steps || 0),
    heart_rate: Number(p.heart_rate || p.heartRate || 0),
    spo2: Number(p.spo2 || 0),
    stress: Number(p.stress || 0),
    sleep: Number(p.sleep || 0),
    sleep_start: Number(p.sleep_start || 0),
    sleep_end: Number(p.sleep_end || 0),
    light_sleep: Number(p.light_sleep || 0),
    deep_sleep: Number(p.deep_sleep || 0),
    rem_sleep: Number(p.rem_sleep || 0),
    awake: Number(p.awake || 0),
    // arrays — detail payload uses "user_*" prefix; summary uses plain names
    user_activity: safeParseJsonField(p.user_activity || p.activity, 'user_activity'),
    sleep_sessions: safeParseJsonField(p.user_sleep || p.sleep_sessions || p.sleepSessions, 'sleep_sessions'),
    heart_rate_max: safeParseJsonField(p.user_heart_rate_max || p.heart_rate_max || p.heartRateMax, 'heart_rate_max'),
    heart_rate_resting: safeParseJsonField(p.user_heart_rate_resting || p.heart_rate_resting || p.heartRateResting, 'heart_rate_resting'),
    heart_rate_manual: safeParseJsonField(p.user_heart_rate_manual || p.heart_rate_manual || p.heartRateManual, 'heart_rate_manual'),
    stress_series: safeParseJsonField(p.user_stress || p.stress_series || p.stressSeries || p.stress_data, 'stress_series'),
    spo2_series: safeParseJsonField(p.user_spo2 || p.spo2_series || p.spo2Data || p.spo2_data, 'spo2_series'),
  };
}

function listCapturedPayloads() {
  return fs.readdirSync(PAYLOAD_DIR)
    .filter(f => f.endsWith('.json') && (f.startsWith('http_payload') || f.startsWith('captured_payload') || f.startsWith('savera_')))
    .map(f => {
      const stat = fs.statSync(path.join(PAYLOAD_DIR, f));
      return { name: f, mtime: stat.mtimeMs, size: stat.size };
    })
    .sort((a, b) => b.mtime - a.mtime);
}

// ── server ─────────────────────────────────────────────────────────────────────
const server = http.createServer((req, res) => {
  const u = new URL(req.url, `http://localhost:${PORT}`);

  // CORS preflight
  if (req.method === 'OPTIONS') {
    res.writeHead(204, { 'Access-Control-Allow-Origin': '*', 'Access-Control-Allow-Methods': 'GET,POST', 'Access-Control-Allow-Headers': 'Content-Type' });
    res.end(); return;
  }

  // GET /api/payloads — list available JSON files
  if (req.method === 'GET' && u.pathname === '/api/payloads') {
    return sendJson(res, 200, listCapturedPayloads());
  }

  // GET /api/payload?file=xxx — read and parse a payload file
  if (req.method === 'GET' && u.pathname === '/api/payload') {
    const fileName = u.searchParams.get('file');
    if (!fileName || fileName.includes('/') || fileName.includes('\\') || !fileName.endsWith('.json')) {
      return sendJson(res, 400, { error: 'Invalid file name' });
    }
    const p = readPayloadFile(fileName);
    if (!p) return sendJson(res, 404, { error: 'File not found or parse failed' });
    return sendJson(res, 200, normalizePayload(p));
  }

  // POST /capture — save a new payload (for future use: app or proxy posts here)
  if (req.method === 'POST' && u.pathname === '/capture') {
    let body = '';
    req.on('data', c => body += c);
    req.on('end', () => {
      const ts = new Date().toISOString().replace(/[:.]/g, '-').slice(0, 19);
      const outFile = path.join(PAYLOAD_DIR, `captured_payload_${ts}.json`);
      try {
        fs.writeFileSync(outFile, body, 'utf8');
        console.log('[capture] Saved:', outFile);
        return sendJson(res, 200, { ok: true, file: path.basename(outFile) });
      } catch (e) {
        return sendJson(res, 500, { error: e.message });
      }
    });
    return;
  }

  // Static files
  const safePath = u.pathname === '/' ? '/index.html' : u.pathname;
  const filePath = path.normalize(path.join(ROOT, safePath));
  if (!filePath.startsWith(ROOT)) { res.writeHead(403); res.end(); return; }
  sendFile(res, filePath);
});

server.listen(PORT, '127.0.0.1', () => {
  console.log(`\n  Savera Payload Viewer`);
  console.log(`  http://localhost:${PORT}\n`);
});
