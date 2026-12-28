# Mancingku UI Testing

Pengujian UI otomatis (black-box) untuk website **Mancingku**, aplikasi pemesanan tempat pemancingan.
Repo ini hanya berisi skrip pengujian, kode aplikasinya tidak disertakan.

## Tools
- Katalon Studio 11.8.0
- Groovy
- Google Chrome
- Aplikasi yang diuji: Vue.js, Express.js, MySQL

## Cakupan Pengujian

| Modul | Test Case | Lulus | Gagal |
|---|---|---|---|
| Registrasi dan Login | TC-001 s.d. TC-006 | 6 | 0 |
| Beranda, Filter, dan Detail Spot | TC-007 s.d. TC-010 | 4 | 0 |
| Booking, Pembayaran, dan Tiket QR | TC-011 s.d. TC-015 | 4 | 1 |
| Ulasan Spot dan Akses Tamu | TC-016 s.d. TC-017 | 2 | 0 |
| Profil, Ganti Password, dan Logout | TC-018 s.d. TC-022 | 5 | 0 |
| Katalog, Blog, dan Tentang Kami | TC-023 s.d. TC-024 | 2 | 0 |
| **Total** | **24** | **23** | **1** |

Catatan: TC-050 sampai TC-053 adalah skrip versi lama sebelum ada perubahan test case, jadi tidak dihitung dalam 24 test case di atas.

## Temuan
**TC-015: Tiket belum dibayar tidak muncul di riwayat**
- **Langkah:** buat booking tanpa membayar, lalu buka daftar tiket di Profile.
- **Diharapkan:** tiket berstatus *pending* tampil.
- **Hasil:** daftar tiket kosong.
- **Penyebab:** query backend hanya mengambil tiket berstatus *paid*.
- **Saran:** tampilkan status *pending* dan *paid* beserta labelnya.

## Cara Menjalankan
1. Jalankan database, backend (`localhost:3000`), dan frontend (`localhost:5173`).
2. Buka proyek ini di Katalon Studio.
3. Pilih test case atau test suite, lalu klik **Run**.

## Batasan
- Pembayaran masih simulasi, belum terhubung ke payment gateway.
- Fitur Lupa Password dan halaman Admin belum diuji karena belum selesai.
