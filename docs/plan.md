# Project Goal

Build a console-based Java information management system for Honor of Kings.
The system supports role-based login, player and team search, hero and
equipment lookup, recent match history, leaderboards, administrator data
management, and CSV persistence.

# Requirement Analysis

1. Player lookup: search by player ID or name and display team, level, win rate,
   owned heroes, and equipment for each hero.
2. Team overview: search by team ID or name and display members, average level,
   total matches, win rate, and top player.
3. Hero details: show hero type, stats, compatible equipment, and players who
   own the hero.
4. Equipment statistics: rank equipment by derived usage count.
5. Match history: show recent N matches for a player or team with opponent,
   date, result, hero picks, win/loss summary, and hero pick rates.
6. Leaderboard: rank players by win rate, level, match count, or custom score
   with tie handling and Top X output.
7. Data management: administrator users manage players, teams, heroes,
   equipment, and match records; players can only edit their own profile fields.
8. Authentication: username/password login with Admin and Player roles.

# Java Concepts Used

1. Inheritance: `Player` and `Admin` extend `Person`.
2. Encapsulation: identity, role, and relationship fields are protected from
   arbitrary public mutation.
3. Interface: `Searchable` is used by players, heroes, equipment, and teams for
   query matching.
4. Polymorphism: `Person` references hold either admin or player objects.
5. Collections: `Map` and `List` organize users, teams, loadouts, matches, and
   persistence records.
6. Exception handling: invalid input, validation errors, permission failures,
   and file errors are handled gracefully.
7. File I/O: CSV save and load methods persist the system data.
8. Enums: `Role`, `HeroType`, `EquipmentType`, and `MatchResult` define fixed
   categories.

# Class Design

1. `Person`: abstract base class for all users.
2. `Player`: stores player stats, team membership, and per-hero loadouts.
3. `Admin`: privileged user for data management.
4. `PlayerHeroLoadout`: connects one player-owned hero with that hero's
   equipment list.
5. `Hero`: stores hero stats and compatible equipment.
6. `Equipment`: stores equipment stats and derived usage count.
7. `Team`: stores team name, member player IDs, and team statistics.
8. `MatchRecord`: stores match metadata, participant hero picks, and historical
   player-team assignments.
9. `GameDataManager`: central in-memory data registry.
10. `AuthenticationService`: validates logins.
11. `SearchService`: handles lookup and match-history lists.
12. `RankingService`: computes player rankings.
13. `DetailService`: calculates team and match-history details.
14. `DisplayService`: resolves IDs into readable names.
15. `AccessControlService`: enforces permissions and data validation.
16. `FileStorageService`: saves and loads CSV data.

# UML Draft

The final UML class diagram is maintained in `docs/design.md`. It shows the
`Person` inheritance hierarchy, `Searchable` interface implementations,
`PlayerHeroLoadout`, model relationships, enums, `GameDataManager`, and service
dependencies.

# Data Design

1. Initial dataset includes at least 3 teams, 15 players, 15 heroes, 20
   equipment items, and 10 match records.
2. Every default team has at least 5 players.
3. Each default player has hero loadouts that connect heroes and equipment.
4. Match records include historical player-team assignments so later transfers
   do not change old results.
5. Persistent storage uses CSV flat files in the configured data directory.

# AI Usage Plan

1. Architect Agent: requirement breakdown, class relationships, UML, service
   boundaries, and final traceability.
2. Implementation Agent: model completion, data initialization, services,
   menus, permissions, persistence, match history, and leaderboard behavior.
3. Testing/Reviewer Agent: review findings, bug discovery, test execution, and
   test-case documentation.
4. Refactor Agent: focused code-quality improvements without changing behavior.
5. Documentation Agent: README, prompt records, agent log, reflection, and final
   plan updates.

# Prompt Strategy

1. Ask for small focused tasks instead of requesting the whole program at once.
2. Require plan-before-code for risky relationship changes.
3. Verify every AI suggestion against the requirement document and actual test
   results.
4. Record important prompts, AI response summaries, human decisions, and related
   commits in `ai/prompts.md`.

# Development Timeline

1. Set up plan and initial documents.
2. Build class skeletons and model fields.
3. Add default data and data manager.
4. Implement search, ranking, login, and menu flow.
5. Add permissions and CSV persistence.
6. Review the project against requirements.
7. Fix player-hero-equipment relationships and default team data.
8. Resolve high-priority consistency and persistence findings.
9. Refactor low-risk code-quality issues.
10. Perform manual debugging and prioritize final defects.
11. Complete recent-N match history and configurable Top X leaderboard.
12. Finish architecture, AI evidence, testing, and final delivery documents.

# Testing Plan

1. Validate each search function with valid and invalid input.
2. Verify ranking output, Top X limits, and tie handling.
3. Confirm login permissions for admin and player roles.
4. Check player hero loadouts and equipment display.
5. Check recent-N match history, win/loss summary, and hero pick rates.
6. Verify administrator CRUD operations.
7. Check file save, load, corrupt-data recovery, and backup behavior.
8. Ensure invalid console input does not crash the program.
9. Run all automated Java test classes before final submission.

# Risk Analysis

1. Risk: class design becomes too procedural. Mitigation: keep domain logic and
   validation in model and service classes.
2. Risk: file parsing bugs. Mitigation: use strict CSV validation and recover
   from corrupt or incomplete saved data.
3. Risk: stale cross-entity references. Mitigation: centralize create, update,
   delete, and persistence validation.
4. Risk: AI output may be wrong or incomplete. Mitigation: review each change,
   run tests, and keep human decision records.
5. Risk: commit history looks artificial. Mitigation: use staged commits for
   planning, implementation, review, fixes, manual debugging, and documentation.

# Final Reflection

The project followed the planned sequence from requirements to architecture,
models, data, services, menus, permissions, persistence, testing, fixes, manual
debugging, and documentation. The most important design correction was replacing
a flat player equipment list with `PlayerHeroLoadout`, which made the
Player-Hero-Equipment relationship clear and more object-oriented.

Manual debugging later exposed three remaining feature gaps: recent-N match
history, match-history statistics, and configurable Top X leaderboards. Those
were implemented and covered by automated tests. The project now demonstrates
the required Java concepts, includes AI and human decision evidence, and also
documents CSV persistence as a completed extra-credit feature.
