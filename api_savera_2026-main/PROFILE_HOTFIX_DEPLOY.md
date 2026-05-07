## Tujuan

Membuat `POST /api/login` dan `GET /api/profile` kembali sesuai API docs:

- login tetap berhasil dengan `email` + `password`
- login mengembalikan token
- profile membaca data user + employee dari database production
- tidak bergantung pada MAC/device saat login awal

## File Yang Harus Di-Deploy

Deploy 2 file ini ke server production:

1. `app/Http/Controllers/AuthController.php`
2. `app/Http/Controllers/ApiController.php`

## Kenapa 2 File Ini

`AuthController.php`:

- login sudah menerima identifier lama seperti `admin`
- login mencoba resolve employee dari database
- jika menemukan row employee yang cocok tetapi `user_id` masih `null`, controller akan menghubungkannya otomatis
- response login bisa mengembalikan `company_code`, `department_name`, dan `employee`

`ApiController.php`:

- `GET /api/profile` membaca profile dari database berdasarkan user login
- jika employee ditemukan tetapi belum terhubung, controller mencoba auto-link berdasarkan `users.name` / `users.email` ke `employees.code` / `employees.fullname` / `employees.email`
- company diturunkan dari employee context, bukan hanya dari header `company`

## Langkah Deploy

Opsi paling cepat di server production:

```powershell
powershell -ExecutionPolicy Bypass -File .\deploy_profile_hotfix.ps1
```

Script itu akan:

1. copy `AuthController.php`
2. copy `ApiController.php`
3. menjalankan `artisan optimize:clear`

Jika deploy manual, jalankan di server project Laravel production:

```powershell
cd D:\APPS\savera-api\savera-api
```

Salin 2 file di atas ke path yang sama di server, lalu bersihkan cache Laravel:

```powershell
C:\xampp\php\php.exe artisan optimize:clear
```

Jika memakai opcache / php-cgi pool, restart service web/PHP yang aktif.

## Validasi Sesudah Deploy

### 1. Login

```bash
curl -s -X POST "https://savera_api.ungguldinamika.com/api/login" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json" \
  -H "company: SAVERA" \
  -d '{"email":"admin","password":"admin"}'
```

Ekspektasi minimum:

- HTTP `200`
- body berisi `token`

Ekspektasi ideal:

- body juga berisi `company_code`
- body juga berisi `employee`

### 2. Profile

Pakai token dari langkah login:

```bash
curl -s "https://savera_api.ungguldinamika.com/api/profile" \
  -H "Accept: application/json" \
  -H "Authorization: Bearer TOKEN_DARI_LOGIN" \
  -H "company: SAVERA"
```

Ekspektasi:

- HTTP `200`
- body berisi:
  - `id`
  - `name`
  - `email`
  - `employee`
  - `company_code`

### 3. Jika Masih 404 `Company not found.`

Berarti salah satu kondisi ini masih terjadi di production:

1. file controller belum benar-benar ter-deploy
2. cache/opcache belum bersih
3. data production tidak punya row `employees` yang cocok ke user login
4. `employees.company_id` kosong pada row yang cocok

## Data Yang Harus Ada Di Database

Agar `GET /api/profile` sukses, production minimal harus punya:

1. row `users` untuk akun login, contoh `admin`
2. row `employees` yang cocok ke user itu, baik:
   - `employees.user_id = users.id`, atau
   - `employees.code = users.name/email`, atau
   - `employees.fullname = users.name`, atau
   - `employees.email = users.email`
3. `employees.company_id` terisi valid

## Bukti Blocker Sebelum Deploy

Sebelum hotfix di-deploy, production live menunjukkan pola berikut:

1. `POST /api/login` sukses `200`
2. `GET /api/profile` selalu `404 {"message":"Company not found."}`
3. terjadi baik dengan header `company: SAVERA`, `company: INDEXIM`, maupun tanpa header company

Itu berarti mobile sudah benar mengirim request, tetapi backend production belum bisa resolve profile user dari database.