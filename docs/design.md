# Design Notes

## UML Class Diagram

```mermaid
classDiagram
    class Searchable {
        <<interface>>
        +matches(keyword) boolean
    }

    class Person {
        <<abstract>>
        -id String
        -username String
        -passwordHash String
        -displayName String
        -role Role
    }

    class Admin {
        -adminCode String
    }

    class Player {
        -playerId String
        -teamId String
        -level int
        -totalMatches int
        -wins int
        -losses int
        -winRate double
        -heroLoadouts List~PlayerHeroLoadout~
    }

    class PlayerHeroLoadout {
        -hero Hero
        -equipment List~Equipment~
    }

    class Team {
        -teamId String
        -name String
        -memberPlayerIds List~String~
        -totalMatches int
        -wins int
        -losses int
        -winRate double
    }

    class Hero {
        -heroId String
        -name String
        -type HeroType
        -health int
        -attack int
        -defense int
        -difficulty int
        -compatibleEquipmentIds List~String~
    }

    class Equipment {
        -equipmentId String
        -name String
        -type EquipmentType
        -attackBonus int
        -magicBonus int
        -defenseBonus int
        -healthBonus int
        -movementBonus int
        -usageCount int
    }

    class MatchRecord {
        -matchId String
        -matchDate LocalDate
        -teamAId String
        -teamBId String
        -winnerTeamId String
        -result MatchResult
        -playerHeroPickIds Map~String,String~
        -playerTeamIds Map~String,String~
    }

    class GameDataManager {
        -admins Map~String,Admin~
        -players Map~String,Player~
        -teams Map~String,Team~
        -heroes Map~String,Hero~
        -equipment Map~String,Equipment~
        -matchRecords Map~String,MatchRecord~
    }

    class AuthenticationService
    class SearchService
    class RankingService
    class DetailService
    class DisplayService
    class AccessControlService
    class FileStorageService

    class Role {
        <<enumeration>>
        ADMIN
        PLAYER
    }

    class HeroType {
        <<enumeration>>
        TANK
        WARRIOR
        ASSASSIN
        MAGE
        MARKSMAN
        SUPPORT
    }

    class EquipmentType {
        <<enumeration>>
        ATTACK
        MAGIC
        DEFENSE
        MOVEMENT
        JUNGLE
        SUPPORT
    }

    class MatchResult {
        <<enumeration>>
        WIN
        LOSS
        DRAW
        CANCELLED
    }

    Person <|-- Admin
    Person <|-- Player
    Searchable <|.. Player
    Searchable <|.. Team
    Searchable <|.. Hero
    Searchable <|.. Equipment

    Person --> Role
    Player "1" *-- "0..*" PlayerHeroLoadout
    PlayerHeroLoadout "1" --> "1" Hero
    PlayerHeroLoadout "1" o-- "0..*" Equipment
    Team "1" o-- "5..*" Player : member IDs
    Hero "1" --> "0..*" Equipment : compatible IDs
    MatchRecord "1" --> "2" Team : team IDs
    MatchRecord "1" --> "0..*" Player : player-team map
    MatchRecord "1" --> "0..*" Hero : hero picks
    Hero --> HeroType
    Equipment --> EquipmentType
    MatchRecord --> MatchResult

    GameDataManager "1" *-- "0..*" Admin
    GameDataManager "1" *-- "0..*" Player
    GameDataManager "1" *-- "0..*" Team
    GameDataManager "1" *-- "0..*" Hero
    GameDataManager "1" *-- "0..*" Equipment
    GameDataManager "1" *-- "0..*" MatchRecord

    AuthenticationService --> GameDataManager
    SearchService --> GameDataManager
    RankingService --> GameDataManager
    DetailService --> GameDataManager
    DisplayService --> GameDataManager
    AccessControlService --> GameDataManager
    FileStorageService --> GameDataManager
```

The diagram uses composition where the application owns the lifecycle of stored
domain objects through `GameDataManager`. It uses aggregation or labelled
reference relationships where the persisted data stores IDs while services
resolve those IDs into objects for display and validation. The
`PlayerHeroLoadout` class is the key association object that connects one
player's owned hero to that hero's equipment list.

## Menu Coverage

The console has common options for player search, team search, hero search,
player leaderboard, equipment lookup and usage ranking, and match history.
Administrators also get management menus for players, teams, heroes,
equipment, and match records. Players get profile viewing, display-name
editing, and password changes.

## Service Responsibilities

- `SearchService` finds players, teams, heroes, equipment, usage rankings, and
  match-history lists.
- `RankingService` calculates player rankings and custom scores.
- `DetailService` calculates detail-view support values, including team average
  level, top player, opponent team, and match result labels.
- `DisplayService` resolves stored IDs into readable labels and builds display
  descriptions for lists, hero owners, and match picks.
- `AccessControlService` enforces edit permissions and validates administrator
  data changes.
- `AdminDataInput` owns administrator console parsing and entity construction,
  keeping `Main` focused on navigation and workflow coordination.

## Service Boundaries

The application keeps the console, service, model, and persistence concerns
separate.

| Layer | Main Classes | Responsibility |
| --- | --- | --- |
| Console workflow | `Main`, `InputHelper`, `AdminDataInput` | Read user choices, call services, and print results. |
| Domain model | `Person`, `Player`, `Admin`, `Team`, `Hero`, `Equipment`, `MatchRecord`, `PlayerHeroLoadout` | Store business data and protect basic object invariants. |
| Query services | `SearchService`, `RankingService`, `DetailService`, `DisplayService` | Search records, calculate rankings and summaries, resolve IDs, and prepare readable output. |
| Mutation services | `AccessControlService` | Enforce permissions and validate cross-entity changes before data is changed. |
| Persistence | `FileStorageService` | Save and load CSV data, validate stored data, and recover from corrupt or incomplete files. |
| Data registry | `GameDataManager` | Hold all in-memory collections and provide controlled lookup and replacement operations. |

`Main` deliberately does not edit collections directly. Any create, update, or
delete operation goes through `AccessControlService`, while lookup and display
logic goes through the query services. This keeps permission checks and
relationship validation out of the menu code.

## Domain Relationships

### Person, Admin, and Player

`Person` is the abstract parent for authenticated users. `Admin` and `Player`
inherit shared identity, username, password hash, display name, and role
fields. The role is assigned by construction and is not publicly mutable, so a
normal player cannot become an administrator by changing a field.

### Player, Hero, and Equipment

`Player` owns a list of `PlayerHeroLoadout` objects. Each loadout stores one
`Hero` and the `Equipment` list assigned to that hero for that player. This is
more precise than a single shared equipment list on `Player`, because it can
answer both questions required by the specification: which heroes the player
owns, and which equipment belongs to each hero.

### Team and Player

`Team` stores member player IDs rather than embedding mutable `Player` objects.
`GameDataManager`, `DetailService`, and `DisplayService` resolve these IDs when
the application needs member details. This design avoids duplicated player
state and keeps team membership changes centralized in `AccessControlService`.
The service also enforces the requirement that each team must contain at least
five valid players.

### Hero and Equipment

`Hero` stores compatible equipment IDs, and `PlayerHeroLoadout` stores the
actual equipment objects selected for a player's hero. This separates global
compatibility data from a player's selected loadout. Equipment usage counts are
derived from all player loadouts instead of being manually edited, which avoids
stale ranking data.

### MatchRecord Relationships

`MatchRecord` stores team IDs, player-to-hero picks, and player-to-team
assignments for the match. The historical player-team map is necessary because
a player may transfer teams later. Without that map, old match results could be
displayed from the player's current team instead of the team used at match
time.

### Persistence Relationship Choice

The object model uses references where they improve runtime behavior, such as
`PlayerHeroLoadout` containing a `Hero` and equipment list. CSV persistence uses
IDs for most cross-file relationships because IDs are stable, easy to validate,
and avoid recursive serialization problems. `FileStorageService` validates
those IDs during load and rebuilds the runtime relationships.

## Model Invariants

- Identity fields and roles are assigned during construction and do not expose
  public mutation methods.
- Player and team win rates must equal wins divided by total matches.
- Cross-entity changes are performed through `AccessControlService`, which
  maintains team membership, loadout references, and minimum data constraints.

## Detail Output

- Player details include team, level, total matches, win rate, owned heroes, and
  equipped items.
- Team details include total matches, win rate, average member level, top
  player, and member list.
- Hero details include type, health, attack, defense, difficulty, compatible
  equipment, and owning players.
- Match history includes date, opponent, result, hero picks, and the player's
  historical team assignment so later transfers do not alter old results.

## Ranking Formulas

- Player custom score = `winRate * 0.60 + level * 0.25 + totalMatches * 0.15`.
- Equipment usage is recalculated from all player hero loadouts. The ranking
  sorts that derived count from highest to lowest. Equal usage counts share the
  same rank, and the next item continues after the tied positions.

## Persistence

The storage layer saves admins, players, teams, heroes, equipment, and matches
as CSV files. Data is validated before loading and before saving. All files are
written to a staging directory and committed with one directory swap. Corrupt
or incomplete saved data is backed up before default data is restored, and a
failed backup prevents the existing files from being overwritten.

## Requirement Traceability

| Requirement Area | Design Coverage |
| --- | --- |
| Core classes | `Person`, `Player`, `Admin`, `Hero`, `Equipment`, `Team`, and `MatchRecord` are explicit domain classes. |
| Inheritance | `Player` and `Admin` extend abstract `Person`. |
| Encapsulation | Identity, role, and structural fields avoid public setters; changes go through constructors or services. |
| Interface | `Searchable` provides shared search behavior for player, team, hero, and equipment models. |
| Polymorphism | Common menu and service logic can work through `Person` and `Searchable` abstractions. |
| Collections | `ArrayList`, `Map`, and unmodifiable collection views store and expose domain data. |
| Exception handling | Input, permission, validation, and storage failures are handled with controlled messages or domain exceptions. |
| File I/O | `FileStorageService` saves and loads CSV files with validation, backup, and recovery behavior. |
| Enums | `Role`, `HeroType`, `EquipmentType`, and `MatchResult` constrain fixed value sets. |
| Player query | `Main`, `SearchService`, and `DisplayService` show player team, level, win rate, heroes, and hero equipment. |
| Team query | `DetailService` and `DisplayService` provide members, average level, match count, win rate, and top player. |
| Hero query | Hero details include type, base stats, compatible equipment, and owning players. |
| Equipment statistics | Equipment usage is derived from player loadouts and ranked with tied-rank behavior. |
| Match history | Player and team histories support recent-N filtering, result details, win/loss summary, and hero pick rates. |
| Leaderboard | Rankings support win rate, level, match count, custom score, tied ranks, and configurable Top X output. |
| Authentication | `AuthenticationService` verifies PBKDF2 password hashes for admins and players. |
| Authorization | `AccessControlService` enforces administrator-only data management and player self-service boundaries. |
| Data requirements | Default data contains at least three teams, 15 players, 15 heroes, 20 equipment items, and 10 match records. |

## Architecture Risks and Controls

### ID-Based Relationships

Some persisted relationships use IDs rather than embedded objects. This keeps
CSV storage simple and avoids duplicated mutable state, but it creates a risk
of dangling references. The control is centralized validation in
`AccessControlService` and `FileStorageService`, plus display resolution through
`DisplayService`.

### Console Class Size

`Main` still coordinates many workflows because this is a console application.
The main risk is mixed navigation and output logic. The control is that parsing
for administrator entity creation was extracted into `AdminDataInput`, and
calculation/display responsibilities are handled by service classes.

### Persistence Failures

Multi-file CSV persistence can fail between files if each file is replaced one
at a time. The current design writes to a staging directory first and then
commits the directory change, while backing up invalid stored data before
restoring defaults.

### Ranking and Statistic Accuracy

Leaderboard and match statistics depend on derived values. The design avoids
manual editing of derived equipment usage and recalculates rankings and match
summaries from stored player loadouts and match records. Tests cover tied
ranking, Top X limits, recent-N history, summary counts, and hero pick rates.

### Permission Boundary

Menu hiding alone is not treated as security. Administrator mutations and
player self-service changes are checked in `AccessControlService`, so a direct
service call still has to pass role and ownership checks.
