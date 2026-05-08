# 🧟 Dead Wave — 2D LibGDX Survival Game

A wave-based top-down 2D survival game built with **LibGDX 1.12** and pure Java.
No external assets required — everything is rendered with ShapeRenderer and BitmapFont.

---

## 📁 Project Structure

```
survival-game/
├── core/
│   └── src/main/java/com/survival/
│       ├── SurvivalGame.java          ← LibGDX Application entry point
│       ├── Constants.java             ← All tunable game constants
│       ├── screens/
│       │   ├── MenuScreen.java        ← Main menu with animated background
│       │   └── GameScreen.java        ← Core game loop, camera, rendering
│       ├── entities/
│       │   ├── Player.java            ← WASD movement, shooting, health/ammo
│       │   ├── Zombie.java            ← Normal / Fast / Tank zombie types
│       │   ├── Boss.java              ← Boss with phases, ranged attack, enrage
│       │   └── Bullet.java            ← Player & enemy projectiles
│       ├── managers/
│       │   ├── WaveManager.java       ← Wave scheduling, zombie/boss spawning
│       │   └── ItemManager.java       ← Item drop and collection
│       ├── items/
│       │   └── Item.java              ← Health Pack / Ammo Box / Boosts
│       ├── map/
│       │   └── GameMap.java           ← Procedural tile map (floor/wall/water/grass)
│       └── ui/
│           └── HUD.java               ← Health bar, ammo, wave counter, announcements
└── desktop/
    └── src/main/java/com/survival/desktop/
        └── DesktopLauncher.java       ← LWJGL3 desktop launcher
```

---

## 🎮 Gameplay

| Feature | Details |
|---|---|
| **Movement** | WASD or Arrow Keys |
| **Shoot** | Left Mouse Button (aim with cursor) |
| **Pause** | ESC |
| **Waves** | 20 waves total, difficulty ramps up each wave |
| **Boss** | Every 5th wave spawns a boss (enrages at 50% HP) |
| **Victory** | Survive all 20 waves |

### Zombie Types
| Type | Colour | Speed | HP | Notes |
|---|---|---|---|---|
| Normal | Green | Slow | 50 | Default |
| Fast | Orange | Fast | 30 | Unlocks wave 2+ |
| Tank | Purple | Very slow | 200 | Unlocks wave 3+ |

### Items (dropped by killed zombies, 35% chance)
| Item | Effect |
|---|---|
| ❤️ Health Pack | +30 HP |
| 🟡 Ammo Box | +30 ammo |
| 🔵 Speed Boost | +10 ammo (stub — extend for timed buffs) |
| 🟠 Damage Boost | +5 ammo (stub — extend for timed damage buffs) |

Boss drops: guaranteed 5 items on death.

---

## 🛠️ Build & Run

### Prerequisites
- **Java 8+** (JDK)
- **Gradle 7.5** (wrapper included)

### Run from terminal
```bash
cd survival-game
./gradlew desktop:run
```

### Build fat JAR
```bash
./gradlew desktop:jar
java -jar desktop/build/libs/SurvivalGame.jar
```

### Import into IntelliJ IDEA
1. File → Open → select the `survival-game/` folder
2. IntelliJ detects Gradle automatically
3. Run `DesktopLauncher.main()`

---

## 🔧 Extending the Game

### Add a new zombie type
1. Add a value to `Zombie.Type` enum
2. Add a `case` block in `Zombie` constructor for stats
3. Add rendering in `Zombie.render()`
4. Add probability weight in `WaveManager.pickZombieType()`

### Add a new item
1. Add a value to `Item.Type` enum
2. Add rendering in `Item.render()`
3. Add effect in `Item.apply()`
4. Adjust drop weights in `ItemManager.spawnDrop()`

### Tune difficulty
All values are in `Constants.java`. Key knobs:
- `WAVE_DELAY` — pause between waves
- `BOSS_WAVE_INTERVAL` — how often bosses appear
- `ZOMBIE_SPEED`, `ZOMBIE_HEALTH`, `ZOMBIE_DAMAGE`
- `PLAYER_SPEED`, `PLAYER_MAX_HEALTH`, `SHOOT_COOLDOWN`

### Add textures/sprites
1. Add PNG assets to `core/assets/`
2. Load them via `AssetManager` or directly in each entity class
3. Replace `ShapeRenderer` calls with `SpriteBatch.draw(TextureRegion, ...)`

---

## 📐 Architecture Overview

```
GameScreen (update loop)
    ├── Player.update()           ← input, movement, wall collision
    ├── Zombie.update()           ← AI pathfinding toward player
    ├── Boss.update()             ← AI + phase system + ranged shoot
    ├── Bullet.update()           ← move, range check, hit test
    ├── ItemManager.update()      ← proximity pickup, despawn
    └── WaveManager.update()      ← spawn scheduler, wave transitions

GameScreen (render loop)
    ├── GameMap.render()          ← tile culling, colour-coded tiles
    ├── ItemManager.render()      ← bobbing item sprites
    ├── Zombie.render()           ├── Boss.render()  ← ShapeRenderer entities
    ├── Bullet.render()
    ├── Player.render()
    └── HUD.render()              ← separate HUD camera, UI overlay
```

---

## 📜 License
MIT — free to use, modify, and extend.
