# Guide Aplikasi Baru - saveranew-master

Panduan ini khusus untuk project `saveranew-master`.

## 1) Endpoint dan Jalur Fallback

Urutan jalur API:

- Primary: `http://saveraapi.ungguldinamika.com/api`
- Secondary: `http://saveraapi.idcapps.net/api`
- Local: dari konfigurasi route backend (IP/port lokal)

Catatan:

- Aplikasi menyimpan `last good base` dan akan pakai jalur sehat terakhir.
- Aplikasi refresh route config berkala tiap 3 menit (`/route-config`).
- Jika backend kirim `local_ip/local_port` atau `local_base_url`, aplikasi update jalur lokal otomatis.

## 2) Prioritas Upload

Prioritas di antrean upload:

- `summary` = 400 (paling tinggi)
- `network-probe` = 300
- `detail` = 200
- `p5m/checkpoint` = 150
- lainnya = 10

Rule ini membuat data inti tetap dikirim dulu saat jaringan jelek.

## 3) Kapasitas Antrean dan Dead Letter

- Maks item antrean lokal: `1000`
- Maks item dead letter: `300`
- Default max attempt per item: `8`

Jika antrean penuh:

- Item paling lama dipindah ke dead letter dengan reason `queue_overflow`.

Jika status fatal (4xx non retryable):

- Item dipindah ke dead letter dengan reason sesuai status.

## 4) Retry dan Backoff

Retry aktif untuk error network/status retryable. Pola backoff:

- `/summary`: 15 detik (awal), lalu 60 detik, lalu 5 menit
- `/network-probe`: 20 detik, lalu 2 menit
- `/p5m/checkpoint`: 45 detik, lalu 3 menit
- `/detail`: 25 detik, lalu 60 detik, lalu 3 menit
- endpoint lain: exponential backoff

Tujuan:

- Summary tetap real-time secepat mungkin.
- Data lain tetap masuk tanpa membebani server saat gangguan.

## 5) FTW Manual dan P5M Manual

Endpoint yang dicoba berurutan:

- `/fit-to-work/manual`
- `/fit-to-work`
- `/fatigue/manual`
- `/fatigue`
- `/p5m/manual`

Behavior:

- Jika endpoint pertama tidak tersedia, aplikasi fallback ke endpoint berikutnya.
- Queue FTW manual lokal tetap disimpan sampai bisa sync.
- Hak akses FTW manual tetap ditentukan backend (whitelist user di database backend).

## 6) Penyimpanan Lokal Penting

Key utama di mobile:

- `API_UPLOAD_QUEUE`
- `API_UPLOAD_DEAD_LETTER`
- `FTW_MANUAL_QUEUE`
- `FTW_MANUAL_HISTORY`
- `API_PRIMARY_BASE_URL`
- `API_SECONDARY_BASE_URL`
- `API_LOCAL_BASE_URL`
- `API_LAST_GOOD_BASE_URL`

Manfaat:

- Aplikasi tetap operasional saat offline/intermitten.
- Data tidak hilang, hanya tertunda lalu disinkronkan.

## 7) Checklist UAT Sebelum Release

1. Login + token valid.
2. Upload summary sukses di jaringan normal.
3. Matikan internet, lakukan upload -> masuk queue.
4. Hidupkan internet -> queue tersinkron otomatis.
5. Uji fallback jalur API (primary down, secondary/local tetap jalan).
6. Uji FTW manual:
   - user whitelist -> bisa submit
   - user non-whitelist -> terkunci dari backend
7. Pastikan dead letter bisa dibaca untuk analisa error.

## 8) Build APK

Gunakan script resilient:

```powershell
./build-release-resilient.bat
```

atau

```powershell
powershell -ExecutionPolicy Bypass -File .\build-release-resilient.ps1
```

## 9) Rekomendasi Operasional

- Monitor API latency, error rate, dan ukuran queue.
- Saat jam sibuk, utamakan stabilitas endpoint summary.
- Pastikan minimal satu jalur endpoint selalu aktif (primary/secondary/local).
- Review dead letter harian agar root-cause cepat ditemukan.
