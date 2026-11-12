# Nangor Blast 💣

Nangor Blast adalah permainan Bomberman berbasis CLI (dengan GUI Swing sebagai bonus)
untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026.
Map kelompok: **MAP TYPE C – Red Mountain**.

Pemain bergerak di map berbentuk grid, menaruh bomb untuk menghancurkan block dan
mengalahkan musuh, lalu mengumpulkan Power-Up agar semakin kuat. Tujuannya mengalahkan
Boss lalu keluar lewat pintu Exit. Di Red Mountain ada tantangan tambahan berupa
Lava Tile yang erupsi secara berkala, jadi pemain harus memperhatikan tanda peringatan
dan menghindar tepat waktu.

## Kebutuhan

- JDK 17 atau lebih baru (disarankan JDK 21)
- `make` (opsional; tanpa make bisa langsung pakai `./gradlew`)
- Koneksi internet saat build pertama kali
- Tidak perlu install Gradle: repo sudah berisi Gradle Wrapper

## Cara Kompilasi & Menjalankan

```bash
make build     # kompilasi            (= ./gradlew build -x test)
make run       # jalankan program     (= ./gradlew run)
make test      # jalankan unit test   (= ./gradlew test)
make jar       # buat fat jar, lalu: java -jar build/libs/nangor-blast-all.jar
make clean     # hapus hasil build
```

Catatan:
- Build pertama memakan waktu 1–3 menit karena Gradle mengunduh dirinya sendiri beserta library yang dibutuhkan. Build berikutnya jauh lebih cepat.
- Di Linux/Mac, kalau muncul `Permission denied`, jalankan `chmod +x gradlew` sekali.
- Windows tanpa make: ganti `./gradlew` dengan `gradlew.bat`.

## Struktur Repository

```
src/main/java/com/nangorblast/   Kode program (Main.java sebagai entry point)
src/main/resources/              Konfigurasi logging
src/test/java/com/nangorblast/   Unit test
config/maps/                     File map (.txt)
doc/                             Dokumen PDF (class diagram, buklet, log activity)
build.gradle, settings.gradle    Konfigurasi Gradle
Makefile                         Jalan pintas perintah build/run/test
```

## Pembagian Tugas

| Anggota | NIM | Fitur |
|---|---|---|
| Farel | 18225054 | F00 Inisialisasi, F08 Score, F09 Game Flow, B04 Local Multiplayer, B05 |
| Syaamil | 18225082 | F04 Block, F06 Power-Up, F07 Map, B01 GUI, B05 |
| Visakha | 18225064 | F01 Player, F02 Bomb, F03 Explosion, B02 Bomb Kick, B05 |
| Melisa | 18225002 | F05.2 Normal Enemy, F05.3 Boss Enemy, B03 Map Maker, B05 |

## Status Fitur

| Kode | Fitur | PIC | Status |
|---|---|---|---|
| F00 | Inisialisasi Permainan | Farel | ⬜ Belum |
| F01 | Player | Visakha | ⬜ Belum |
| F02 | Bomb | Visakha | ⬜ Belum |
| F03 | Explosion | Visakha | ⬜ Belum |
| F04 | Block | Syaamil | ⬜ Belum |
| F05 | Enemy | Melisa | ⬜ Belum |
| F06 | Power-Up | Syaamil | ⬜ Belum |
| F07 | Map (Red Mountain + Lava) | Syaamil | ⬜ Belum |
| F08 | Score | Farel | ⬜ Belum |
| F09 | Game Flow | Farel | ⬜ Belum |
| B01 | GUI (Swing) | Syaamil | ⬜ Belum |
| B02 | Bomb Kick | Visakha | ⬜ Belum |
| B03 | Map Maker | Melisa | ⬜ Belum |
| B04 | Local Multiplayer | Farel | ⬜ Belum |
| B05 | Design Pattern | Semua | ⬜ Belum |

Keterangan: ⬜ Belum · 🟨 Sedang dikerjakan · ✅ Selesai

## Konsep OOP yang Diterapkan (diperbarui seiring pengerjaan)

| Konsep | Contoh di kode |
|---|---|
| Inheritance | Akan diisi |
| Abstract Class / Interface | Akan diisi |
| Polymorphism | Akan diisi |
| Generics | Akan diisi |
| Exceptions | Akan diisi |
| Collections | Akan diisi |
| Concurrency | Akan diisi |

## Design Pattern (minimal 2)

| Pattern | Contoh di kode |
|---|---|
| Akan diisi | Akan diisi |

## SOLID Principles (minimal 3)

| Prinsip | Contoh di kode |
|---|---|
| Akan diisi | Akan diisi |

Panduan kolaborasi (branching, kontrak antar-paket): lihat [CONTRIBUTING.md](CONTRIBUTING.md).