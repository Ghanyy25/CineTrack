# 🎬 CineTrack

CineTrack adalah aplikasi Android modern untuk melacak, mencari, dan menemukan informasi detail seputar film. Dibangun menggunakan bahasa Java dan mengkonsumsi API dari [The Movie Database (TMDB)](https://www.themoviedb.org/).

Aplikasi ini didesain dengan UI/UX yang modern, menggunakan Material Design components, dan mendukung penuh *Dark Mode* untuk kenyamanan pengguna.

---

## ✨ Fitur Utama

### 📱 User & Authentication
* **Sistem Login & Register**: Autentikasi lokal menggunakan `SharedPreferences` dan `SQLite`. Pengguna harus login untuk dapat mengakses fitur utama.
* **Manajemen Sesi**: Aplikasi mengingat status login pengguna sehingga tidak perlu login berulang kali.

### 🎥 Eksplorasi Film
* **Home Dashboard**: Menampilkan daftar film berdasarkan kategori:
  * *Popular Movies* (Film Terpopuler)
  * *Top Rated Movies* (Film Rating Tertinggi)
  * *Now Playing* (Sedang Tayang)
* **Search / Pencarian**: Fitur pencarian real-time untuk mencari film spesifik berdasarkan judul.

### ℹ️ Detail Film Komprehensif
Setiap film memiliki halaman detail khusus yang menampilkan:
* **Header Mewah**: Poster *backdrop* besar dengan efek *gradient overlay*, dipadukan dengan *floating card* berisi Judul, Rating, dan Tanggal Rilis.
* **Overview**: Sinopsis lengkap dari film.
* **🎭 Cast & Crew**: Daftar aktor yang bermain di film tersebut beserta nama karakter dan foto profil mereka (bisa di-scroll menyamping).
* **▶️ Trailer**: Menampilkan *thumbnail* trailer resmi dengan kualitas tinggi (langsung memutar video di aplikasi YouTube atau browser jika diklik).
* **💬 User Reviews**: Membaca ulasan asli dari komunitas TMDB tanpa terpotong, lengkap dengan avatar dan rating dari pengguna.
* **📤 Fitur Share**: Bagikan informasi singkat film (Judul, Rating, dan Deskripsi) ke aplikasi lain (WhatsApp, Telegram, dll) hanya dengan satu sentuhan.

### ❤️ Favorit (Offline Database)
* Pengguna dapat menambahkan film ke daftar **Favorite** dengan mengklik ikon hati (❤️) di halaman detail.
* Data favorit disimpan secara lokal menggunakan `SQLite` sehingga dapat diakses bahkan tanpa koneksi internet.

---

## 🛠️ Teknologi & Arsitektur

Proyek ini dibangun menggunakan *best practices* pengembangan Android native:

* **Bahasa Pemrograman**: Java
* **Arsitektur**: Menggunakan arsitektur `Single Activity - Multiple Fragments`.
* **Navigasi**: Menggunakan `Navigation Component` untuk perpindahan antar fragment dan mengatur *Back Stack* dengan rapi.
* **UI & Layouting**: 
  * `ViewBinding` untuk meminimalisir *boilerplate code* `findViewById`.
  * `Material Design 3` (MaterialCardView, BottomNavigationView, FloatingActionButton).
  * *Responsive layouts* menggunakan `LinearLayout`, `FrameLayout`, dan `ConstraintLayout` (di beberapa bagian).
* **Networking**:
  * `Retrofit2` dan `Gson` untuk *HTTP request* ke API TMDB secara asinkron.
* **Image Loading**: 
  * `Glide` untuk mengambil poster, backdrop, dan foto profil aktor dari internet secara optimal dengan efek *CircleCrop* untuk avatar.
* **Database & Storage**:
  * `SQLiteOpenHelper` untuk menyimpan data tabel Favorit dan tabel User.
  * `SharedPreferences` untuk menyimpan status `is_logged_in` pengguna.
* **Asynchronous Processing**:
  * Menggunakan `Executors.newSingleThreadExecutor()` dikombinasikan dengan `Handler(Looper.getMainLooper())` untuk mencegah *UI Blocking* saat melakukan akses jaringan atau operasi database (menghindari ANR).

---

## 🚀 Cara Menjalankan Proyek

1. **Clone repositori ini** (atau buka langsung folder proyek ini di Android Studio).
2. Tunggu proses **Gradle Sync** hingga selesai.
3. Proyek ini sudah menyertakan API Key default (dari akun *developer* tertentu) di dalam kelas `ApiConfig.java`. Namun, jika terjadi masalah *rate limit*, silakan ganti API Key dengan milik Anda sendiri:
   * Buka file: `app/src/main/java/com/example/cinetrack/api/ApiConfig.java`
   * Ubah nilai `API_KEY`:
     ```java
     public static final String API_KEY = "MASUKKAN_API_KEY_TMDB_ANDA_DI_SINI";
     ```
4. Jalankan aplikasi di Emulator atau *Device* fisik Android menggunakan tombol **Run (Shift + F10)**.

---

## 📝 Struktur Folder Penting

* `/api` : Berisi konfigurasi Retrofit (`ApiClient`) dan endpoint TMDB (`ApiService`, `ApiConfig`).
* `/model` : Berisi kelas-kelas *POJO/Data Model* (`Movie`, `Video`, `Review`, `Cast`).
* `/adapter` : Berisi adapter untuk `RecyclerView` (`MovieAdapter`, `ReviewAdapter`, `CastAdapter`).
* `/fragment` : Berisi kode UI dan *Logic* halaman aplikasi (`HomeFragment`, `DetailFragment`, `SearchFragment`, `FavoriteFragment`).
* `/database` : Berisi implementasi SQLite (`DatabaseHelper`, `FavoriteDao`).
* `/activity` : Berisi `MainActivity` (sebagai container Navigation) dan `LoginActivity`/`RegisterActivity`.

---
*Dibuat untuk keperluan tugas akhir / project Android* 🚀
