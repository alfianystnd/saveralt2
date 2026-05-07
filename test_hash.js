const crypto = require('crypto');
const https = require('https');

const TOKEN = '2616|qRDm5U1xmmC7IS2yKro7OodhNPxiHI6cU0M03zda7bfb11a7';
const BASE_URL = 'https://savera_api.ungguldinamika.com/api';

function sha256(str) {
  return crypto.createHash('sha256').update(Buffer.from(str, 'utf8')).digest('hex');
}

function post(path, body) {
  return new Promise((resolve) => {
    const bodyBytes = Buffer.from(body, 'utf8');
    const options = {
      hostname: 'savera_api.ungguldinamika.com',
      path: '/api' + path,
      method: 'POST',
      headers: {
        'Authorization': 'Bearer ' + TOKEN,
        'company': 'UDU',
        'Content-Type': 'application/json',
        'Accept': 'application/json',
        'Content-Length': bodyBytes.length,
      },
    };
    const req = https.request(options, (res) => {
      let data = '';
      res.on('data', c => data += c);
      res.on('end', () => resolve({ status: res.statusCode, body: data }));
    });
    req.on('error', e => resolve({ status: 0, body: e.message }));
    req.write(bodyBytes);
    req.end();
  });
}

async function testHashMode(mode) {
  const activity = [{ timestamp: 1777480000, kind: 'DEEP_SLEEP', rawKind: 4, intensity: 0.5, steps: 0 }];
  const sleepSessions = [{ sleepStart: 1777478400, sleepEnd: 1777500000, durationMinutes: 365 }];
  const spo2 = [{ timestamp: 1777480000, spo2: 95 }];
  const stress = [{ timestamp: 1777480000, stress: 30 }];

  const counts = {
    activity: activity.length,
    sleep: sleepSessions.length,
    spo2: spo2.length,
    stress: stress.length,
  };
  const range = { min_ts: 1777478400, max_ts: 1777500000 };
  const data = { activity, sleep_sessions: sleepSessions, spo2, stress };

  // Build base payload WITHOUT hash fields
  const basePayload = {
    upload_id: 'test-' + Date.now() + '-mode' + mode,
    chunk_index: 1,
    chunk_count: 1,
    idempotency_key: 'test-idem-' + Date.now() + '-mode' + mode,
    sent_at: Math.floor(Date.now() / 1000),
    device_id: 17,
    user_id: 20,
    date: '2026-04-30',
    counts,
    range,
    data,
  };

  let hashSource;
  let payloadToSend;

  if (mode === 0) {
    // MODE 0: hash of body without hash field, with size field converged
    // Converge size
    basePayload.payload_size_bytes = 0;
    let bodyStr = JSON.stringify(basePayload);
    let size = Buffer.byteLength(bodyStr, 'utf8');
    let prev = -1;
    while (size !== prev) {
      prev = size;
      basePayload.payload_size_bytes = size;
      bodyStr = JSON.stringify(basePayload);
      size = Buffer.byteLength(bodyStr, 'utf8');
    }
    // Now hash = sha256 of bodyStr (without hash field)
    hashSource = JSON.stringify(basePayload);
    const hash = sha256(hashSource);
    basePayload.payload_hash_sha256 = hash;
    payloadToSend = JSON.stringify(basePayload);
    console.log(`\nMode 0: size=${size} hash=${hash}`);

  } else if (mode === 1) {
    // MODE 1: hash of body WITHOUT size AND without hash field
    const noSizeHash = Object.assign({}, basePayload);
    delete noSizeHash.payload_size_bytes;
    hashSource = JSON.stringify(noSizeHash);
    const hash = sha256(hashSource);
    // Now add size (converge) and hash
    basePayload.payload_size_bytes = 0;
    let bodyStr = JSON.stringify(basePayload);
    let size = Buffer.byteLength(bodyStr, 'utf8');
    let prev = -1;
    while (size !== prev) {
      prev = size;
      basePayload.payload_size_bytes = size;
      bodyStr = JSON.stringify(basePayload);
      size = Buffer.byteLength(bodyStr, 'utf8');
    }
    basePayload.payload_hash_sha256 = hash;
    payloadToSend = JSON.stringify(basePayload);
    console.log(`\nMode 1: hash over body-no-size, hash=${hash}`);

  } else if (mode === 2) {
    // MODE 2: hash of data block only
    hashSource = JSON.stringify(data);
    const hash = sha256(hashSource);
    basePayload.payload_size_bytes = 0;
    let bodyStr = JSON.stringify(basePayload);
    let size = Buffer.byteLength(bodyStr, 'utf8');
    let prev = -1;
    while (size !== prev) {
      prev = size;
      basePayload.payload_size_bytes = size;
      bodyStr = JSON.stringify(basePayload);
      size = Buffer.byteLength(bodyStr, 'utf8');
    }
    basePayload.payload_hash_sha256 = hash;
    payloadToSend = JSON.stringify(basePayload);
    console.log(`\nMode 2: hash of data block only, hash=${hash}`);

  } else if (mode === 3) {
    // MODE 3: hash of full body with empty hash field
    basePayload.payload_size_bytes = 0;
    let bodyStr = JSON.stringify(basePayload);
    let size = Buffer.byteLength(bodyStr, 'utf8');
    let prev = -1;
    while (size !== prev) {
      prev = size;
      basePayload.payload_size_bytes = size;
      bodyStr = JSON.stringify(basePayload);
      size = Buffer.byteLength(bodyStr, 'utf8');
    }
    basePayload.payload_hash_sha256 = '';
    hashSource = JSON.stringify(basePayload);
    const hash = sha256(hashSource);
    basePayload.payload_hash_sha256 = hash;
    payloadToSend = JSON.stringify(basePayload);
    console.log(`\nMode 3: hash of body with empty hash field, hash=${hash}`);

  } else if (mode === 4) {
    // MODE 4: hash of FULL SENT body (including hash field set to placeholder then swapped)
    // Client sends with dummy hash "0000...0000" (64 chars), backend replaces with 0s and hashes
    const ZERO_HASH = '0'.repeat(64);
    basePayload.payload_size_bytes = 0;
    basePayload.payload_hash_sha256 = ZERO_HASH;
    let bodyStr = JSON.stringify(basePayload);
    let size = Buffer.byteLength(bodyStr, 'utf8');
    let prev = -1;
    while (size !== prev) {
      prev = size;
      basePayload.payload_size_bytes = size;
      bodyStr = JSON.stringify(basePayload);
      size = Buffer.byteLength(bodyStr, 'utf8');
    }
    hashSource = JSON.stringify(basePayload); // body with 0000...0000 as hash
    const hash = sha256(hashSource);
    basePayload.payload_hash_sha256 = hash;
    payloadToSend = JSON.stringify(basePayload);
    console.log(`\nMode 4: hash of body with zero placeholder, hash=${hash}`);

  } else if (mode === 5) {
    // MODE 5: hash of raw body AS SENT (fully circular - just test if backend does hash(rawBody))
    // First build body with empty hash, then compute hash of that, then send with that hash
    // This is actually the same as mode 3 but we include payload_size_bytes AFTER hash is set
    basePayload.payload_size_bytes = 0;
    basePayload.payload_hash_sha256 = '';
    // Converge with hash field present
    let bodyStr = JSON.stringify(basePayload);
    let size = Buffer.byteLength(bodyStr, 'utf8');
    let prev = -1;
    while (size !== prev) {
      prev = size;
      basePayload.payload_size_bytes = size;
      bodyStr = JSON.stringify(basePayload);
      size = Buffer.byteLength(bodyStr, 'utf8');
    }
    // Now converge is done. Hash the body with empty hash
    hashSource = JSON.stringify(basePayload); // has empty hash field, converged size
    const hash = sha256(hashSource);
    // Replace empty hash with real hash (should be same length = 64 chars, same as empty string is NOT 64 chars...)
    // Adjust size for new hash length
    basePayload.payload_hash_sha256 = hash;
    payloadToSend = JSON.stringify(basePayload);
    console.log(`\nMode 5: hash of converged body with empty hash, hash=${hash}`);
  }

  const result = await post('/v2/ingest/wearable', payloadToSend);
  console.log(`Mode ${mode} → HTTP ${result.status}: ${result.body.substring(0, 300)}`);
  return result.status === 200;
}

async function main() {
  console.log('Testing hash modes...');
  for (let m = 0; m <= 5; m++) {
    const ok = await testHashMode(m);
    if (ok) {
      console.log(`\n✅ MODE ${m} WORKS!`);
      break;
    }
    // Small delay between requests
    await new Promise(r => setTimeout(r, 500));
  }
  console.log('\nDone.');
}

main().catch(console.error);
