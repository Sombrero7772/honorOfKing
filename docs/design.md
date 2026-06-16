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
