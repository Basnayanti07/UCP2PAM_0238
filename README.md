# TernakKU — Aplikasi Pengelolaan Data Hewan Ternak

Aplikasi Android untuk **UCP 2 Pemrograman Aplikasi Mobile (PAM) 2026**.
Pengguna login dengan akun (JWT), lalu dapat mengelola data hewan ternak
(tambah, lihat, cari, ubah, hapus) yang tersimpan di backend Node.js + MySQL.

**Nama:** Basna Yanti Djakiman
**NIM:** [NIM LENGKAP]

## Fitur

| Fitur | Keterangan |
|---|---|
| Register | Buat akun baru (validasi username, email, password) |
| Login (autentikasi) | Login dengan email + password, server mengirim token JWT |
| Otorisasi | Setiap request data hewan membawa header `Authorization: Bearer <token>`; jika token habis/tidak valid (401/403) aplikasi kembali ke Login |
| Create | Tambah hewan: nama, jenis (dropdown), tanggal lahir (ketik / kalender), harga, status |
| Read | Daftar hewan (dikelompokkan Tersedia & Terjual beserta jumlahnya) + halaman detail |
| Update | Ubah data hewan dengan form yang sama |
| Delete | Hapus hewan dengan dialog konfirmasi |
| Search | Cari hewan berdasarkan nama atau jenis |
| Logout | Keluar dengan dialog konfirmasi |

## Teknologi

- Kotlin + Jetpack Compose (Material 3)
- Arsitektur **MVVM** (View – ViewModel – Repository)
- **Navigation Compose** (rute dengan argumen `idHewan`)
- **Retrofit** + Kotlinx Serialization + OkHttp (Interceptor token & logging)

## Struktur Folder

```
com.example.ternakku
├── modeldata     → data class (DataHewan, request/response auth & hewan)
├── apiservice    → ServiceApiTernak (endpoint Retrofit)
├── repositori    → Repository auth & hewan, SesiPengguna, ContainerApp, AplikasiTernak
├── viewmodel     → ViewModel tiap halaman, Validasi, PenyediaViewModel
├── view          → Halaman Login, Register, Home, Entry, Detail, Edit + komponen bersama
└── uicontroller  → PetaNavigasi (NavHost) + route/ (Destinasi tiap halaman)
```

## Cara Menjalankan

1. **Backend** ada di branch [`backend`](../../tree/backend) repo ini.
    - Jalankan MySQL (XAMPP) dan buat database sesuai `.env`.
    - Salin `.env.example` menjadi `.env`, isi `JWT_SECRET`.
    - `npm install`, lalu `npm run dev` → cek `http://localhost:3000/health`.
2. **Aplikasi Android** (branch `main`):
    - Buka project di Android Studio, lalu Run di emulator.
    - Aplikasi memanggil server di `http://10.0.2.2:3000/api/v1/`
      (`10.0.2.2` = alamat laptop dilihat dari emulator).

## Catatan

- Token JWT berlaku **15 menit** (diatur di backend). Setelah habis, aplikasi otomatis kembali ke Login.
- `targetSdk` diset **36** karena emulator Android 17 membatasi akses aplikasi
  ber-targetSdk 37 ke jaringan lokal (`10.0.2.2`), sehingga request ke server lokal timeout.
- Backend tidak memvalidasi input hewan, sehingga validasi dilakukan di aplikasi
  (wajib isi, harga > 0, format & kewajaran tanggal, jenis dari daftar).
- Token disimpan di memori: setelah aplikasi ditutup, pengguna perlu login lagi.