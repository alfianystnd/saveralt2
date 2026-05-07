const https = require('https');

function req(path, body) {
  return new Promise(r => {
    const d = JSON.stringify(body);
    const o = {
      hostname: 'savera_api.idcapps.net',
      path,
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Accept': 'application/json', 'Content-Length': Buffer.byteLength(d) }
    };
    const rq = https.request(o, res => { let b = ''; res.on('data', c => b += c); res.on('end', () => r({ s: res.statusCode, b })) });
    rq.on('error', e => r({ s: 0, b: e.message }));
    rq.write(d);
    rq.end();
  });
}

function reqHost(hostname, path, body) {
  return new Promise(r => {
    const d = JSON.stringify(body);
    const o = {
      hostname,
      path,
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Accept': 'application/json', 'Content-Length': Buffer.byteLength(d) }
    };
    const rq = https.request(o, res => { let b = ''; res.on('data', c => b += c); res.on('end', () => r({ s: res.statusCode, b })) });
    rq.on('error', e => r({ s: 0, b: e.message }));
    rq.write(d);
    rq.end();
  });
}

function get(path) {
  return new Promise(r => {
    https.get('https://savera_api.idcapps.net' + path, { headers: { 'Accept': 'application/json' } }, res => {
      let b = ''; res.on('data', c => b += c); res.on('end', () => r({ s: res.statusCode, b }));
    }).on('error', e => r({ s: 0, b: e.message }));
  });
}

(async () => {
  console.log('=== ungguldinamika.com: Login dengan username/NIK ===');
  let a = await reqHost('savera_api.ungguldinamika.com', '/api/login', { username: '24011950928', password: '123456' });
  console.log('Status:', a.s, a.b.substring(0, 500));

  console.log('\n=== idcapps.net: health ===');
  let h = await get('/api/health');
  console.log('Status:', h.s, h.b.substring(0, 200));
})();
