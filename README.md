# Nangor Blast 💣

Nangor Blast adalah permainan Bomberman berbasis CLI (dengan GUI Swing sebagai bonus)
untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026.
Map kelompok: **MAP TYPE C – Red Mountain**.

Pemain bergerak di map berbentuk grid. Ia menaruh bomb untuk menghancurkan block dan
mengalahkan musuh, lalu mengumpulkan Power-Up agar semakin kuat. Tujuannya mengalahkan
5 Normal Enemy dan Boss **Hades**, lalu keluar lewat pintu Exit sebelum waktu 5 menit habis.
Di Red Mountain ada tantangan tambahan berupa Lava Tile yang erupsi secara berkala, jadi
pemain harus memperhatikan tanda peringatan dan menghindar tepat waktu.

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
- Jika tombol tidak terbaca langsung saat `make run`, jalankan lewat fat jar: `make jar` lalu `java -jar build/libs/nangor-blast-all.jar`.
- Di Linux/Mac, kalau muncul `Permission denied`, jalankan `chmod +x gradlew` sekali.
- Windows tanpa make: ganti `./gradlew` dengan `gradlew.bat`.

## Cara Bermain

**Menu utama:** `1` Start Game · `2` How to Play · `3` Exit

| Tombol | Aksi |
|---|---|
| `W` `A` `S` `D` / panah | Bergerak |
| `B` | Pasang bomb |
| `N` / `E` / `R` | Pilih Normal / Pumped / Remote Bomb |
| `Q` | Ledakkan semua Remote Bomb (setelah punya Remote Detonator) |
| `P` | Pause → `P` lanjut · `R` restart · `M` menu utama |

**Simbol di layar (legenda F07.2)**

| Simbol | Arti | Simbol | Arti |
|---|---|---|---|
| `P` | Player | `#` | Indestructible Block |
| `E` | Normal Enemy | `D` | Destructible Block |
| `B` | Boss Hades | `R` | Reinforced Block (hanya hancur oleh Pumped Bomb) |
| `X` | Pintu keluar | `H` | Lava: merah gelap aman, kuning akan erupsi, merah terang berbahaya |
| `o` `O` `&` | Normal / Pumped / Remote Bomb | `*` | Ledakan |
| `!` | Area serangan Hades (kuning = peringatan, merah = aktif) | `+` `f` `s` `r` `h` | Power-Up: Bomb Up, Fire Up, Speed Up, Remote Detonator, Heart |

**Tips:** Hades hanya bisa dilukai saat **RENTAN**, yaitu 4 detik setelah Heavy Punch atau
Spin Attack. Satu Destructible Block di map pasti menyimpan Remote Detonator.

## Struktur Repository

```
src/main/java/com/nangorblast/
  model/
    common/                     Position, Direction, BombType, GameConstants, interface bersama
    block/                      Block, IndestructibleBlock, DestructibleBlock, ReinforcedBlock
    map/                        GameMap, MapLoader, LavaTile, LavaState, MapMaker
    powerup/                    PowerUp, PowerUpType, PowerUpSpawner, PowerUpReceiver
    player/                     Player, PlayerController, RespawnLocator
    bomb/                       Bomb (Normal/Pumped/Remote), BombManager, BombFactory
    explosion/                  Explosion, ExplosionManager, BlastPropagator
    enemy/                      Enemy, PatrolEnemy, ChaseEnemy, Boss, Hades, AttackPattern, EnemyManager
    combat/, event/             Arena, EventBus, GameEvent
    game/                       Game, GameState, ScoreBoard, MapValidator
  view/                         GameView (interface), CliView, MainMenu; GUI Swing (B01)
  controller/                   GameLoop, InputHandler, command/ (KeyBindings, PlayerCommand)
  Main.java                     Entry point
src/main/resources/             Konfigurasi logging
src/test/java/com/nangorblast/  Unit test (struktur package sama dengan main)
config/maps/                    File map (.txt)
doc/                            Dokumen PDF (class diagram, buklet, log activity)
build.gradle, settings.gradle   Konfigurasi Gradle
Makefile                        Jalan pintas perintah build/run/test
```
Proyek menggunakan arsitektur MVC agar tampilan CLI dapat diganti GUI tanpa mengubah logika game.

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
| F00 | Inisialisasi Permainan | Farel | ✅ Selesai |
| F01 | Player | Visakha | ✅ Selesai |
| F02 | Bomb | Visakha | ✅ Selesai |
| F03 | Explosion | Visakha | ✅ Selesai |
| F04 | Block | Syaamil | ✅ Selesai |
| F05 | Enemy (Patrol, Chase, Hades) | Melisa | ✅ Selesai |
| F06 | Power-Up | Syaamil | ✅ Selesai |
| F07 | Map (Red Mountain + Lava) | Syaamil | ✅ Selesai |
| F08 | Score | Farel | ✅ Selesai |
| F09 | Game Flow | Farel | ✅ Selesai |
| B01 | GUI (Swing) | Syaamil | 🟨 Sedang dikerjakan |
| B02 | Bomb Kick | Visakha | ✅ Selesai |
| B03 | Map Maker | Melisa | 🟨 Validasi, simpan & muat selesai; tampilan belum |
| B04 | Local Multiplayer | Farel | ✅ Selesai |
| B05 | Design Pattern | Semua | 🟨 Sedang dikerjakan |

Keterangan: ⬜ Belum · 🟨 Sedang dikerjakan · ✅ Selesai

## Konsep OOP yang Diterapkan

| Konsep | Contoh di kode |
|---|---|
| Inheritance | `IndestructibleBlock`/`DestructibleBlock`/`ReinforcedBlock extends Block`; `NormalBomb`/`PumpedBomb`/`RemoteBomb extends Bomb`; `PatrolEnemy`/`ChaseEnemy extends NormalEnemy extends Enemy`; `Hades extends Boss` |
| Abstract Class / Interface | `Block`, `Bomb`, `Enemy`, `NormalEnemy`, `Boss` (abstract); `PowerUpReceiver`, `AttackPattern`, `EnemyContext`, `Damageable`, `Updatable`, `GameView` (interface) |
| Polymorphism | `Block.canBeDestroyedBy()`, `PowerUpType.applyTo()` (tiap konstanta punya efek sendiri), `Enemy.update()` (Patrol vs Chase vs Hades), `AttackPattern.computeArea()` |
| Generics | `Map<Position, Block>`, `Map<Position, PowerUp>`, `List<Enemy>`, `Optional<PowerUp>`, `EventBus<GameEvent>` |
| Exceptions | `InvalidMapException` (map tidak valid); `BombCapacityExceededException`, `InvalidBombPlacementException`, `RemoteDetonatorLockedException`, `NoActiveRemoteBombException` (aksi bomb yang ditolak) |
| Collections | `HashMap`, `ArrayList`, `CopyOnWriteArrayList` (daftar musuh yang dibaca banyak thread), `List.of`/`List.copyOf` (immutable) |
| Concurrency | Thread game loop dan thread input berjalan bersamaan; method `synchronized` di `Game`, `PlayerController`, `BombManager`, `Player`, `LavaTile` mencegah race condition |

## Design Pattern

| Pattern | Contoh di kode |
|---|---|
| Template Method | `Block.hitBy()` (langkah `canBeDestroyedBy` diisi kelas anak); `NormalEnemy.update()` mengatur kapan melangkah, `chooseNextStep()` diisi Patrol/Chase |
| Strategy | `AttackPattern` + `HeavyPunch`, `SpinAttack`, `BeamAttack`, `GroundSlam`; Hades memilih salah satu tanpa tahu detailnya |
| State | `LavaState` (DORMANT → WARNING → ERUPTING), `Boss.AttackState` (menunggu → peringatan → menyerang → cooldown), `GameState` |
| Typesafe Enum | `BombType`, `TerrainType`, `LavaState`, `PowerUpType` (dengan perilaku per konstanta) |
| Factory | `BombFactory` (membuat bomb sesuai jenis), `EnemyManager.spawnEnemies()` (3 Patrol + 2 Chase + Hades dari map) |
| Observer | `EventBus` + `GameEvent`: skor bertambah saat `EnemyDefeated` tanpa Explosion memanggil ScoreBoard |
| Command | `KeyBindings` memetakan tombol ke objek `PlayerCommand` (gerak, pasang bomb, pilih bomb, detonate) |
| Dependency Injection | `PowerUpSpawner(Random)` dan `MapLoader.load(Path, Random)` menerima `Random` dari luar agar bisa diuji |

## SOLID Principles

| Prinsip | Contoh di kode |
|---|---|
| Single Responsibility | `MapLoader` hanya membaca file, `GameMap` hanya menyimpan papan, `PowerUpSpawner` hanya menentukan kemunculan power-up |
| Open/Closed | Serangan boss baru cukup kelas baru `implements AttackPattern`; jenis block baru cukup kelas anak `Block` baru |
| Liskov Substitution | Semua jenis block/bomb/enemy dipakai lewat tipe induknya tanpa perlu tahu jenis aslinya |
| Interface Segregation | `PowerUpReceiver` hanya berisi 5 method efek power-up, `EnemyContext` hanya 3 method yang dibutuhkan musuh |
| Dependency Inversion | Power-up bergantung pada `PowerUpReceiver`, bukan kelas `Player`; musuh bergantung pada `EnemyContext`, bukan `BombManager`/`Player` |

Panduan kolaborasi (branching, kontrak antar-paket): lihat [CONTRIBUTING.md](CONTRIBUTING.md).
