# Mame-port

Port Android untuk *Oriental Legend 2* (set MAME `orleg2`, hardware IGS PGM2).
Ini emulator MAME yang hanya dibangun dengan driver PGM2, bukan penulisan ulang game.
Minimum Android 7.0 (API 24).

**Repo dan APK ini tidak berisi ROM.** Pakai ROM dari salinan yang berhak Anda gunakan,
dan jangan unggah ke repo.

## Mengambil APK
1. Buka tab **Actions**, pilih run **Build APK** yang sukses.
2. Unduh artifact `pgm2port-arm64-v8a` (HP 64-bit) atau `pgm2port-armeabi-v7a` (HP 32-bit).
3. Ekstrak, lalu pasang APK-nya.

## Menjalankan
1. Siapkan `orleg2.zip` (zip yang isinya langsung file `.u*` dan `.igs036`).
2. Buka **PGM2 Port**, tekan **Pilih orleg2.zip**, lalu **Main**.

## Pengaturan (di layar pembuka)
- **Layar:** penuh (gambar 2:1, sama dengan resolusi asli 448x224) atau rasio 4:3.
- **Frameskip:** otomatis (bawaan), tetap 2, atau mati.
- **CPU game:** 100%, 75%, atau 50%. Angka rendah lebih ringan, tetapi game bisa melambat atau tidak stabil.

Pengaturan berlaku saat emulator dijalankan lagi.

Kontrol: tombol sentuh (arah, A-D, COIN, START). Tombol Back menutup emulator.

## Batasan
- APK bertanda tangan debug. Kunci bisa berbeda tiap build, jadi mungkin perlu uninstall
  sebelum memasang versi baru (ROM harus diimpor ulang).
- Performa di perangkat asli belum diuji.

## Lisensi
MAME secara keseluruhan berlisensi GPL-2.0-or-later (<https://github.com/mamedev/mame>);
versi yang dipakai dikunci di `.github/workflows/android.yml`. SDL3 berlisensi zlib.
"MAME" adalah merek dagang; proyek ini tidak berafiliasi dengan tim MAME maupun IGS.
