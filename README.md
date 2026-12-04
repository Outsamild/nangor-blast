# Nangor Blast 💣

Nangor Blast adalah permainan Bomberman berbasis Java untuk Tugas Besar IF2010 Pemrograman
Berorientasi Objek 2026. Game bisa dimainkan di **terminal (CLI)** maupun di **jendela GUI (Swing)**,
untuk **satu atau dua pemain**.

**Kelompok [No] – [Nama Kelompok]** · Map: **MAP TYPE C – Red Mountain** · Boss: **Hades**

Pemain bergerak di map berbentuk grid, memasang bomb untuk menghancurkan block dan
mengalahkan musuh, lalu mengumpulkan Power-Up agar semakin kuat. Tujuannya mengalahkan
5 Normal Enemy dan Boss **Hades**, lalu keluar lewat pintu Exit sebelum waktu 5 menit habis.
Di Red Mountain ada Lava Tile yang erupsi secara berkala, jadi pemain harus memperhatikan
tanda peringatan dan menghindar tepat waktu.

## Kebutuhan

- JDK 17 atau lebih baru (disarankan JDK 21)
- `make` (opsional; tanpa make bisa langsung pakai `./gradlew`)
- Koneksi internet saat build pertama kali
- Tidak perlu install Gradle: repo sudah berisi Gradle Wrapper

## Cara Kompilasi & Menjalankan

```bash
make build     # kompilasi                      (= ./gradlew build -x test)
make run       # jalankan versi CLI (terminal)  (= ./gradlew run)
make gui       # jalankan versi GUI (Swing)     (= ./gradlew run --args="--gui")
make test      # jalankan unit test             (= ./gradlew test)
make jar       # buat fat jar
make clean     # hapus hasil build
```

Dari fat jar (juga tersedia di halaman **Releases**):

```bash
java -jar build/libs/nangor-blast-all.jar          # CLI
java -jar build/libs/nangor-blast-all.jar --gui    # GUI
```

Catatan:
- Build pertama memakan waktu 1–3 menit karena Gradle mengunduh dirinya sendiri beserta library yang dibutuhkan.
- Jika tombol tidak terbaca langsung saat `make run`, jalankan lewat fat jar.
- Di Linux/Mac, kalau muncul `Permission denied`, jalankan `chmod +x gradlew` sekali.
- Windows tanpa make: ganti `./gradlew` dengan `gradlew.bat`.

## Cara Bermain

**Menu utama:** `1` Start Game · `2` Multiplayer · `3` How to Play · `4` Exit
(atau panah atas/bawah lalu `Enter`)

### Kontrol

| Aksi | Satu pemain | Player 1 (Multiplayer) | Player 2 (Multiplayer) |
|---|---|---|---|
| Bergerak | `W` `A` `S` `D` / panah | `W` `A` `S` `D` | panah |
| Pasang bomb | `B` | `B` | `L` |
| Pilih Normal / Pumped / Remote | `N` / `E` / `R` | `N` / `E` / `R` | `I` / `O` / `U` |
| Ledakkan Remote Bomb | `Q` | `Q` | `J` |
| Tendang bomb (Bomb Kick) | jalan ke arah bomb | jalan ke arah bomb | jalan ke arah bomb |

`P` atau `Esc`: pause → `P` lanjut · `R` restart · `M` menu utama.
Setelah menang/kalah: `R` main lagi · `M` menu utama.

### Simbol di layar CLI (legenda F07.2)

| Simbol | Arti | Simbol | Arti |
|---|---|---|---|
| `P` / `2` | Player 1 / Player 2 | `#` | Indestructible Block |
| `E` | Normal Enemy | `D` | Destructible Block |
| `B` | Boss Hades | `R` | Reinforced Block (hanya hancur oleh Pumped Bomb) |
| `X` | Pintu keluar | `H` | Lava (warna menunjukkan status: aman, akan erupsi, erupsi) |
| `o` `O` `&` | Normal / Pumped / Remote Bomb | `*` | Ledakan |
| `!` | Area serangan Hades | `+` `f` `s` `r` `h` | Power-Up: Bomb Up, Fire Up, Speed Up, Remote Detonator, Heart |

Versi GUI menampilkan hal yang sama dengan sprite pixel art, kotak arena Hades bergaris
putus-putus, dan HUD berisi nyawa, timer, skor, serta HP Hades.

### Tips melawan Hades

- Hades hanya menyerang saat ada pemain di arenanya (radius 4 tile), dan memilih serangan
  secara acak dari pola yang jangkauannya mengenai posisi pemain.
- Hades hanya bisa dilukai saat **RENTAN**, yaitu 4 detik setelah **Heavy Punch** atau **Spin Attack**.
  Dua serangan itu hanya dipilih bila pemain berada dekat Hades, jadi dekati dia untuk memancingnya.
- Tile bertanda `!` akan diserang 1 detik lagi: menyingkirlah.
- Pumped Bomb memberi 2 damage ke Hades yang rentan.
- Satu Destructible Block di map pasti menyimpan Remote Detonator.

## Struktur Repository

```
src/main/java/com/nangorblast/
  model/
    common/        Position, Direction, BombType, GameConstants, interface bersama
    block/         Block, IndestructibleBlock, DestructibleBlock, ReinforcedBlock
    map/           GameMap, MapLoader, LavaTile, LavaState
    powerup/       PowerUp, PowerUpType, PowerUpSpawner, PowerUpReceiver
    player/        Player, PlayerController, RespawnLocator
    bomb/          Bomb (Normal/Pumped/Remote), BombManager, BombFactory
    explosion/     Explosion, ExplosionManager, BlastPropagator
    enemy/         Enemy, PatrolEnemy, ChaseEnemy, Boss, Hades, AttackPattern (+4 serangan), EnemyManager
    combat/, event/  Arena, EventBus, GameEvent
    game/          Game, GameState, ScoreBoard, MapValidator
  view/
    GameView, MainMenu, CliView          tampilan terminal (Lanterna)
    gui/                                 tampilan GUI (Swing):
      SwingView, ScaledPanel, MenuPanel, HowToPanel, GamePanel, HudPainter,
      Ui, SpriteSheet, PixelText
  controller/
    GameLoop                             thread game loop
    GameInput                            logika tombol, dipakai CLI dan GUI
    InputHandler                         thread input CLI (Lanterna -> GameInput)
    command/                             KeyBindings, PlayerCommand (Command pattern)
  Main.java                              entry point (CLI, atau GUI dengan --gui)
src/main/resources/
  assets/                                sprite pixel art GUI
  fonts/                                 Pixelify Sans & Atkinson Hyperlegible (lisensi OFL)
src/test/java/com/nangorblast/           unit test (struktur package sama dengan main)
config/maps/                             file map (.txt)
doc/                                     buklet, log activity, class diagram, design pattern
```

Proyek menggunakan arsitektur **MVC**: model tidak tahu apa pun tentang tampilan, sehingga CLI
dan GUI memakai logika game yang sama persis. Keduanya mengimplementasikan `GameView`
dan meneruskan tombol ke `GameInput` yang sama.

## Pembagian Tugas

| Anggota | NIM | Fitur |
|---|---|---|
| Farel | 18225054 | F00 Inisialisasi, F08 Score, F09 Game Flow (CLI), B04 Local Multiplayer, B05 |
| Syaamil Abdurrahman | 18225082 | F04 Block, F06 Power-Up, F07 Map, B01 GUI, B05; setup repo & review PR |
| Visakha | 18225064 | F01 Player, F02 Bomb, F03 Explosion, B02 Bomb Kick, B05 |
| Melisa | 18225002 | F05.2 Normal Enemy, F05.3 Boss Hades, B05 |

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
| B01 | GUI (Swing) | Syaamil | ✅ Selesai |
| B02 | Bomb Kick | Visakha | ✅ Selesai |
| B04 | Local Multiplayer (co-op) | Farel | ✅ Selesai |
| B05 | Design Pattern | Semua | ✅ Selesai (lihat tabel di bawah) |

Bonus B03 (Map Maker) tidak diimplementasikan.

## Konsep OOP yang Diterapkan

| Konsep | Contoh di kode |
|---|---|
| Inheritance | `IndestructibleBlock`/`DestructibleBlock`/`ReinforcedBlock extends Block`; `NormalBomb`/`PumpedBomb`/`RemoteBomb extends Bomb`; `PatrolEnemy`/`ChaseEnemy extends NormalEnemy extends Enemy`; `Hades extends Boss`; `MenuPanel`/`GamePanel`/`HowToPanel extends ScaledPanel` |
| Abstract Class / Interface | `Block`, `Bomb`, `Enemy`, `NormalEnemy`, `Boss`, `ScaledPanel` (abstract); `PowerUpReceiver`, `AttackPattern`, `EnemyContext`, `Damageable`, `GameView`, `PlayerCommand` (interface) |
| Polymorphism | `Block.canBeDestroyedBy()`, `PowerUpType.applyTo()`, `Enemy.update()`, `AttackPattern.computeArea()`, `GameView.render()` (CLI vs GUI) |
| Generics | `Map<Position, Block>`, `Map<Position, PowerUp>`, `List<Enemy>`, `List<KeyBindings>`, `Optional<PowerUp>`, `EventBus<GameEvent>` |
| Exceptions | `InvalidMapException` (map tidak valid); `BombCapacityExceededException`, `InvalidBombPlacementException`, `RemoteDetonatorLockedException`, `NoActiveRemoteBombException` (aksi bomb yang ditolak) |
| Collections | `HashMap`, `ArrayList`, `CopyOnWriteArrayList` (daftar musuh dan pemain yang dibaca banyak thread), `List.of`/`List.copyOf` (immutable) |
| Concurrency | Thread `game-loop` dan thread input (CLI) atau Event Dispatch Thread Swing (GUI) berjalan bersamaan; method `synchronized` di `Game`, `PlayerController`, `BombManager`, `Player`, `LavaTile`; GUI menggambar di dalam `synchronized (game)` dan memakai `SwingUtilities.invokeLater` |

## Design Pattern

| Pattern | Contoh di kode |
|---|---|
| Template Method | `Block.hitBy()`; `NormalEnemy.update()` (Patrol/Chase mengisi `chooseNextStep()`); `ScaledPanel.paintComponent()` (panel GUI mengisi `paintLogical()`) |
| Strategy | `AttackPattern` + `HeavyPunch`, `SpinAttack`, `BeamAttack`, `GroundSlam`; Hades memilih salah satu tanpa tahu detailnya |
| State | `LavaState` (DORMANT → WARNING → ERUPTING), `Boss.AttackState`, `ChaseEnemy.ChaseMode`, `GameState` |
| Factory | `BombFactory` (bomb sesuai jenis), `EnemyManager.spawnEnemies()` (3 Patrol + 2 Chase + Hades dari map) |
| Observer | `EventBus` + `GameEvent`: skor bertambah saat `EnemyDefeated` tanpa Explosion memanggil ScoreBoard |
| Command | `KeyBindings` memetakan tombol ke objek `PlayerCommand`; tiap pemain punya pemetaan sendiri |
| Facade | `Game`: view dan controller cukup bicara dengan satu objek |
| Typesafe Enum | `BombType`, `TerrainType`, `LavaState`, `PowerUpType` (dengan perilaku per konstanta) |

Diagram tiap pattern ada di `doc/Design_Pattern_Nangor_Blast.drawio`.

## SOLID Principles

| Prinsip | Contoh di kode |
|---|---|
| Single Responsibility | `MapLoader` hanya membaca file, `GameMap` hanya menyimpan papan, `HudPainter` hanya menggambar HUD, `GameInput` hanya menerjemahkan tombol |
| Open/Closed | Serangan boss baru cukup kelas baru `implements AttackPattern`; tampilan baru cukup kelas baru `implements GameView` |
| Liskov Substitution | Semua jenis block/bomb/enemy dipakai lewat tipe induknya; `CliView` dan `SwingView` saling bisa menggantikan di `GameLoop` |
| Interface Segregation | `PowerUpReceiver` hanya 5 method efek power-up, `EnemyContext` hanya method yang dibutuhkan musuh |
| Dependency Inversion | Power-up bergantung pada `PowerUpReceiver`, bukan `Player`; musuh pada `EnemyContext`; `GameLoop` pada `GameView`, bukan CLI atau Swing |

## Dokumen

- **Buklet** (A5) dan **Log Activity**: folder `doc/` dan lampiran di halaman **Releases** (`v1.0`).
- Class diagram: `doc/` (PlantUML dan gambar).

## Kredit

- Sprite pixel art dan tata letak GUI mengacu pada repository referensi GUI dari spesifikasi tugas besar.
- Font: [Pixelify Sans](https://fonts.google.com/specimen/Pixelify+Sans) dan
  [Atkinson Hyperlegible](https://fonts.google.com/specimen/Atkinson+Hyperlegible), lisensi SIL Open Font License (`src/main/resources/fonts/OFL-*.txt`).
- Library: [Lanterna](https://github.com/mabe02/lanterna) (CLI), JUnit 5 (test).

Panduan kolaborasi (branching, kontrak antar-paket): lihat [CONTRIBUTING.md](CONTRIBUTING.md).
