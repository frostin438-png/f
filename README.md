# Fog is Coming — Fabric 1.20.1 Mod

> *Every three days, the fog rolls in. Every two days, it grows deadlier.*

---

## Overview

**Fog is Coming** is a survival-horror atmosphere mod for Minecraft Fabric 1.20.1.
A dangerous fog descends on the world every **3 in-game days**, showing a countdown timer
before it arrives. Once active, the fog becomes progressively deadlier every **2 in-game days**.

---

## Features

### Fog Cycle
| Phase | What happens |
|-------|-------------|
| Waiting | Timer counts down in the top-center HUD |
| Warning (last 60 s) | "Fog is Coming…" title flashes on screen |
| Fog active | Visual fog + danger effects begin |
| Level-up | Every 2 days inside fog, the level increases |

### Danger Levels
| Level | Effects |
|-------|---------|
| 1 | Hunger drain · Weak blindness |
| 2 | + Slowness · Damage every 10 s |
| 3 | + Strong blindness · Weakness · Skeleton spawns |
| 4+ | + Wither · Phantom spawns · Heavy damage outside light |

### Protection
A player is **safe** if any of the following is true:
- Block-light level ≥ 7 at their position
- A torch, campfire, lantern, glowstone, etc. within **10 blocks**
- Standing under a solid roof (configurable)

### HUD
```
┌──────────────────────┐
│   Fog is Coming...   │   ← approaching
│       00:45:12       │
└──────────────────────┘

┌──────────────────────┐
│   ☁ Fog Level 2      │   ← active
│  Remaining: 01:20:05 │
└──────────────────────┘
```

### Admin Commands (OP level 2)
| Command | Effect |
|---------|--------|
| `/fog status` | Print current fog state |
| `/fog start` | Force-start a fog wave now |
| `/fog stop` | Clear the active fog wave |
| `/fog reset` | Reset the entire fog cycle |

---

## Configuration

`config/fogiscoming.properties` (auto-generated on first launch):

```properties
FogStartsAfterDays=3        # in-game days before first fog
DangerIncreaseDays=2        # how often fog level rises
TorchRadius=10              # protection radius of light sources (blocks)
SafeLightLevel=7            # minimum block-light level to be "safe"
CanHideInsideHouse=true     # solid ceiling overhead = safe
FogDamageEnabled=true       # whether fog deals direct damage
MonsterSpawnEnabled=true    # whether extra mobs spawn during fog
FogDurationSeconds=120      # real-time seconds per fog wave
```

---

## Project Structure

```
src/main/java/com/fogiscoming/
├── FogIsComing.java              Main entrypoint (server)
├── client/
│   ├── FogIsComingClient.java    Client entrypoint
│   ├── hud/
│   │   └── FogHud.java           HUD timer & level display
│   └── renderer/
│       └── FogRenderer.java      Fog colour/density parameters
├── command/
│   └── FogCommand.java           /fog admin command
├── config/
│   └── FogConfig.java            .properties config loader
├── event/
│   └── FogServerEvents.java      Per-tick effects, damage, mob spawn
├── manager/
│   └── FogManager.java           Core state machine (no MC API)
├── mixin/
│   └── BackgroundRendererMixin   Overrides MC fog rendering
└── util/
    └── LightChecker.java         Player safety detection
```

---

## Building

### Requirements
- **JDK 17** (Java 17)
- **Gradle** (wrapper included)
- Internet connection for first Gradle sync

### Steps

```bash
# Clone / open the project folder in IntelliJ IDEA

# Generate IDE run configs
./gradlew genSources

# Run the client to test
./gradlew runClient

# Build the .jar
./gradlew build
# Output: build/libs/fog-is-coming-1.0.0.jar
```

Install the built jar into `.minecraft/mods/` alongside **Fabric API**.

---

## Adding Sounds

Place OGG files at:
```
src/main/resources/assets/fogiscoming/sounds/fog/
├── ambient_wind.ogg
└── warning_rumble.ogg
```
The `sounds.json` is already wired up — just drop the files in.

---

## Roadmap / Ideas
- [ ] Fog particles (custom particle type)
- [ ] Safe-house beacon structure
- [ ] Custom `FogCrystal` item that repels fog temporarily
- [ ] Per-dimension fog cycles
- [ ] Boss event at fog level 7

---

## License
MIT — do whatever you want, attribution appreciated.
