const Database = require('better-sqlite3');
const db = new Database('Saverawatch.db', { readonly: true });

const prevStart = Math.floor(new Date('2026-04-30T00:00:00+08:00').getTime() / 1000);

function toWIB(ts) {
    if (!ts) return null;
    return new Date(ts * 1000 + 8 * 3600 * 1000).toISOString().replace('T', ' ').substring(0, 19);
}

console.log('=== XIAOMI_SLEEP_TIME_SAMPLE (2 hari terakhir) ===');
const sleep = db.prepare(
    'SELECT * FROM XIAOMI_SLEEP_TIME_SAMPLE WHERE TIMESTAMP >= ? ORDER BY TIMESTAMP DESC LIMIT 10'
).all(prevStart);
sleep.forEach(r => {
    console.log(JSON.stringify({
        ...r,
        dt_start: toWIB(r.TIMESTAMP),
        dt_wakeup: toWIB(r.WAKEUP_TIME),
        total_min: r.TOTAL_DURATION,
        deep_min: r.DEEP_SLEEP_DURATION,
        light_min: r.LIGHT_SLEEP_DURATION,
        rem_min: r.REM_SLEEP_DURATION,
        awake_min: r.AWAKE_DURATION
    }));
});

console.log('');
console.log('=== XIAOMI_DAILY_SUMMARY_SAMPLE (2 hari terakhir) ===');
const daily = db.prepare(
    'SELECT * FROM XIAOMI_DAILY_SUMMARY_SAMPLE WHERE TIMESTAMP >= ? ORDER BY TIMESTAMP DESC LIMIT 5'
).all(prevStart);
daily.forEach(r => {
    console.log(JSON.stringify({ ...r, dt: toWIB(r.TIMESTAMP) }));
});

