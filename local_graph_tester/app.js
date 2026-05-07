const $ = (id) => document.getElementById(id);

let combinedChart;
let viewMode = 'line';
let lastSeriesData = null;
let lastSpo2 = [];
let lastStress = [];

const KIND = {
  LIGHT_SLEEP: 0x00000002,
  DEEP_SLEEP: 0x00000004,
  REM_SLEEP: 0x01000000,
  AWAKE_SLEEP: 0x02000000,
  NOT_WORN: 0x00000008,
};

const SLEEP_BAND_HEIGHT = 120;
const STAGE_COLORS = {
  deep: '#000000',
  light: '#7dd3fc',
  rem: '#7c3aed',
  awake: '#b45309',
};

const STAGE_BAND_COLORS = {
  deep: 'rgba(0,0,0,0.46)',
  light: 'rgba(125,211,252,0.35)',
  rem: 'rgba(124,58,237,0.30)',
  awake: 'rgba(245,158,11,0.24)',
};

const sleepBandPlugin = {
  id: 'sleepBandPlugin',
  beforeDatasetsDraw(chart, args, pluginOptions) {
    const opts = pluginOptions || {};
    const segments = opts.segments || [];
    if (!segments.length) return;

    const { ctx, chartArea, scales } = chart;
    const xScale = scales.x;
    if (!xScale || !chartArea) return;

    ctx.save();
    for (const seg of segments) {
      const x1 = xScale.getPixelForValue(seg.start);
      const x2 = xScale.getPixelForValue(seg.end);
      const w = Math.max(1, x2 - x1);
      ctx.fillStyle = seg.color;
      ctx.fillRect(x1, chartArea.top, w, chartArea.bottom - chartArea.top);

      // Add hatch on Awake bands so it is clearly different from Deep Sleep.
      if (seg.stage === 'awake') {
        ctx.save();
        ctx.beginPath();
        ctx.rect(x1, chartArea.top, w, chartArea.bottom - chartArea.top);
        ctx.clip();
        ctx.strokeStyle = 'rgba(120,53,15,0.45)';
        ctx.lineWidth = 1;
        const height = chartArea.bottom - chartArea.top;
        for (let sx = x1 - height; sx < x2 + height; sx += 9) {
          ctx.beginPath();
          ctx.moveTo(sx, chartArea.bottom);
          ctx.lineTo(sx + height, chartArea.top);
          ctx.stroke();
        }
        ctx.restore();
      }
    }
    ctx.restore();
  },
};

const chartFramePlugin = {
  id: 'chartFramePlugin',
  beforeDraw(chart) {
    const { ctx, chartArea } = chart;
    if (!chartArea) return;
    ctx.save();
    const g = ctx.createLinearGradient(0, chartArea.top, 0, chartArea.bottom);
    g.addColorStop(0, 'rgba(255,255,255,0.95)');
    g.addColorStop(1, 'rgba(248,250,252,0.9)');
    ctx.fillStyle = g;
    ctx.fillRect(chartArea.left, chartArea.top, chartArea.right - chartArea.left, chartArea.bottom - chartArea.top);
    ctx.strokeStyle = 'rgba(148,163,184,0.22)';
    ctx.lineWidth = 1;
    ctx.strokeRect(chartArea.left, chartArea.top, chartArea.right - chartArea.left, chartArea.bottom - chartArea.top);
    ctx.restore();
  },
};

function toLabel(ts) {
  const d = new Date(ts * 1000);
  return d.toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' });
}

async function fetchJson(url) {
  const r = await fetch(url);
  if (!r.ok) throw new Error(`HTTP ${r.status}`);
  return r.json();
}

async function loadUsers() {
  const modeEl = $('userMode');
  const mode = modeEl ? modeEl.value : 'latest';
  const isLatestOnly = mode !== 'all';
  const data = await fetchJson(isLatestOnly ? '/api/users?single=1' : '/api/users');
  const sel = $('user');
  sel.innerHTML = '';
  for (const u of data.users || []) {
    const o = document.createElement('option');
    o.value = u;
    o.textContent = `User ${u}`;
    sel.appendChild(o);
  }
  if (!sel.value && sel.options.length) sel.selectedIndex = 0;
}

function countSleepStages(activityRows) {
  const out = { deep: 0, light: 0, rem: 0, awake: 0 };
  for (const row of activityRows || []) {
    const stage = stageFromKind(row.kind);
    if (!stage) continue;
    if (stage === 'deep') out.deep += 1;
    else if (stage === 'light') out.light += 1;
    else if (stage === 'rem') out.rem += 1;
    else out.awake += 1;
  }
  return out;
}

function sumSleepMinutes(sleepSessions) {
  let deep = 0, light = 0, rem = 0, awake = 0;
  for (const s of sleepSessions || []) {
    deep += Number(s.deepSleepDuration || 0);
    light += Number(s.lightSleepDuration || 0);
    rem += Number(s.remSleepDuration || 0);
    awake += Number(s.awakeSleepDuration || 0);
  }
  return {
    deep: Math.round(deep / 60),
    light: Math.round(light / 60),
    rem: Math.round(rem / 60),
    awake: Math.round(awake / 60),
    total: Math.round((deep + light + rem + awake) / 60),
  };
}

async function loadDates() {
  const user = $('user').value;
  const data = await fetchJson(`/api/dates?user=${encodeURIComponent(user)}`);
  const sel = $('date');
  sel.innerHTML = '';
  for (const d of data.dates || []) {
    const o = document.createElement('option');
    o.value = d;
    o.textContent = d;
    sel.appendChild(o);
  }
  if (sel.options.length) sel.selectedIndex = sel.options.length - 1;
}

function setCounters(meta, spo2Len, stressLen) {
  $('cActivity').textContent = String(meta.counts.activity || 0);
  $('cHr').textContent = String(meta.counts.heartRate || 0);
  $('cSpo2').textContent = String(spo2Len || 0);
  $('cStress').textContent = String(stressLen || 0);
}

function destroyCharts() {
  if (combinedChart) combinedChart.destroy();
}

function buildTimeline(data, spo2, stress) {
  return Array.from(new Set([
    ...(data.activity || []).map((x) => x.timestamp),
    ...(spo2 || []).map((x) => x.timestamp),
    ...(stress || []).map((x) => x.timestamp),
  ])).sort((a, b) => a - b);
}

function stageFromKind(kind) {
  const k = Number(kind || 0);
  if ((k & KIND.DEEP_SLEEP) !== 0) return 'deep';
  if ((k & KIND.LIGHT_SLEEP) !== 0) return 'light';
  if ((k & KIND.REM_SLEEP) !== 0) return 'rem';
  if ((k & KIND.AWAKE_SLEEP) !== 0 || (k & KIND.NOT_WORN) !== 0) return 'awake';
  return null;
}

function buildSleepSegments(activity, minTs, maxTs) {
  const points = (activity || []).slice().sort((a, b) => a.timestamp - b.timestamp);
  if (!points.length) {
    return [{ start: minTs, end: maxTs, color: STAGE_COLORS.awake }];
  }

  const segments = [];
  let currentStage = stageFromKind(points[0].kind) || 'awake';
  let segStart = points[0].timestamp;

  for (let i = 1; i < points.length; i++) {
    const st = stageFromKind(points[i].kind) || 'awake';
    if (st !== currentStage) {
      segments.push({
        start: segStart,
        end: points[i].timestamp,
        stage: currentStage,
        color: STAGE_BAND_COLORS[currentStage] || STAGE_BAND_COLORS.awake,
      });
      segStart = points[i].timestamp;
      currentStage = st;
    }
  }

  segments.push({
    start: segStart,
    end: Math.max(maxTs, points[points.length - 1].timestamp),
    stage: currentStage,
    color: STAGE_BAND_COLORS[currentStage] || STAGE_BAND_COLORS.awake,
  });

  if (segments[0].start > minTs) {
    segments.unshift({ start: minTs, end: segments[0].start, stage: 'awake', color: STAGE_BAND_COLORS.awake });
  }
  const last = segments[segments.length - 1];
  if (last.end < maxTs) {
    segments.push({ start: last.end, end: maxTs, stage: 'awake', color: STAGE_BAND_COLORS.awake });
  }

  return segments;
}

function makeSleepClock(data) {
  const canvas = $('clockChart');
  if (!canvas) return;
  const ctx = canvas.getContext('2d');
  const wrap = canvas.parentElement;
  const size = Math.min(wrap.clientWidth - 16, 480);
  const dpr = window.devicePixelRatio || 1;
  canvas.width = size * dpr;
  canvas.height = size * dpr;
  canvas.style.width = size + 'px';
  canvas.style.height = size + 'px';
  ctx.scale(dpr, dpr);
  ctx.clearRect(0, 0, size, size);

  const cx = size / 2, cy = size / 2;
  const R = size * 0.44;
  const Rband = R * 0.83;
  const Rface = R * 0.81;

  function tsToAngle(ts) {
    const d = new Date(ts * 1000);
    const sod = d.getHours() * 3600 + d.getMinutes() * 60 + d.getSeconds();
    return (sod / 86400) * 2 * Math.PI - Math.PI / 2;
  }

  const activity = (data.activity || []).slice().sort((a, b) => a.timestamp - b.timestamp);
  const ptArcW = (60 / 86400) * 2 * Math.PI;

  // 1. Not-worn ring background
  ctx.beginPath();
  ctx.arc(cx, cy, R, 0, 2 * Math.PI);
  ctx.arc(cx, cy, Rband, 0, 2 * Math.PI, true);
  ctx.fillStyle = 'rgba(241,245,249,0.85)';
  ctx.fill();

  // 2. Worn segments (gray)
  for (const pt of activity) {
    const a = tsToAngle(pt.timestamp) - ptArcW / 2;
    ctx.beginPath();
    ctx.arc(cx, cy, R, a, a + ptArcW);
    ctx.arc(cx, cy, Rband, a + ptArcW, a, true);
    ctx.closePath();
    ctx.fillStyle = 'rgba(148,163,184,0.5)';
    ctx.fill();
  }

  // 3. Sleep stage arcs
  const stageCol = {
    light: 'rgba(167,139,250,0.93)',
    deep: 'rgba(88,28,135,0.96)',
    rem: 'rgba(37,99,235,0.93)',
    awake: 'rgba(249,115,22,0.88)',
  };
  for (const pt of activity) {
    const stage = stageFromKind(pt.kind);
    if (!stage) continue;
    const a = tsToAngle(pt.timestamp) - ptArcW / 2;
    ctx.beginPath();
    ctx.arc(cx, cy, R, a, a + ptArcW);
    ctx.arc(cx, cy, Rband, a + ptArcW, a, true);
    ctx.closePath();
    ctx.fillStyle = stageCol[stage];
    ctx.fill();
  }

  // 4. Ring borders
  for (const r of [R, Rband]) {
    ctx.beginPath();
    ctx.arc(cx, cy, r, 0, 2 * Math.PI);
    ctx.strokeStyle = 'rgba(148,163,184,0.3)';
    ctx.lineWidth = 1;
    ctx.stroke();
  }

  // 5. Clock face background (night / day)
  ctx.save();
  ctx.beginPath();
  ctx.arc(cx, cy, Rface, 0, 2 * Math.PI);
  ctx.clip();
  // Night half (18:00 → midnight → 6:00): counterclockwise from π to 0
  const ng = ctx.createLinearGradient(cx, cy - Rface, cx, cy);
  ng.addColorStop(0, '#1e3a5f'); ng.addColorStop(1, '#334155');
  ctx.beginPath(); ctx.moveTo(cx, cy); ctx.arc(cx, cy, Rface, Math.PI, 0, true); ctx.closePath();
  ctx.fillStyle = ng; ctx.fill();
  // Day half (6:00 → noon → 18:00): clockwise from 0 to π
  const dg = ctx.createLinearGradient(cx, cy, cx, cy + Rface);
  dg.addColorStop(0, '#fde68a'); dg.addColorStop(1, '#fbbf24');
  ctx.beginPath(); ctx.moveTo(cx, cy); ctx.arc(cx, cy, Rface, 0, Math.PI, false); ctx.closePath();
  ctx.fillStyle = dg; ctx.fill();
  ctx.restore();

  // 6. Face border
  ctx.beginPath(); ctx.arc(cx, cy, Rface, 0, 2 * Math.PI);
  ctx.strokeStyle = 'rgba(148,163,184,0.5)'; ctx.lineWidth = 1.5; ctx.stroke();

  // 7. Hour ticks
  for (let h = 0; h < 24; h++) {
    const a = (h / 24) * 2 * Math.PI - Math.PI / 2;
    const isMajor = h % 6 === 0;
    const rIn = Rface * (isMajor ? 0.85 : 0.91);
    ctx.beginPath();
    ctx.moveTo(cx + rIn * Math.cos(a), cy + rIn * Math.sin(a));
    ctx.lineTo(cx + Rface * 0.975 * Math.cos(a), cy + Rface * 0.975 * Math.sin(a));
    ctx.strokeStyle = isMajor ? 'rgba(148,163,184,0.85)' : 'rgba(148,163,184,0.35)';
    ctx.lineWidth = isMajor ? 2 : 1;
    ctx.stroke();
  }

  // 8. Cardinal labels (0, 6, 12, 18)
  for (const [h, lbl] of [[0, '0'], [6, '6'], [12, '12'], [18, '18']]) {
    const a = (h / 24) * 2 * Math.PI - Math.PI / 2;
    ctx.font = `700 ${Math.round(Rface * 0.11)}px Manrope, sans-serif`;
    ctx.fillStyle = (h === 0 || h >= 18) ? '#e2e8f0' : '#1e3a5f';
    ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
    ctx.fillText(lbl, cx + Rface * 0.73 * Math.cos(a), cy + Rface * 0.73 * Math.sin(a));
  }

  // 9. PM / AM
  ctx.font = `700 ${Math.round(Rface * 0.088)}px Manrope, sans-serif`;
  ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
  ctx.fillStyle = '#dc2626'; ctx.fillText('PM', cx - Rface * 0.29, cy - Rface * 0.07);
  ctx.fillStyle = '#1d4ed8'; ctx.fillText('AM', cx + Rface * 0.29, cy - Rface * 0.07);

  // 10. Moon
  const mx = cx - Rface * 0.3, my = cy - Rface * 0.42, mr = Rface * 0.1;
  ctx.fillStyle = '#fcd34d';
  ctx.beginPath(); ctx.arc(mx, my, mr, 0, 2 * Math.PI); ctx.fill();
  ctx.fillStyle = '#1e3a5f';
  ctx.beginPath(); ctx.arc(mx + mr * 0.56, my - mr * 0.22, mr * 0.82, 0, 2 * Math.PI); ctx.fill();

  // 11. Stars
  ctx.fillStyle = '#fcd34d';
  for (const [sx, sy, sr] of [
    [cx + Rface * 0.2, cy - Rface * 0.5, 0.022],
    [cx - Rface * 0.5, cy - Rface * 0.22, 0.018],
    [cx + Rface * 0.45, cy - Rface * 0.3, 0.018],
    [cx + Rface * 0.3, cy - Rface * 0.58, 0.02],
    [cx - Rface * 0.12, cy - Rface * 0.68, 0.02],
  ]) { ctx.beginPath(); ctx.arc(sx, sy, Rface * sr, 0, 2 * Math.PI); ctx.fill(); }

  // 12. Sun
  const sX = cx + Rface * 0.37, sY = cy + Rface * 0.43, sR = Rface * 0.12;
  const sg = ctx.createRadialGradient(sX, sY, sR * 0.2, sX, sY, sR);
  sg.addColorStop(0, '#fff7ed'); sg.addColorStop(1, '#fb923c');
  ctx.fillStyle = sg; ctx.beginPath(); ctx.arc(sX, sY, sR, 0, 2 * Math.PI); ctx.fill();
  ctx.strokeStyle = '#f97316'; ctx.lineWidth = 1.5;
  for (let i = 0; i < 8; i++) {
    const ra = (i / 8) * 2 * Math.PI;
    ctx.beginPath();
    ctx.moveTo(sX + (sR + 3) * Math.cos(ra), sY + (sR + 3) * Math.sin(ra));
    ctx.lineTo(sX + (sR + 8) * Math.cos(ra), sY + (sR + 8) * Math.sin(ra));
    ctx.stroke();
  }

  // 13. Sleep needle (arrow pointing to midpoint of main sleep session)
  const ms = data.sleep && data.sleep.length ? data.sleep[0] : null;
  if (ms) {
    const midTs = Math.round((ms.sleepStart + ms.sleepEnd) / 2);
    const na = tsToAngle(midTs);
    const nLen = Rface * 0.56, nW = Rface * 0.09, pA = na + Math.PI / 2;
    ctx.save();
    ctx.shadowColor = 'rgba(109,40,217,0.4)'; ctx.shadowBlur = 10;
    ctx.beginPath();
    ctx.moveTo(cx + nLen * Math.cos(na), cy + nLen * Math.sin(na));
    ctx.lineTo(cx + nW * Math.cos(pA), cy + nW * Math.sin(pA));
    ctx.lineTo(cx - nW * 0.3 * Math.cos(na), cy - nW * 0.3 * Math.sin(na));
    ctx.lineTo(cx - nW * Math.cos(pA), cy - nW * Math.sin(pA));
    ctx.closePath();
    ctx.fillStyle = '#7c3aed'; ctx.fill();
    ctx.restore();
  }

  // 14. Center circle
  ctx.shadowColor = 'rgba(109,40,217,0.5)'; ctx.shadowBlur = 8;
  ctx.fillStyle = '#7c3aed';
  ctx.beginPath(); ctx.arc(cx, cy, Rface * 0.052, 0, 2 * Math.PI); ctx.fill();
  ctx.shadowBlur = 0;

  // 15. "HARI INI" + date label
  ctx.font = `800 ${Math.round(Rface * 0.115)}px Manrope, sans-serif`;
  ctx.fillStyle = '#dc2626'; ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
  ctx.fillText('HARI INI', cx, cy + Rface * 0.51);
  if (data.meta && data.meta.date) {
    ctx.font = `600 ${Math.round(Rface * 0.075)}px Manrope, sans-serif`;
    ctx.fillStyle = '#1e293b';
    ctx.fillText(data.meta.date, cx, cy + Rface * 0.645);
  }
}

function renderCurrent() {
  if (!lastSeriesData) return;
  const lineCanvas = $('combinedChart');
  const clockCanvas = $('clockChart');
  destroyCharts();
  if (viewMode === 'clock') {
    lineCanvas.style.display = 'none';
    clockCanvas.style.display = 'block';
    makeSleepClock(lastSeriesData);
  } else {
    lineCanvas.style.display = '';
    clockCanvas.style.display = 'none';
    makeCombinedChart(lastSeriesData, lastSpo2, lastStress);
  }
}

function makeCombinedChart(data, spo2, stress) {
  const timeline = buildTimeline(data, spo2, stress);
  if (!timeline.length) return;

  const activityMap = new Map((data.activity || []).map((x) => [x.timestamp, x]));
  const spo2Map = new Map((spo2 || []).map((x) => [x.timestamp, x.value]));
  const stressMap = new Map((stress || []).map((x) => [x.timestamp, x.value]));

  const hrData = [];
  const spo2Data = [];
  const stressData = [];

  for (const ts of timeline) {
    const row = activityMap.get(ts);
    const hr = row ? Number(row.heartRate || 0) : 0;
    const hrValid = row ? Boolean(row.hrValid) : false;
    const spo2Val = spo2Map.has(ts)
      ? Number(spo2Map.get(ts) || 0)
      : (row ? Number(row.spo2 || 0) : 0);
    const stressVal = stressMap.has(ts)
      ? Number(stressMap.get(ts) || 0)
      : (row ? Number(row.stress || 0) : 0);

    // Hide placeholder zeros to avoid dense overlapping lines at y=0.
    hrData.push({ x: ts, y: (Number.isFinite(hr) && hr > 0 && hrValid) ? hr : null });
    spo2Data.push({ x: ts, y: (Number.isFinite(spo2Val) && spo2Val > 0) ? spo2Val : null });
    stressData.push({ x: ts, y: (Number.isFinite(stressVal) && stressVal > 0) ? stressVal : null });
  }

  const minTs = timeline[0];
  const maxTs = timeline[timeline.length - 1];
  const segments = buildSleepSegments(data.activity || [], minTs, maxTs);

  const ctx = $('combinedChart');
  combinedChart = new Chart(ctx, {
    type: 'line',
    plugins: [chartFramePlugin, sleepBandPlugin],
    data: {
      datasets: [
        {
          label: 'Deep Sleep',
          data: [],
          borderColor: STAGE_COLORS.deep,
          pointStyle: 'rect',
          showLine: false,
          order: 1,
        },
        {
          label: 'Light Sleep',
          data: [],
          borderColor: STAGE_COLORS.light,
          pointStyle: 'rect',
          showLine: false,
          order: 1,
        },
        {
          label: 'REM Sleep',
          data: [],
          borderColor: STAGE_COLORS.rem,
          pointStyle: 'rect',
          showLine: false,
          order: 1,
        },
        {
          label: 'Awake Sleep',
          data: [],
          borderColor: STAGE_COLORS.awake,
          pointStyle: 'rect',
          showLine: false,
          order: 1,
        },
        {
          label: 'Heart Rate',
          data: hrData,
          yAxisID: 'yHr',
          borderColor: '#dc2626',
          backgroundColor: 'rgba(220,38,38,0.12)',
          borderWidth: 2.1,
          pointRadius: 0,
          pointHoverRadius: 3,
          pointHitRadius: 9,
          spanGaps: true,
          tension: 0.18,
          cubicInterpolationMode: 'monotone',
          order: 3,
        },
        {
          label: 'SPO2',
          data: spo2Data,
          yAxisID: 'ySpo2',
          borderColor: '#16a34a',
          backgroundColor: 'rgba(22,163,74,0.15)',
          borderWidth: 1.9,
          pointRadius: 0,
          pointHoverRadius: 3,
          pointHitRadius: 9,
          spanGaps: true,
          tension: 0.15,
          cubicInterpolationMode: 'monotone',
          order: 3,
        },
        {
          label: 'Stress',
          data: stressData,
          yAxisID: 'yStress',
          borderColor: '#7c3aed',
          backgroundColor: 'rgba(124,58,237,0.14)',
          borderWidth: 1.9,
          borderDash: [5, 4],
          pointRadius: 0,
          pointHoverRadius: 3,
          pointHitRadius: 9,
          spanGaps: true,
          tension: 0.15,
          cubicInterpolationMode: 'monotone',
          order: 3,
        },
      ],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      animation: {
        duration: 640,
        easing: 'easeOutQuart',
      },
      layout: {
        padding: { top: 6, right: 8, bottom: 2, left: 6 },
      },
      interaction: {
        mode: 'index',
        intersect: false,
      },
      plugins: {
        chartFramePlugin: {},
        sleepBandPlugin: { segments },
        legend: {
          display: true,
          position: 'bottom',
          labels: {
            usePointStyle: true,
            boxWidth: 12,
            color: '#334155',
            padding: 18,
            font: { size: 12, weight: '700' },
          },
        },
        tooltip: {
          backgroundColor: 'rgba(15,23,42,0.92)',
          titleColor: '#f8fafc',
          bodyColor: '#e2e8f0',
          borderColor: 'rgba(148,163,184,0.35)',
          borderWidth: 1,
          cornerRadius: 10,
          padding: 10,
          callbacks: {
            title(items) {
              if (!items || !items.length) return '';
              return toLabel(items[0].parsed.x);
            },
          },
        },
        zoom: {
          pan: {
            enabled: true,
            mode: 'x',
            modifierKey: null,
          },
          zoom: {
            wheel: { enabled: true },
            pinch: { enabled: true },
            mode: 'x',
          },
          limits: {
            x: { min: 'original', max: 'original' },
          },
        },
      },
      scales: {
        x: {
          type: 'linear',
          min: minTs,
          max: maxTs,
          ticks: {
            maxTicksLimit: 14,
            color: '#64748b',
            font: { size: 11, weight: '600' },
            callback(value) {
              return toLabel(value);
            },
          },
          grid: {
            color: 'rgba(100,116,139,0.15)',
            borderDash: [4, 4],
          },
        },
        yHr: {
          type: 'linear',
          position: 'left',
          min: 40,
          max: 180,
          title: { display: true, text: 'Heart Rate', color: '#dc2626' },
          ticks: { color: '#dc2626', font: { size: 11, weight: '700' } },
          grid: { color: 'rgba(100,116,139,0.16)', borderDash: [4, 4] },
        },
        ySpo2: {
          type: 'linear',
          position: 'right',
          min: 80,
          max: 100,
          title: { display: true, text: 'SpO2', color: '#16a34a' },
          ticks: { maxTicksLimit: 6, color: '#16a34a', font: { size: 11, weight: '700' } },
          grid: { drawOnChartArea: false },
        },
        yStress: {
          type: 'linear',
          position: 'right',
          min: 0,
          max: 100,
          offset: true,
          title: { display: true, text: 'Stress', color: '#7c3aed' },
          ticks: { maxTicksLimit: 7, color: '#7c3aed', font: { size: 11, weight: '700' } },
          grid: { drawOnChartArea: false },
        },
      },
    },
  });
}

async function loadSeries() {
  const user = $('user').value;
  const date = $('date').value;
  if (!user || !date) return;

  const data = await fetchJson(`/api/series?user=${encodeURIComponent(user)}&date=${encodeURIComponent(date)}`);

  const spo2Mode = $('spo2Mode').value;
  const stressMode = $('stressMode').value;
  lastSpo2 = spo2Mode === 'raw' ? data.spo2Raw : data.spo2Aligned;
  lastStress = stressMode === 'raw' ? data.stressRaw : data.stressAligned;
  lastSeriesData = data;

  setCounters(data.meta, lastSpo2.length, lastStress.length);
  renderCurrent();

  const c = data.meta.counts;
  const sleepMin = sumSleepMinutes(data.sleep || []);
  const sleepPts = countSleepStages(data.activity || []);
  $('note').textContent = [
    `User ${data.meta.userId} | ${data.meta.date}`,
    `Activity: ${c.activity}, Sleep sessions: ${c.sleep}, HR: ${c.heartRate}`,
    `Sleep durasi (menit dari data_sleep): Deep=${sleepMin.deep}m  Light=${sleepMin.light}m  REM=${sleepMin.rem}m  Awake=${sleepMin.awake}m  Total=${sleepMin.total}m`,
    `Sleep sample points (activity): Deep=${sleepPts.deep}pts  Light=${sleepPts.light}pts  REM=${sleepPts.rem}pts`,
    `SpO2 raw: ${c.spo2Raw}, Stress raw: ${c.stressRaw}`,
    `SpO2 aligned: ${c.spo2Aligned}, Stress aligned: ${c.stressAligned}`,
    `SpO2 off timeline: ${c.spo2OffTimeline}, Stress off timeline: ${c.stressOffTimeline}`,
  ].join('\n');
}

async function init() {
  try {
    await loadUsers();
    await loadDates();
    await loadSeries();
  } catch (e) {
    alert(`Gagal load data: ${e.message}`);
  }

  $('user').addEventListener('change', async () => {
    await loadDates();
    await loadSeries();
  });

  $('date').addEventListener('change', loadSeries);
  $('userMode').addEventListener('change', async () => {
    await loadUsers();
    await loadDates();
    await loadSeries();
  });
  $('spo2Mode').addEventListener('change', loadSeries);
  $('stressMode').addEventListener('change', loadSeries);
  $('load').addEventListener('click', loadSeries);
  $('refresh').addEventListener('click', async () => {
    await loadUsers();
    await loadDates();
    await loadSeries();
  });
  $('resetZoom').addEventListener('click', () => {
    if (combinedChart) combinedChart.resetZoom();
  });
  $('modeToggle').addEventListener('click', () => {
    viewMode = viewMode === 'line' ? 'clock' : 'line';
    $('modeToggle').textContent = viewMode === 'clock' ? '📈 Mode Grafik' : '🕐 Mode Jam';
    $('panelTitle').textContent = viewMode === 'clock' ? 'Sleep Clock (24 Jam)' : 'Combined Sleep, Heart Rate, SpO2, Stress';
    renderCurrent();
  });
}

init();
