/**
 * watch_and_push.js
 * Monitor mobile_metrics folder, auto-push ke Google Sheets saat ada upload baru
 * Usage: node watch_and_push.js [userId]
 * Contoh: node watch_and_push.js 27   (hanya ALFIAN)
 * Contoh: node watch_and_push.js      (semua user)
 */

const chokidar = require('chokidar');
const { google } = require('googleapis');
const fs = require('fs');
const path = require('path');

const SPREADSHEET_ID = '1n3n2CZggBOfwWDrxrvSXQLyqzVUBzFlQb9xd1-vWO_I';
const KEY_FILE       = path.join(__dirname, 'clever-bit-431302-s8-69aefab5bc16.json');
const METRICS_DIR    = path.join(__dirname, 'mobile_metrics');
const SCOPES         = ['https://www.googleapis.com/auth/spreadsheets'];
const UPLOAD_LOG_SHEET = 'upload_log';

// Filter user ID (opsional)
const FILTER_USER = process.argv[2] || null; // null = semua user

// Debounce: tunggu 5 detik setelah file terakhir berubah sebelum push
const DEBOUNCE_MS = 5000;
const pending = new Map(); // key: "userId|date", value: timeout

function pad(userId) {
  return String(Math.floor(Number(userId))).padStart(20, '0') + '.json';
}

function toDatetime(ts) {
  if (!ts) return '';
  const n = Number(ts);
  const sec = n > 1e12 ? Math.floor(n / 1000) : n;
  return new Date(sec * 1000).toISOString().replace('T', ' ').slice(0, 19);
}

function dayName(ts) {
  if (!ts) return '';
  const n = Number(ts);
  const sec = n > 1e12 ? Math.floor(n / 1000) : n;
  const d = new Date(sec * 1000);
  const days = ['Minggu', 'Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'];
  return days[d.getDay()] || '';
}

// Kind integer → human-readable label (matches app.js KIND constants)
function kindLabel(kind) {
  const k = Number(kind);
  if (k === 0x00000002) return 'Light Sleep';
  if (k === 0x00000004) return 'Deep Sleep';
  if (k === 0x01000000) return 'REM Sleep';
  if (k === 0x02000000) return 'Awake Sleep';
  if (k === 0x00000008) return 'Not Worn';
  if (k === 0) return 'Activity';
  return 'Activity';
}

function toSeconds(ts) {
  const n = Number(ts || 0);
  if (!Number.isFinite(n) || n <= 0) return 0;
  return n > 1e12 ? Math.floor(n / 1000) : Math.floor(n);
}

function buildChartRows(activity, spo2Data, stressData) {
  const spo2Map = new Map();
  for (const r of spo2Data) {
    const ts = toSeconds(r.timestamp);
    if (ts) spo2Map.set(ts, Number(r.spo2 ?? r.value ?? 0));
  }
  const stressMap = new Map();
  for (const r of stressData) {
    const ts = toSeconds(r.timestamp);
    if (ts) stressMap.set(ts, Number(r.stress ?? r.value ?? 0));
  }

  const rows = [['timestamp', 'datetime', 'day_name', 'kind', 'kind_label', 'heartRate', 'hr_valid', 'spo2', 'stress']];
  for (const r of activity) {
    const ts = toSeconds(r.timestamp);
    if (!ts) continue;
    const rawKind = Number(r.rawKind ?? r.kind ?? 0);
    const spo2Val = spo2Map.has(ts) ? spo2Map.get(ts) : Number(r.spo2 ?? 0);
    const stressVal = stressMap.has(ts) ? stressMap.get(ts) : Number(r.stress ?? 0);
    rows.push([
      ts,
      toDatetime(ts),
      dayName(ts),
      rawKind,
      kindLabel(rawKind),
      Number(r.heartRate ?? 0),
      r.hr_valid ? 'true' : 'false',
      spo2Val,
      stressVal,
    ]);
  }
  return rows;
}

function buildKeyFromRow(row, keyIndexes) {
  return keyIndexes.map((idx) => String(row[idx] ?? '')).join('|');
}

function readJson(category, date, userId) {
  const [y, m, d] = date.split('-');
  const file = path.join(METRICS_DIR, category, y, m, d, pad(userId));
  if (!fs.existsSync(file)) return [];
  try {
    const raw = fs.readFileSync(file, 'utf8').trim();
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch { return []; }
}

// Extract userId dan date dari path file
// Path format: mobile_metrics/data_activity/2026/05/01/00000000000000000027.json
function parseFilePath(filePath) {
  const rel = path.relative(METRICS_DIR, filePath);
  const parts = rel.split(path.sep);
  // parts: [category, year, month, day, filename]
  if (parts.length !== 5) return null;
  const [, year, month, day, filename] = parts;
  if (!/^\d{4}$/.test(year) || !/^\d{2}$/.test(month) || !/^\d{2}$/.test(day)) return null;
  const userId = path.basename(filename, '.json').replace(/^0+/, '') || '0';
  if (!/^\d+$/.test(userId)) return null;
  return { userId, date: `${year}-${month}-${day}` };
}

async function getSheets() {
  const auth = new google.auth.GoogleAuth({ keyFile: KEY_FILE, scopes: SCOPES });
  const client = await auth.getClient();
  return google.sheets({ version: 'v4', auth: client });
}

async function ensureSheet(sheets, spreadsheetId, sheetName) {
  const meta = await sheets.spreadsheets.get({ spreadsheetId });
  const exists = meta.data.sheets.some(s => s.properties.title === sheetName);
  if (!exists) {
    await sheets.spreadsheets.batchUpdate({
      spreadsheetId,
      requestBody: { requests: [{ addSheet: { properties: { title: sheetName } } }] }
    });
    console.log(`  + Sheet "${sheetName}" dibuat`);
  }
}

async function getExistingKeys(sheets, spreadsheetId, sheetName, keyColumns) {
  try {
    const res = await sheets.spreadsheets.values.get({
      spreadsheetId,
      range: `${sheetName}!A:Z`
    });
    const rows = res.data.values || [];
    if (rows.length <= 1) return new Set();

    const header = rows[0];
    const keyIndexes = keyColumns.map((col) => header.indexOf(col));
    if (keyIndexes.some((idx) => idx < 0)) return new Set();

    const keys = new Set();
    for (const row of rows.slice(1)) {
      keys.add(buildKeyFromRow(row, keyIndexes));
    }
    return keys;
  } catch {
    return new Set();
  }
}

function addUploadMarkers(rows, keyColumns, existingKeys, uploadedAt, uploadBatch) {
  if (rows.length === 0) return { rows, newCount: 0 };

  const header = rows[0];
  const keyIndexes = keyColumns.map((col) => header.indexOf(col));
  const out = [[...header, 'upload_marker', 'uploaded_at', 'upload_batch']];
  let newCount = 0;

  for (const row of rows.slice(1)) {
    const isNew = keyIndexes.every((idx) => idx >= 0)
      ? !existingKeys.has(buildKeyFromRow(row, keyIndexes))
      : true;
    if (isNew) newCount += 1;
    out.push([
      ...row,
      isNew ? 'NEW_UPLOAD' : '',
      uploadedAt,
      uploadBatch,
    ]);
  }

  return { rows: out, newCount };
}

async function writeSheet(sheets, spreadsheetId, sheetName, rows) {
  await sheets.spreadsheets.values.clear({ spreadsheetId, range: `${sheetName}!A:Z` });
  if (rows.length <= 1) return;
  await sheets.spreadsheets.values.update({
    spreadsheetId,
    range: `${sheetName}!A1`,
    valueInputOption: 'RAW',
    requestBody: { values: rows }
  });
  console.log(`  ✓ ${sheetName}: ${rows.length - 1} baris`);
}

async function appendUploadLog(sheets, spreadsheetId, logRow) {
  await ensureSheet(sheets, spreadsheetId, UPLOAD_LOG_SHEET);
  const res = await sheets.spreadsheets.values.get({
    spreadsheetId,
    range: `${UPLOAD_LOG_SHEET}!A1:M1`
  });
  const currentHeader = (res.data.values || [])[0] || [];
  const expectedHeader = [
    'logged_at', 'logged_day', 'upload_batch', 'user_id', 'date',
    'activity_total', 'activity_new',
    'sleep_total', 'sleep_new',
    'spo2_total', 'spo2_new',
    'stress_total', 'stress_new'
  ];
  const needsHeader =
    currentHeader.length !== expectedHeader.length ||
    expectedHeader.some((h, i) => currentHeader[i] !== h);

  if (needsHeader) {
    await sheets.spreadsheets.values.update({
      spreadsheetId,
      range: `${UPLOAD_LOG_SHEET}!A1`,
      valueInputOption: 'RAW',
      requestBody: { values: [expectedHeader] }
    });
  }

  await sheets.spreadsheets.values.append({
    spreadsheetId,
    range: `${UPLOAD_LOG_SHEET}!A:Z`,
    valueInputOption: 'RAW',
    insertDataOption: 'INSERT_ROWS',
    requestBody: { values: [logRow] }
  });
}

async function pushUserDate(userId, date) {
  console.log(`\n[${new Date().toLocaleTimeString()}] Push user=${userId} date=${date}...`);

  try {
    const sheets = await getSheets();
    const prefix = `user_${userId}_${date}`;
    const uploadedAt = new Date().toISOString();
    const uploadBatch = `${userId}_${date}_${Date.now()}`;

    // Activity
    const activity = readJson('data_activity', date, userId);
    const actRows = [['timestamp','datetime','day_name','kind','rawKind','heartRate','hr_valid','stress','spo2','steps','intensity']];
    for (const r of activity) {
      actRows.push([r.timestamp,toDatetime(r.timestamp),dayName(r.timestamp),r.kind??'',r.rawKind??'',r.heartRate??0,r.hr_valid?'true':'false',r.stress??0,r.spo2??0,r.steps??0,r.intensity??0]);
    }

    // Sleep
    const sleep = readJson('data_sleep', date, userId);
    const sleepRows = [['sleepStart','sleepEnd','startDatetime','startDayName','endDatetime','endDayName','lightSleepDuration','deepSleepDuration','remSleepDuration','totalSleepDuration','awakeSleepDuration']];
    for (const r of sleep) {
      sleepRows.push([r.sleepStart??'',r.sleepEnd??'',toDatetime(r.sleepStart),dayName(r.sleepStart),toDatetime(r.sleepEnd),dayName(r.sleepEnd),r.lightSleepDuration??0,r.deepSleepDuration??0,r.remSleepDuration??0,r.totalSleepDuration??0,r.awakeSleepDuration??0]);
    }

    // SpO2
    const spo2 = readJson('data_spo2', date, userId);
    const spo2Rows = [['timestamp','datetime','day_name','spo2']];
    for (const r of spo2) spo2Rows.push([r.timestamp??'',toDatetime(r.timestamp),dayName(r.timestamp),r.spo2??0]);

    // Stress
    const stress = readJson('data_stress', date, userId);
    const stressRows = [['timestamp','datetime','day_name','stress']];
    for (const r of stress) stressRows.push([r.timestamp??'',toDatetime(r.timestamp),dayName(r.timestamp),r.stress??0]);

    // Chart (merged timeline)
    const chartRows = buildChartRows(activity, spo2, stress);

    const sheetMap = {
      [`${prefix}_activity`]: { rows: actRows, keyColumns: ['timestamp'] },
      [`${prefix}_sleep`]:    { rows: sleepRows, keyColumns: ['sleepStart', 'sleepEnd'] },
      [`${prefix}_spo2`]:     { rows: spo2Rows, keyColumns: ['timestamp'] },
      [`${prefix}_stress`]:   { rows: stressRows, keyColumns: ['timestamp'] },
      [`${prefix}_chart`]:    { rows: chartRows, keyColumns: ['timestamp'] },
    };

    const stat = {
      activity: { total: activity.length, fresh: 0 },
      sleep: { total: sleep.length, fresh: 0 },
      spo2: { total: spo2.length, fresh: 0 },
      stress: { total: stress.length, fresh: 0 },
    };

    for (const [sheetName, config] of Object.entries(sheetMap)) {
      await ensureSheet(sheets, SPREADSHEET_ID, sheetName);
      const existingKeys = await getExistingKeys(sheets, SPREADSHEET_ID, sheetName, config.keyColumns);
      const marked = addUploadMarkers(config.rows, config.keyColumns, existingKeys, uploadedAt, uploadBatch);
      await writeSheet(sheets, SPREADSHEET_ID, sheetName, marked.rows);

      if (sheetName.endsWith('_activity')) stat.activity.fresh = marked.newCount;
      if (sheetName.endsWith('_sleep')) stat.sleep.fresh = marked.newCount;
      if (sheetName.endsWith('_spo2')) stat.spo2.fresh = marked.newCount;
      if (sheetName.endsWith('_stress')) stat.stress.fresh = marked.newCount;
    }

    await appendUploadLog(sheets, SPREADSHEET_ID, [
      uploadedAt,
      dayName(Date.now()),
      uploadBatch,
      userId,
      date,
      stat.activity.total,
      stat.activity.fresh,
      stat.sleep.total,
      stat.sleep.fresh,
      stat.spo2.total,
      stat.spo2.fresh,
      stat.stress.total,
      stat.stress.fresh,
    ]);

    console.log(`  Selesai! activity=${activity.length} sleep=${sleep.length} spo2=${spo2.length} stress=${stress.length}`);
  } catch (err) {
    console.error(`  ERROR: ${err.message}`);
  }
}

function schedule(userId, date) {
  const key = `${userId}|${date}`;
  if (pending.has(key)) clearTimeout(pending.get(key));
  pending.set(key, setTimeout(async () => {
    pending.delete(key);
    await pushUserDate(userId, date);
  }, DEBOUNCE_MS));
  console.log(`  [queued] user=${userId} date=${date} (push dalam ${DEBOUNCE_MS/1000}s...)`);
}

// Start watcher
const watchPath = METRICS_DIR;
console.log(`Watching: ${watchPath}`);
if (FILTER_USER) console.log(`Filter: hanya user ${FILTER_USER}`);
console.log('Menunggu upload dari HP...\n');

const watcher = chokidar.watch(watchPath, {
  persistent: true,
  ignoreInitial: true,
  awaitWriteFinish: { stabilityThreshold: 2000, pollInterval: 200 }
});

watcher.on('add', filePath => {
  const info = parseFilePath(filePath);
  if (!info) return;
  if (FILTER_USER && info.userId !== FILTER_USER) return;
  console.log(`[NEW] ${path.relative(METRICS_DIR, filePath)}`);
  schedule(info.userId, info.date);
});

watcher.on('change', filePath => {
  const info = parseFilePath(filePath);
  if (!info) return;
  if (FILTER_USER && info.userId !== FILTER_USER) return;
  console.log(`[UPD] ${path.relative(METRICS_DIR, filePath)}`);
  schedule(info.userId, info.date);
});

watcher.on('error', err => console.error('Watcher error:', err));
