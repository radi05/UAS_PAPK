# Dokumen Requirements

## Pendahuluan

Aplikasi Pengingat Kegiatan Harian adalah aplikasi Android yang membantu pengguna mencatat dan mendapatkan pengingat untuk aktivitas harian mereka. Aplikasi ini menyediakan antarmuka sederhana untuk mengelola kegiatan dengan notifikasi tepat waktu.

## Glosarium

- **Sistem**: Aplikasi Pengingat Kegiatan Harian
- **Pengguna**: Orang yang menggunakan aplikasi untuk mencatat dan mendapatkan pengingat kegiatan
- **Kegiatan**: Item aktivitas yang dicatat oleh pengguna dengan deskripsi, tanggal, dan waktu
- **Notifikasi**: Peringatan sistem Android yang ditampilkan kepada pengguna
- **Pengingat**: Notifikasi yang dijadwalkan untuk kegiatan tertentu

## Requirements

### Requirement 1: Manajemen Kegiatan

**User Story:** Sebagai pengguna, saya ingin menambahkan kegiatan baru dengan deskripsi, tanggal, dan waktu, sehingga saya dapat melacak aktivitas harian saya.

#### Acceptance Criteria

1. WHEN pengguna memasukkan deskripsi kegiatan yang valid (tidak kosong), tanggal, dan waktu, THEN THE Sistem SHALL menyimpan kegiatan tersebut ke database lokal
2. WHEN pengguna mencoba menambahkan kegiatan dengan deskripsi kosong, THEN THE Sistem SHALL menolak input dan menampilkan pesan error
3. WHEN pengguna memilih tanggal dan waktu, THEN THE Sistem SHALL memvalidasi bahwa tanggal dan waktu tersebut tidak di masa lampau
4. WHEN kegiatan berhasil ditambahkan, THEN THE Sistem SHALL menampilkan kegiatan tersebut dalam daftar kegiatan
5. WHEN pengguna menambahkan kegiatan, THEN THE Sistem SHALL menghasilkan ID unik untuk setiap kegiatan

### Requirement 2: Tampilan Daftar Kegiatan

**User Story:** Sebagai pengguna, saya ingin melihat semua kegiatan yang telah saya buat, sehingga saya dapat meninjau jadwal harian saya.

#### Acceptance Criteria

1. WHEN pengguna membuka aplikasi, THEN THE Sistem SHALL menampilkan daftar semua kegiatan yang tersimpan
2. WHEN menampilkan kegiatan, THEN THE Sistem SHALL menampilkan deskripsi, tanggal, dan waktu untuk setiap kegiatan
3. WHEN daftar kegiatan kosong, THEN THE Sistem SHALL menampilkan pesan yang menunjukkan tidak ada kegiatan
4. WHEN kegiatan ditampilkan, THEN THE Sistem SHALL mengurutkan kegiatan berdasarkan tanggal dan waktu (terlama ke terbaru)

### Requirement 3: Penghapusan Kegiatan

**User Story:** Sebagai pengguna, saya ingin menghapus kegiatan yang sudah tidak relevan, sehingga daftar kegiatan saya tetap terorganisir.

#### Acceptance Criteria

1. WHEN pengguna memilih kegiatan dan melakukan aksi hapus, THEN THE Sistem SHALL menghapus kegiatan dari database lokal
2. WHEN kegiatan dihapus, THEN THE Sistem SHALL membatalkan notifikasi yang terjadwal untuk kegiatan tersebut
3. WHEN kegiatan dihapus, THEN THE Sistem SHALL memperbarui tampilan daftar kegiatan secara otomatis

### Requirement 4: Sistem Notifikasi

**User Story:** Sebagai pengguna, saya ingin menerima notifikasi pada waktu yang telah ditentukan, sehingga saya tidak melewatkan kegiatan penting.

#### Acceptance Criteria

1. WHEN kegiatan dibuat dengan tanggal dan waktu tertentu, THEN THE Sistem SHALL menjadwalkan notifikasi untuk waktu tersebut
2. WHEN waktu yang dijadwalkan tiba, THEN THE Sistem SHALL menampilkan notifikasi Android dengan deskripsi kegiatan
3. WHEN notifikasi ditampilkan, THEN THE Sistem SHALL menyertakan judul "Pengingat Kegiatan" dan deskripsi kegiatan
4. WHEN pengguna mengetuk notifikasi, THEN THE Sistem SHALL membuka aplikasi dan menampilkan detail kegiatan
5. WHEN aplikasi ditutup atau perangkat di-restart, THEN THE Sistem SHALL mempertahankan jadwal notifikasi yang telah dibuat

### Requirement 5: Persistensi Data

**User Story:** Sebagai pengguna, saya ingin data kegiatan saya tersimpan secara permanen, sehingga data tidak hilang ketika aplikasi ditutup.

#### Acceptance Criteria

1. WHEN kegiatan dibuat, THEN THE Sistem SHALL menyimpan data ke database lokal SQLite
2. WHEN aplikasi ditutup dan dibuka kembali, THEN THE Sistem SHALL memuat semua kegiatan yang tersimpan dari database
3. WHEN terjadi error saat menyimpan data, THEN THE Sistem SHALL menampilkan pesan error kepada pengguna
4. FOR ALL operasi database, THE Sistem SHALL memastikan integritas data dengan menggunakan transaksi

### Requirement 6: Validasi Input

**User Story:** Sebagai pengguna, saya ingin mendapatkan feedback yang jelas ketika input saya tidak valid, sehingga saya tahu cara memperbaikinya.

#### Acceptance Criteria

1. WHEN pengguna memasukkan deskripsi yang hanya berisi spasi, THEN THE Sistem SHALL menolak input dan menampilkan pesan "Deskripsi tidak boleh kosong"
2. WHEN pengguna memilih tanggal dan waktu di masa lampau, THEN THE Sistem SHALL menampilkan pesan "Tanggal dan waktu harus di masa depan"
3. WHEN pengguna memasukkan deskripsi lebih dari 200 karakter, THEN THE Sistem SHALL menampilkan pesan "Deskripsi maksimal 200 karakter"
4. WHEN validasi gagal, THEN THE Sistem SHALL mempertahankan input pengguna di form (tidak menghapus)

### Requirement 7: Antarmuka Pengguna

**User Story:** Sebagai pengguna, saya ingin antarmuka yang intuitif dan mudah digunakan, sehingga saya dapat dengan cepat menambahkan dan mengelola kegiatan.

#### Acceptance Criteria

1. WHEN pengguna membuka aplikasi, THEN THE Sistem SHALL menampilkan tombol floating action button untuk menambah kegiatan baru
2. WHEN pengguna mengetuk tombol tambah, THEN THE Sistem SHALL menampilkan form input dengan field deskripsi, tanggal, dan waktu
3. WHEN pengguna mengisi form, THEN THE Sistem SHALL menyediakan date picker untuk memilih tanggal dan time picker untuk memilih waktu
4. WHEN form ditampilkan, THEN THE Sistem SHALL menampilkan tombol "Simpan" dan "Batal"
5. WHEN pengguna mengetuk "Batal", THEN THE Sistem SHALL menutup form tanpa menyimpan data

### Requirement 8: Izin Sistem Android

**User Story:** Sebagai sistem, saya perlu meminta izin yang diperlukan dari pengguna, sehingga aplikasi dapat berfungsi dengan baik di Android.

#### Acceptance Criteria

1. WHEN aplikasi pertama kali dijalankan, THEN THE Sistem SHALL meminta izin POST_NOTIFICATIONS untuk Android 13 ke atas
2. WHEN pengguna menolak izin notifikasi, THEN THE Sistem SHALL tetap mengizinkan pengguna menambahkan kegiatan tetapi menampilkan peringatan bahwa notifikasi tidak akan berfungsi
3. WHEN aplikasi memerlukan izin SCHEDULE_EXACT_ALARM, THEN THE Sistem SHALL meminta izin tersebut untuk Android 12 ke atas
4. WHEN izin diberikan, THEN THE Sistem SHALL mengaktifkan fitur notifikasi sepenuhnya

## Fitur Opsional (Untuk Pengembangan Masa Depan)

Fitur-fitur berikut dapat diimplementasikan di versi mendatang:

1. **Pengingat Berulang**: Kemampuan untuk mengatur kegiatan yang berulang (harian, mingguan, bulanan)
2. **Tampilan Kalender**: Visualisasi kegiatan dalam format kalender
3. **Suara Notifikasi Custom**: Kemampuan untuk memilih suara notifikasi khusus untuk setiap kegiatan
