# Project File Map & Ownership

This map lists every tracked file in the repository, its layer, and the team member
who authored it in the git history.

## Game logic / model layer ("backend" equivalent)

These classes contain no `javafx.*` imports and implement the JavaFX-independent
domain model and game rules.

| File | Author |
| --- | --- |
| `Vehicle.java` | Ziad Tarek |
| `Bike.java` | Ahmed Reda |
| `SportsCar.java` | Ahmed Reda |
| `Truck.java` | Ahmed Reda |
| `GridTank.java` | Ahmed Reda |
| `LightInterceptor.java` | Ahmed Reda |
| `Track.java` | Abdoallah Heshame |
| `RoadSegment.java` | Abdoallah Heshame |
| `RectBounds.java` | Abdoallah Heshame |
| `WorldStructure.java` | Abdoallah Heshame |
| `TrackObject.java` | Mohamed Ashraf |
| `Obstacle.java` | Mohamed Ashraf |
| `Boost.java` | Mohamed Ashraf |
| `OilSpill.java` | Mohamed Ashraf |
| `SoundEffects.java` | Mohamed Ashraf |

## UI / frontend layer

| File | Author |
| --- | --- |
| `Launcher.java` | Abdoallah Heshame |
| `RacingGameApp.java` | Abdoallah Heshame |

## Project / assets / docs

| File | Author |
| --- | --- |
| `pom.xml` | Ziad Tarek |
| `.gitignore` | Ziad Tarek |
| `end_of_line.mp3` | Ahmed Reda |
| `README.md` | Ahmed Reda |

## Contribution summary

| Team member | Files (excluding this map) |
| --- | --- |
| Ziad Tarek | 3 (`pom.xml`, `.gitignore`, `Vehicle.java`) |
| Abdoallah Heshame | 6 (`Track.java`, `RoadSegment.java`, `RectBounds.java`, `WorldStructure.java`, `Launcher.java`, `RacingGameApp.java`) |
| Mohamed Ashraf | 5 (`TrackObject.java`, `Obstacle.java`, `Boost.java`, `OilSpill.java`, `SoundEffects.java`) |
| Ahmed Reda | 7 (`Bike.java`, `SportsCar.java`, `Truck.java`, `GridTank.java`, `LightInterceptor.java`, `end_of_line.mp3`, `README.md`) |
