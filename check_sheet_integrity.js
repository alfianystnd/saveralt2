const { google } = require('googleapis');
const fs = require('fs');
const path = require('path');

const SPREADSHEET_ID = '1n3n2CZggBOfwWDrxrvSXQLyqzVUBzFlQb9xd1-vWO_I';
const KEY_FILE = path.join(__dirname, 'clever-bit-431302-s8-69aefab5bc16.json');
const METRICS_DIR = path.join(__dirname, 'mobile_metrics');
const SCOPES = ['https://www.googleapis.com/auth/spreadsheets.readonly'];

const userId = process.argv[2] || '27';
const date = process.argv[3] || '2026-05-01';
const prefix = `user_${userId}_${date}`;

function pad(userId) {
  return String(Math.floor(Number(userId))).padStart(20, '0') + '.json';
}

function filePathFor(category) {
  const [y, m, d] = date.split('-');
  return path.join(METRICS_DIR, category, y, m, d, pad(userId));
}

function readJson(category) {
  const file = filePathFor(category);
  if (!fs.existsSync(file)) return [];
  const raw = fs.readFileSync(file, 'utf8').trim();
  if (!raw) return [];
  const parsed = JSON.parse(raw);
  return Array.isArray(parsed) ? parsed : [];
}

function toSeconds(ts) {
  const n = Number(ts || 0);
  if (!Number.isFinite(n) || n <= 0) return 0;
  return n > 1e12 ? Math.floor(n / 1000) : Math.floor(n);
}

function analyzeGaps(items, key, label) {
  const seq = items
    .map((r) => toSeconds(r[key]))
    .filter((x) => x > 0)
    .sort((a, b) => a - b);

  if (seq.length < 2) {
    return { label, points: seq.length, maxGapSec: 0, gapCountAbove5Min: 0 };
  }

  let maxGap = 0;
  let gap5m = 0;
  for (let i = 1; i < seq.length; i++) {
    const gap = seq[i] - seq[i - 1];
    if (gap > maxGap) maxGap = gap;
    if (gap > 300) gap5m++;
  }

  return {
    label,
    points: seq.length,
    firstTs: seq[0],
    lastTs: seq[seq.length - 1],
    maxGapSec: maxGap,
    gapCountAbove5Min: gap5m,
  };
}

async function getSheetRows(sheets, sheetName) {
  try {
    const res = await sheets.spreadsheets.values.get({
      spreadsheetId: SPREADSHEET_ID,
      range: `${sheetName}!A:Z`,
    });
    return res.data.values || [];
  } catch {
    return [];
  }
}

function parseRows(kind, rows) {
  if (!rows.length) return [];
  const header = rows[0];
  const idx = Object.fromEntries(header.map((h, i) => [h, i]));
  const body = rows.slice(1);

  if (kind === 'activity') {
    return body.map((r) => ({ timestamp: r[idx.timestamp] }));
  }
  if (kind === 'sleep') {
    return body.map((r) => ({ sleepStart: r[idx.sleepStart] }));
  }
  if (kind === 'spo2') {
    return body.map((r) => ({ timestamp: r[idx.timestamp] }));
  }
  return body.map((r) => ({ timestamp: r[idx.timestamp] }));
}

(async () => {
  const auth = new google.auth.GoogleAuth({ keyFile: KEY_FILE, scopes: SCOPES });
  const client = await auth.getClient();
  const sheets = google.sheets({ version: 'v4', auth: client });

  const source = {
    activity: readJson('data_activity'),
    sleep: readJson('data_sleep'),
    spo2: readJson('data_spo2'),
    stress: readJson('data_stress'),
  };

  const sheetNames = {
    activity: `${prefix}_activity`,
    sleep: `${prefix}_sleep`,
    spo2: `${prefix}_spo2`,
    stress: `${prefix}_stress`,
  };

  const sheetRows = {
    activity: await getSheetRows(sheets, sheetNames.activity),
    sleep: await getSheetRows(sheets, sheetNames.sleep),
    spo2: await getSheetRows(sheets, sheetNames.spo2),
    stress: await getSheetRows(sheets, sheetNames.stress),
  };

  const sheetParsed = {
    activity: parseRows('activity', sheetRows.activity),
    sleep: parseRows('sleep', sheetRows.sleep),
    spo2: parseRows('spo2', sheetRows.spo2),
    stress: parseRows('stress', sheetRows.stress),
  };

  console.log(`\nIntegrity check user=${userId} date=${date}\n`);

  const summary = [
    ['activity', source.activity.length, Math.max(0, sheetRows.activity.length - 1)],
    ['sleep', source.sleep.length, Math.max(0, sheetRows.sleep.length - 1)],
    ['spo2', source.spo2.length, Math.max(0, sheetRows.spo2.length - 1)],
    ['stress', source.stress.length, Math.max(0, sheetRows.stress.length - 1)],
  ];

  for (const [k, srcCount, shCount] of summary) {
    console.log(`${k.padEnd(8)} source=${String(srcCount).padEnd(5)} sheet=${shCount} ${srcCount === shCount ? 'OK' : 'MISMATCH'}`);
  }

  console.log('\nGap analysis (source):');
  console.log(analyzeGaps(source.activity, 'timestamp', 'activity'));
  console.log(analyzeGaps(source.sleep, 'sleepStart', 'sleep'));
  console.log(analyzeGaps(source.spo2, 'timestamp', 'spo2'));
  console.log(analyzeGaps(source.stress, 'timestamp', 'stress'));

  console.log('\nGap analysis (sheet):');
  console.log(analyzeGaps(sheetParsed.activity, 'timestamp', 'activity'));
  console.log(analyzeGaps(sheetParsed.sleep, 'sleepStart', 'sleep'));
  console.log(analyzeGaps(sheetParsed.spo2, 'timestamp', 'spo2'));
  console.log(analyzeGaps(sheetParsed.stress, 'timestamp', 'stress'));
})();
