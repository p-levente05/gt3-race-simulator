# UML-osztálydiagramok

A diagramok a GT3 Race Simulator v0.2.0 forráskódját mutatják.
A Java standard könyvtári típusai külön osztályként nem szerepelnek.
A konstruktorok és az egyszerű getterek egy részét az áttekinthetőség
érdekében elhagytuk.

## Jelölések

- `+`: publikus tag.
- `-`: privát tag.
- A metódus végén `$`: statikus metódus.
- Folytonos nyíl: objektumhivatkozás.
- Szaggatott nyíl: használati vagy létrehozási függőség.
- Üres háromszögű szaggatott nyíl: interfész megvalósítása.
- Kitöltött rombusz: kompozíció.
- `1`: pontosan egy objektum.
- `0..*`: nulla vagy több objektum.

## 1. Adatmodell

```mermaid
classDiagram
direction TB

class Driver {
    -String name
    -int skill
    -int aggression
    +Driver(String name, int skill, int aggression)
    +getName() String
    +getSkill() int
    +getAggression() int
}

class Car {
    -String model
    -int pace
    -int reliability
    +Car(String model, int pace, int reliability)
    +getModel() String
    +getPace() int
    +getReliability() int
}

class Team {
    -String name
    -Driver driver
    -Car car
    +Team(String name, Driver driver, Car car)
    +getName() String
    +getDriver() Driver
    +getCar() Car
}

class Track {
    -String name
    -double baseLapTime
    -double rainProbability
    +Track(String name, double baseLapTime, double rainProbability)
    +getName() String
    +getBaseLapTime() double
    +getRainProbability() double
}

class RaceEntry {
    -Team team
    -double totalTime
    -int completedLaps
    -double damagePenalty
    -boolean retired
    +RaceEntry(Team team)
    +completeLap(double lapTime) void
    +addTimePenalty(double seconds) void
    +addDamage(double secondsPerLap) void
    +retire() void
    -ensureActive() void
    -validatePenalty(double seconds) void
    +getTeam() Team
    +getTotalTime() double
    +getCompletedLaps() int
    +getDamagePenalty() double
    +isRetired() boolean
}

Team "0..*" --> "1" Driver : driver
Team "0..*" --> "1" Car : car
RaceEntry "0..*" --> "1" Team : team
```

Minden csapat pontosan egy versenyzőre és egy autóra hivatkozik.
A konstruktorok nem tiltják ugyanazon versenyző vagy autó több
csapathoz rendelését, ezért a fordított multiplicitás `0..*`.

Egy nevezés pontosan egy csapathoz tartozik. Egy csapathoz több
futam során több nevezés is készülhet.

A `Track` adatait a szimulátor paraméterként kapja meg;
a pálya nem tárol hivatkozást a nevezésekre.

A `Driver`, `Car`, `Team` és `Track` összes mezője `final`.
A `RaceEntry` mezői közül a `team` szintén `final`.

## 2. Alkalmazásindítás és objektumok létrehozása

```mermaid
classDiagram
direction TB

class Main {
    +main(String[] args) void$
}

class RaceApplication {
    +run() void
    -printRaceInfo(Track track, int laps, boolean wetWeather) void
    -printEvents(List~String~ events) void
    -printResults(List~RaceEntry~ results) void
    -findWinner(List~RaceEntry~ results) RaceEntry
}

class TeamFactory {
    -TeamFactory()
    +createTeams() List~Team~$
}

class TrackFactory {
    -TrackFactory()
    +createTracks() List~Track~$
}

class Team
class Driver
class Car
class Track
class RaceSimulator
class LapTimeStrategy {
    <<interface>>
}
class DryLapTimeStrategy
class WetLapTimeStrategy
class RaceEntry

Main ..> RaceApplication : létrehozza és elindítja
RaceApplication ..> TeamFactory : csapatokat kér
RaceApplication ..> TrackFactory : pályákat kér
RaceApplication ..> Track : pályát sorsol
RaceApplication ..> RaceSimulator : létrehozza és meghívja
RaceApplication ..> LapTimeStrategy : stratégiát választ
RaceApplication ..> DryLapTimeStrategy : létrehozhatja
RaceApplication ..> WetLapTimeStrategy : létrehozhatja
RaceApplication ..> RaceEntry : eredményeket megjelenít

TeamFactory ..> Team : létrehozza
TeamFactory ..> Driver : létrehozza
TeamFactory ..> Car : létrehozza
TrackFactory ..> Track : létrehozza
```

A `Main` csak elindítja a `RaceApplication` működését.

A `RaceApplication` lekéri a csapatokat és pályákat, véletlenszerűen
kiválaszt egy pályát, majd annak esővalószínűsége alapján időjárást sorsol.
Kiválasztja a köridőszámítási stratégiát, elindítja a szimulációt,
és megjeleníti az eredményeket.

A `TeamFactory` és a `TrackFactory` végleges (`final`) segédosztályok,
privát konstruktorral és statikus létrehozó metódussal.
Önmagukban nem a GoF Factory Method minta megvalósításai;
a projekt fő tervezési mintája a Strategy.

## 3. Szimuláció, balesetek és a Strategy minta

```mermaid
classDiagram
direction TB

class RaceSimulator {
    -Random random
    -IncidentService incidentService
    -List~String~ events
    +RaceSimulator(Random random)
    +simulate(List~Team~ teams, Track track, int laps, LapTimeStrategy strategy, boolean wetWeather) List~RaceEntry~
    -checkCollisions(List~RaceEntry~ entries, int lap, boolean wetWeather) void
    -randomSeverity() IncidentSeverity
    +getEvents() List~String~
}

class IncidentService {
    -Random random
    +IncidentService(Random random)
    +applyIncident(RaceEntry entry, IncidentSeverity severity) String
}

class IncidentSeverity {
    <<enumeration>>
    MINOR
    MAJOR
    TERMINAL
}

class LapTimeStrategy {
    <<interface>>
    +calculateLapTime(Team team, Track track, Random random) double
}

class DryLapTimeStrategy {
    +calculateLapTime(Team team, Track track, Random random) double
}

class WetLapTimeStrategy {
    +calculateLapTime(Team team, Track track, Random random) double
}

class Team
class Track
class RaceEntry

LapTimeStrategy <|.. DryLapTimeStrategy
LapTimeStrategy <|.. WetLapTimeStrategy

RaceSimulator "1" *-- "1" IncidentService : incidentService
RaceSimulator ..> LapTimeStrategy : köridőt számíttat
RaceSimulator ..> Team : nevezéseket készít belőlük
RaceSimulator ..> Track : pályaadatokat használ
RaceSimulator ..> RaceEntry : létrehozza és kezeli
RaceSimulator ..> IncidentSeverity : súlyosságot sorsol

IncidentService ..> RaceEntry : állapotát módosítja
IncidentService ..> IncidentSeverity : következményt választ

LapTimeStrategy ..> Team : paraméter
LapTimeStrategy ..> Track : paraméter
```

A `RaceSimulator` a konstruktorában saját `IncidentService` példányt
hoz létre, amelyet privát, `final` mezőben tárol. Ezt kompozíció jelöli.
A `random` és az `events` mező szintén `final`.

A nevezések listája a `simulate()` lokális változója,
ezért a `RaceSimulator` és a `RaceEntry` közötti kapcsolatot
függőségként ábrázoljuk.

### A Strategy minta résztvevői

| Szerep | Típus |
|---|---|
| Közös stratégia-interfész | `LapTimeStrategy` |
| Száraz köridőszámítás | `DryLapTimeStrategy` |
| Esős köridőszámítás | `WetLapTimeStrategy` |
| A stratégiát használó kontextus | `RaceSimulator` |
| A megfelelő stratégiát kiválasztó osztály | `RaceApplication` |

A két konkrét stratégia ugyanazt az interfészt valósítja meg,
de eltérően számítja a köridőt.

A `RaceSimulator` a kapott stratégiát az interfészen keresztül hívja.
Új köridőszámítás bevezetésekor a futamot lebonyolító ciklust
nem szükséges módosítani.