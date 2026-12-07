# TernakKU API: Backend UCP 2 PAM 2026

REST API untuk aplikasi Android **TernakKU** (sistem katalog hewan ternak).

| | |
|---|---|
| Nama | Basna Yanti Djakiman |
| NIM | 20240140238 |
| Aplikasi Android | branch `main` di repo ini |

**Sumber kode:** backend ini disediakan asisten praktikum
([PascalPPshaa/ternak-be](https://github.com/PascalPPshaa/ternak-be)) dan di-clone sesuai Ketentuan UCP 2.

## Teknologi

Node.js, Express, Sequelize (MySQL), JWT (`jsonwebtoken`), `bcrypt`, `express-validator`.

## Cara Menjalankan

1. Jalankan **MySQL** di XAMPP, lalu buat database kosong bernama `ternak` di phpMyAdmin.
   Tabel `accounts` dan `hewans` dibuat otomatis oleh Sequelize saat server pertama kali berjalan.
2. Salin `.env.example` menjadi `.env`, lalu isi `JWT_SECRET` dengan string acak.
3. Pasang dependensi: `npm install`.
   Jika npm menampilkan peringatan `allow-scripts` untuk bcrypt, jalankan `npm approve-scripts bcrypt` lalu `npm rebuild bcrypt`.
4. Jalankan server: `npm run dev`.
5. Cek: `http://localhost:3000/health` harus menampilkan `"status": "UP"`.

Dari emulator Android, server diakses lewat `http://10.0.2.2:3000/api/v1/`.

## Endpoint

Base URL: `http://localhost:3000/api/v1`

| Method | Endpoint | Keterangan | Token |
|---|---|---|---|
| POST | `/auth/register` | Daftar akun (`username`, `email`, `password`) | Tidak |
| POST | `/auth/login` | Login, mengembalikan `token` JWT (berlaku 1 hari) | Tidak |
| GET | `/hewan` | Daftar semua hewan | Ya |
| GET | `/hewan/{id}` | Detail satu hewan | Ya |
| POST | `/hewan` | Tambah hewan | Ya |
| PUT | `/hewan/{id}` | Ubah hewan | Ya |
| DELETE | `/hewan/{id}` | Hapus hewan | Ya |

Endpoint bertanda **Ya** wajib menyertakan header `Authorization: Bearer <token>`.

## Pengujian

Import `postman/UCP2_TernakKU.postman_collection.json` ke Postman, isi variabel `base_url`,
lalu jalankan **Login** terlebih dahulu. Token akan tersimpan otomatis ke variabel `token`.