# Backend P5M Hotfix - Deploy Checklist

## Quick Status Check Command (gunakan di server)

```bash
# 1. Check current deployed code memiliki updated_at di response
curl -s http://localhost:2026/api/p5m \
  -H "Authorization: Bearer TOKEN_USER" \
  -H "company: TEST" \
  | jq '.data.quiz | {id, title, created_at, updated_at}'

# Expected: updated_at field harus muncul (bukan null)
# Jika updated_at tidak ada = code belum di-deploy
```

## Symptoms Sekarang:
```
❌ Quiz aktif ID: 14 "tessss" (tidak berubah ke versi baru)
❌ updated_at: kosong/null (field tidak ada di response)
❌ already_submitted: true (tetap terkunci padahal seharusnya buka)
❌ Riwayat score ada quiz lain (SIM UNLOCK) tapi aktif tetap ID 14
```

## Action Items untuk Tim Backend:

### 1. Pull & Deploy Latest Code
```bash
# Di server production
cd /path/to/api_savera_2026-main
git pull origin main  # atau branch yang sesuai
php artisan migrate  # jika ada migration baru
php artisan cache:clear
php artisan config:clear
php artisan route:cache
systemctl restart savera-api  # atau service yang sesuai
```

### 2. Verify Patch Deployed dengan Call Live API
```bash
# Pakai token real user
TOKEN="user_token_here"
COMPANY="TEST"

echo "=== SEBELUM UPDATE QUIZ ===" 
curl -s http://savera_api.ungguldinamika.com/api/p5m \
  -H "Authorization: Bearer $TOKEN" \
  -H "company: $COMPANY" \
  | jq '{quiz_id: .data.quiz.id, quiz_title: .data.quiz.title, updated_at: .data.quiz.updated_at, already_submitted: .data.already_submitted}'

# Catat quiz_id (misal: 14)

echo ""
echo "=== UPDATE QUIZ ID 14 DI WEB (ubah title/content) ===" 
# Update via web admin panel, perhatikan waktu updated_at berubah

sleep 2

echo ""
echo "=== SESUDAH UPDATE QUIZ ===" 
curl -s http://savera_api.ungguldinamika.com/api/p5m \
  -H "Authorization: Bearer $TOKEN" \
  -H "company: $COMPANY" \
  | jq '{quiz_id: .data.quiz.id, quiz_title: .data.quiz.title, updated_at: .data.quiz.updated_at, already_submitted: .data.already_submitted}'

# Expected: already_submitted harus jadi FALSE
#           atau quiz_id berubah ke quiz baru
```

### 3. Check Database Langsung
```bash
# Di server database, periksa quiz terakhir untuk company TEST (id=7)
SELECT id, title, updated_at, created_at FROM quizzes 
WHERE company_id = 7 AND status = 1 
ORDER BY updated_at DESC LIMIT 5;
```

### 4. Test API Submit Duplicate
```bash
QUIZ_ID=14  # Sesuaikan dengan quiz aktif di response atas
TOKEN="user_token"
COMPANY="TEST"

# POST submit quiz (gunakan answers dummy atau real)
curl -X POST http://savera_api.ungguldinamika.com/api/p5m \
  -H "Authorization: Bearer $TOKEN" \
  -H "company: $COMPANY" \
  -H "Content-Type: application/json" \
  -d '{
    "quiz_id": '$QUIZ_ID',
    "answer": [
      {"id": 25, "value": "A"},
      {"id": 26, "value": "B"}
    ]
  }' | jq '{message, data}'

# Expected jika belum pernah submit: "Successfully created"
# Expected jika sudah submit: "Already submitted"
```

## Kriteria "Fix Berhasil":
- ✅ updated_at field ada di response
- ✅ Setelah update quiz, already_submitted berubah jadi false
- ✅ Mobile refresh menampilkan quiz baru atau bisa submit lagi
- ✅ Submit duplikat quiz sama menghasilkan "Already submitted"
- ✅ Submit quiz baru (different ID) berhasil dengan "Successfully created"

## Timeline:
- [ ] Pull code
- [ ] Deploy + restart service
- [ ] Run verification script
- [ ] Confirm dengan mobile team: coba refresh P5M screen

Timestamp Deploy: _______________
