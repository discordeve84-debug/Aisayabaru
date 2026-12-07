# Catatan Perubahan AI Saya

## v3.7.9
- **Menu Pengaturan (Horoskop & Latar Kedua)**:
  - Menambahkan kartu ungu **Horoskop** tepat setelah *Limit token roleplay hari ini* dan sebelum bagian *Chat biasa (9Router)*.
  - Menyediakan 12 tombol zodiak (Aries hingga Pisces) dalam grid 4 kolom; pilihan zodiak langsung tersimpan ke penyimpanan aplikasi (`SettingsRepository`).
  - Menambahkan tajuk bagian *Chat biasa (9Router)* dan memperbarui latar belakang Pengaturan sesuai desain latar kedua (`drawer_bg`).
- **Menu Home (Non-Scroll, Slider Resolusi Asli, Horoskop & Chip Sejajar)**:
  - Menghapus scroll di Home dengan penyesuaian proporsional rasio 16:9 dan 9:16 agar selalu muat satu layar di berbagai ukuran HP tanpa memotong gambar.
  - Menggunakan 4 gambar slider PNG resolusi asli (`header_1.png`, `header_2.png` 1672x941; `gambar_samping_1.png`, `gambar_samping_2.png` 941x1672) dengan titik indikator yang dapat diketuk, pergantian otomatis (5 dtk banner / 6,5 dtk kartu kanan), jeda saat disentuh, dan nonaktif otomatis saat *reduce motion* aktif.
  - Mengecilkan kartu **Terakhir dibuka** dengan 2 chip *Sebelumnya* sejajar satu baris dan menaruh kartu **Horoskop** (default Leo jika belum dipilih, mengetuknya langsung membuka Pengaturan > Horoskop) di bawahnya dengan 3 persentase harian deterministik (Cinta, Karier, Uang dalam rentang 40–99%).
- **Keamanan & Privasi**: Tidak ada API key maupun password yang ditulis pada kode atau catatan.
