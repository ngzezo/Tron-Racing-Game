# TRON: LEGACY — The Grid (TronRacingGame 2.0-PRO)

A local two-player JavaFX racing game inspired by *TRON: Evolution*, *TRON RUN/r* and the
*TRON: Legacy* SolarOS interface. Race light cycles and vehicles across six neon Grid
sectors, dodge hazards, grab power-ups and out-drive a friend on the same keyboard.

## Requirements

- JDK 17+
- Maven 3.x (dependencies are downloaded automatically)
- JavaFX 21 is pulled in through Maven; no separate JavaFX SDK install is needed.

## Running the game

```bash
# Via the JavaFX Maven plugin
mvn javafx:run

# Or through the Launcher main class
mvn compile exec:java
```

The background soundtrack `end_of_line.mp3` is loaded from the project root. You can also load
another MP3/WAV from the in-game Console screen.

## Controls

| Action         | Player 1 (Team Blue) | Player 2 (Team Orange) |
| -------------- | -------------------- | ---------------------- |
| Accelerate     | `W`                  | `Up Arrow`             |
| Brake / Reverse| `S`                  | `Down Arrow`           |
| Steer Left     | `A`                  | `Left Arrow`           |
| Steer Right    | `D`                  | `Right Arrow`          |
| Pause / Menu   | `Esc`                | `Esc`                  |
| Fullscreen     | `F11`                | `F11`                  |

## Gameplay

- **Six Grid sectors** with unique layouts, colour palettes and obstacle styles:
  Encom Mainframe Circuit, End of Line Club Arena, Rinzler Disc Coliseum,
  Sea of Simulation, Solar Sailer Conduit and The Outlands Portal.
- **Five vehicles** with distinct stats and special effects:
  Bike, Sports Car, Truck, Grid Tank and Light Interceptor.
- **Track objects** that appear, vanish and relocate around the circuit:
  - Derezzed Identity Disc Mines — slow you down and cost Grid Points.
  - Light Surge Nodes — timed speed boosts and bonus points.
  - Oil Barrels — splash a large oil slick behind your vehicle; it traps the
    opponent in a fishtail spin-out while leaving you immune.
- **Race features**: countdown start lights with false-start penalties,
  checkpoints, configurable lap count, mass-based ramming between players,
  best-lap timing, live HUD telemetry, pause overlay and winner screen.
- **Console settings**: music volume/mute, SFX volume, game speed multiplier,
  light-ribbon trail length, screen shake, arena selection and custom music.
- **Procedural audio**: retro Tron-style sound effects are synthesised in memory
  with no external sound assets.

## Project layout

```
pom.xml                              Maven build and JavaFX configuration
end_of_line.mp3                      Background soundtrack
src/main/java/racinggame/
  Launcher.java                      Application entry point
  RacingGameApp.java                 JavaFX UI, rendering and race loop
  Vehicle.java                       Abstract vehicle physics/state model
  Bike.java, SportsCar.java,
  Truck.java, GridTank.java,
  LightInterceptor.java              Playable vehicle roster
  Track.java                         Six sector definitions and collision bounds
  RoadSegment.java                   Road geometry helper
  RectBounds.java                    Pure-Java rectangle bounds
  WorldStructure.java                Tron landmark data model
  TrackObject.java                   Abstract track object lifecycle
  Obstacle.java, Boost.java,
  OilSpill.java                      Polymorphic hazards and power-ups
  SoundEffects.java                  Procedural SFX synthesizer
```
