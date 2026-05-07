const { spawn } = require('child_process');
const { google } = require('googleapis');
const path = require('path');

const ADB = 'C:/Users/alfian.yustianda/AppData/Local/Android/Sdk/platform-tools/adb.exe';
const DEVICE_ID = process.env.DEVICE_ID || '143352554A105212';
const SPREADSHEET_ID = '1n3n2CZggBOfwWDrxrvSXQLyqzVUBzFlQb9xd1-vWO_I';
const KEY_FILE = path.join(__dirname, 'clever-bit-431302-s8-69aefab5bc16.json');
const SCOPES = ['https://www.googleapis.com/auth/spreadsheets'];
const SHEET_NAME = 'realtime_upload_events';
const USER_ID = process.env.USER_ID || '27';
const RESTART_DELAY_MS = Number(process.env.RESTART_DELAY_MS || 5000);

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function dayName(tsMs) {
  const d = new Date(tsMs);
  const days = ['Minggu', 'Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'];
  return days[d.getDay()] || '';
}

async function getSheets() {
  const auth = new google.auth.GoogleAuth({ keyFile: KEY_FILE, scopes: SCOPES });
  const client = await auth.getClient();
  return google.sheets({ version: 'v4', auth: client });
}

async function ensureSheet(sheets) {
  const meta = await sheets.spreadsheets.get({ spreadsheetId: SPREADSHEET_ID });
  const exists = (meta.data.sheets || []).some((s) => s.properties.title === SHEET_NAME);
  if (!exists) {
    await sheets.spreadsheets.batchUpdate({
      spreadsheetId: SPREADSHEET_ID,
      requestBody: { requests: [{ addSheet: { properties: { title: SHEET_NAME } } }] }
    });
  }

  const head = await sheets.spreadsheets.values.get({
    spreadsheetId: SPREADSHEET_ID,
    range: `${SHEET_NAME}!A1:H1`
  });
  if (!(head.data.values || []).length) {
    await sheets.spreadsheets.values.update({
      spreadsheetId: SPREADSHEET_ID,
      range: `${SHEET_NAME}!A1`,
      valueInputOption: 'RAW',
      requestBody: {
        values: [[
          'logged_at', 'logged_day', 'user_id', 'event',
          'source', 'device_id', 'raw_log', 'event_key'
        ]]
      }
    });
  }
}

async function appendEvent(sheets, event, rawLog, eventKey) {
  const now = Date.now();
  const loggedAt = new Date(now).toISOString();
  await sheets.spreadsheets.values.append({
    spreadsheetId: SPREADSHEET_ID,
    range: `${SHEET_NAME}!A:H`,
    valueInputOption: 'RAW',
    insertDataOption: 'INSERT_ROWS',
    requestBody: {
      values: [[
        loggedAt,
        dayName(now),
        USER_ID,
        event,
        'logcat_bridge',
        DEVICE_ID,
        rawLog,
        eventKey,
      ]]
    }
  });
  console.log(`[SHEET] ${event} -> ${loggedAt}`);
}

function makeEventKey(logLine) {
  const timePart = logLine.slice(0, 18).replace(/\s+/g, '_');
  return `${timePart}_${USER_ID}`;
}

async function runLogcatSession(sheets, recentKeys) {
  // Clear logcat once before each session so old events are not replayed.
  const clearProc = spawn(ADB, ['-s', DEVICE_ID, 'logcat', '-c'], { stdio: 'ignore' });
  await new Promise((resolve) => clearProc.on('close', resolve));

  console.log(`Listening logcat on device ${DEVICE_ID}...`);
  const p = spawn(ADB, ['-s', DEVICE_ID, 'logcat', '-v', 'time']);

  let buffer = '';

  p.stdout.on('data', async (chunk) => {
    buffer += chunk.toString('utf8');
    const lines = buffer.split(/\r?\n/);
    buffer = lines.pop() || '';

    for (const line of lines) {
      const lower = line.toLowerCase();
      const isSummary = lower.includes('success send activity summary');
      const isDetail = lower.includes('success send activity details');
      if (!isSummary && !isDetail) continue;

      const event = isDetail ? 'UPLOAD_DETAIL_SUCCESS' : 'UPLOAD_SUMMARY_SUCCESS';
      const key = makeEventKey(line + '_' + event);
      if (recentKeys.has(key)) continue;
      recentKeys.add(key);
      if (recentKeys.size > 200) {
        const first = recentKeys.values().next().value;
        recentKeys.delete(first);
      }

      try {
        await appendEvent(sheets, event, line, key);
      } catch (e) {
        console.error('[SHEET ERROR]', e.message);
      }
    }
  });

  p.stderr.on('data', (d) => {
    const msg = d.toString('utf8').trim();
    if (msg) console.error('[ADB]', msg);
  });

  return new Promise((resolve) => {
    p.on('error', (err) => {
      console.error('[ADB SPAWN ERROR]', err.message);
      resolve(1);
    });

    p.on('close', (code) => {
      console.log(`Logcat process exited with code ${code}`);
      resolve(typeof code === 'number' ? code : 1);
    });
  });
}

async function main() {
  const sheets = await getSheets();
  await ensureSheet(sheets);

  const recentKeys = new Set();
  while (true) {
    const exitCode = await runLogcatSession(sheets, recentKeys);
    console.log(`Restarting logcat in ${RESTART_DELAY_MS}ms...`);
    await sleep(RESTART_DELAY_MS);
    if (exitCode === 0) {
      // Normal close should still continue so listener keeps running long-term.
      continue;
    }
  }
}

main().catch((e) => {
  console.error(e);
  process.exit(1);
});
