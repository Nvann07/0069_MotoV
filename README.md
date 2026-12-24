# MOTOV - Aplikasi Penyewaan Motor (Android)

Aplikasi Android penyewaan motor MOTOV berbasis Kotlin dan Jetpack Compose dengan arsitektur MVVM, REST API Retrofit, DataStore, Coil 3, dan desain **Liquid Glass (Glassmorphism)** monokrom.

---

## 🚀 Teknologi & Arsitektur
- **Bahasa**: Kotlin
- **UI Toolkit**: Jetpack Compose & Material 3 (Monokrom: Hitam, Abu, Putih)
- **Design System**: Liquid Glass (Translucent Frosted Glass, Floating Pill Bottom Bar, Smooth Rounded Corners)
- **Ikon**: Google Material Icons Extended (`androidx.compose.material:material-icons-extended`)
- **Arsitektur**: MVVM (Model-View-ViewModel) + Repository Pattern
- **Jaringan**: Retrofit 2 + OkHttp 4 (with Logging Interceptor & User-Agent Interceptor)
- **Penyimpanan Lokal**: DataStore Preferences (Token JWT) & Local Storage (TXT Export)
- **Pemuatan Gambar**: Coil 3 (OkHttp Network)
- **Navigasi**: Navigation Compose dengan Floating Pill Bottom Navigation Bar (Penyewa & Admin)

---

## 📋 Status Implementasi Fitur (REQ-001 s.d. REQ-073)

| Fitur | Status | Keterangan |
|---|---|---|
| **Otentikasi & Akun** | ✅ Selesai | Login dengan dropdown role (Penyewa/Admin), Registrasi (Validasi Nama tanpa simbol, @gmail.com, Password Kombinasi), Refresh Token Otomatis |
| **Profil & Keamanan** | ✅ Selesai | Ubah profil (nama & no_wa), Ganti Kata Sandi, Syarat & Ketentuan, Kebijakan Privasi, Bantuan |
| **Katalog Motor** | ✅ Selesai | Daftar motor, Detail motor, Filter Merek/Status/Tipe/Rentang Harga, Pengurutan (Termurah/Termahal/Rating/Terbaru) |
| **Pemesanan** | ✅ Selesai | Alur Terpisah: DetailMotor -> FormPemesanan -> DetailPesanan (Draft/Terkirim). Kirim/Kirim Ulang WA, Salin WA |
| **Ekspor TXT & Berkas Saya** | ✅ Selesai | Ekspor pesanan per item ke file `.txt` di penyimpanan lokal & Layar Berkas Saya (baca, daftar, hapus) |
| **Favorit** | ✅ Selesai | Tambah favorit (tombol Hati), Daftar favorit, Cari favorit, Edit Catatan/Label, Hapus favorit |
| **Ulasan** | ✅ Selesai | Daftar ulasan, Tulis ulasan bintang 1-5, Edit ulasan, Hapus ulasan, Filter Rating |
| **Panel Admin** | ✅ Selesai | Floating Pill Bottom Nav Bar Admin, Grid Statistik 2-Kolom Interaktif, Kelola Motor (Input Foto via Direct URL & Live Preview Coil, Tombol Tambah Motor di Kanan Atas), Kelola Pemilik (Hitung Motor & Format WA 628), Kelola Pengguna (Status AKTIF/DIBLOKIR & Proteksi Admin), Pantau Pesanan & Moderasi Ulasan |
| **UI/UX & Liquid Glass** | ✅ Selesai | Tema Monokrom, Liquid Glass styling di seluruh layar, Navigasi Bawah Penyewa & Admin, Loading/Empty/Error state |

---

### 🗓️ Progres Mingguan

- **Inisialisasi & Setup Proyek Mobile:** Penambahan dependency yang dibutuhkan untuk mendukung pengembangan aplikasi mobile, termasuk konfigurasi library dan kebutuhan dasar proyek.
- **Struktur Folder & Arsitektur:** Pengaturan struktur folder proyek untuk memisahkan komponen UI, halaman, navigasi, dan kebutuhan pengembangan lainnya agar kode lebih terorganisasi dan mudah dikembangkan.
- **Halaman Login:** Implementasi tampilan Login Screen sebagai halaman autentikasi pengguna, termasuk penyusunan komponen input dan tombol login.
- **Halaman Registrasi:** Implementasi tampilan Register Screen untuk menyediakan antarmuka pendaftaran akun pengguna baru.
- **Navigasi Autentikasi:** Implementasi navigasi antara Login Screen dan Register Screen, sehingga pengguna dapat berpindah halaman melalui aksi login dan registrasi.

---

## 📜 Log Commit Git Asli

```text
8248365 feat: terapkan floating pill bottom navbar vertikal dan google material icons
35d1e76 fix: optimasi pemuatan foto motor dari url dan backend compatibility
cd9bd3e fix: tambahkan browser user-agent pada coil network fetcher untuk google images
db7e9bc docs: perbarui README dengan rincian fitur panel admin
ad18185 feat: perbarui panel admin kelola motor pemilik pengguna dan navigasi bawah admin
b786fc3 feat: perbarui user flow penyewa dan validasi registrasi sesuai srs
e87e2b2 feat: tambahkan navigasi bawah penyewa dan scaffolding navigasi
```

---

## 👤 Kontributor
* **Owner & Single Contributor**: `Nvann07` (`nrizwardi@gmail.com`)
