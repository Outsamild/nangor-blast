# Panduan Kolaborasi Tim

## 1. Alur Git (branching)

```
main        ← hanya hasil yang sudah stabil (rilis Milestone)
 └─ develop ← tempat semua fitur digabung & dites bersama
     ├─ feature/F07-map
     ├─ feature/F01-player
     └─ ...
```

1. Jangan pernah push langsung ke `main` atau `develop`.
2. Mulai kerja: `git checkout develop && git pull && git checkout -b feature/F0X-nama`
3. Commit kecil dan sering, format pesan: `feat(F07): tambah mekanisme lava.`,
   `fix(F04): block hancur dua kali`, `test(F06): cap power-up`, `docs: update README`.
4. Selesai: push branch → buka **Pull Request ke `develop`** → minimal 1 anggota lain
   review → merge. Pastikan `make test` lulus sebelum minta review.
5. Sebelum lanjut kerja tiap hari: `git pull origin develop` lalu `git merge develop`
   ke branch kamu supaya konflik kecil-kecil.

## 2. Aturan Kode

- Package dasar `com.nangorblast`, memakai struktur **MVC**:
    - `model/` → logika & data game. Satu fitur = satu sub-package (misal `com.nangorblast.model.map`)
    - `view/` → tampilan (CLI sekarang, GUI nanti)
    - `controller/` → input keyboard & game loop
- Kelas di `model/` **dilarang** memakai `System.out.println` atau membaca input. Semua tampilan lewat `view/`.
- Logging pakai SLF4J (`LoggerFactory.getLogger(...)`), jangan `System.out.println`
  untuk debug. Beri nama thread yang jelas, misal `new Thread(task, "enemy-loop")`.
- Angka dari spesifikasi (durasi, batas maksimum, peluang, ukuran map) dikumpulkan
  di satu kelas konstanta. Jangan ada *magic number* di tengah kode.
- Atribut kelas `private`; akses lewat method. Hindari kelas yang mengerjakan
  terlalu banyak hal sekaligus.
- Setiap kelas baru yang punya logika → tambahkan unit test di `src/test`.
- Sebelum push dan sebelum minta review: `make test` harus lulus.

## 3. Kontrak Antar-Paket

Kontrak adalah "kesepakatan cara bicara" antar-paket: nama kelas/interface/method
yang dipakai paket lain. Setelah disepakati, **jangan diubah sepihak** — diskusikan
di grup dulu, baru PR.

### Hal yang harus disepakati

| No | Topik | Melibatkan | Keputusan |
|---|---|---|---|
| 1 | Sistem koordinat: mulai dari 0 atau 1? `x` = kolom atau baris? | Semua | Belum disepakati |
| 2 | Representasi arah gerak (atas/bawah/kiri/kanan) | Semua | Belum disepakati |
| 3 | Nama jenis bomb (Normal, Pumped, Remote) | Syaamil dan Visakha | Belum disepakati |
| 4 | Cara Explosion menanyakan ke Map: ledakan boleh lewat, terhalang, atau block hancur? | Syaamil dan Visakha | Belum disepakati |
| 5 | Cara cek suatu tile bisa diinjak (untuk Player & Enemy) | Syaamil, Visakha, dan Melisa | Belum disepakati |
| 6 | Cara Player mengambil Power-Up dan bagaimana efeknya diterapkan | Syaamil dan Visakha | Belum disepakati |
| 7 | Cara Player tahu dirinya terkena Lava (dan tidak kena damage dobel) | Syaamil dan Visakha | Belum disepakati |
| 8 | Cara game loop menjalankan mekanisme Lava, termasuk saat pause | Farel dan Syaamil | Belum disepakati |
| 9 | Cara restart mengembalikan map ke kondisi awal | Farel dan Syaamil | Belum disepakati |
| 10 | Cara validasi map dipakai Inisialisasi dan Map Maker | Farel, Syaamil, dan Melisa | Belum disepakati |


## 4. Pertanyaan Terbuka untuk Asistensi 1 (≤ 16 Nov)

1. Apakah lava harus erupting secara bersamaan? atau boleh berbeda-beda
2. Apakah remote detonator boleh langsung diletakkan di map, untuk memastikan player memperoleh remote detonator
(Bisa ditambahkan di sini ya)
