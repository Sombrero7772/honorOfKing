# Project Goal
Build a console-based Java information management system for Honor of Kings that supports role-based login, player and team search, hero and equipment lookup, match history, leaderboards, and data management for admins.

# Requirement Analysis
- Player lookup: search by player ID or name and display team, level, win rate, owned heroes, and equipped items.
- Team overview: search by team ID or name and display members, average level, total matches, win rate, and top player.
- Hero details: show hero type, stats, compatible equipment, and players who own the hero.
- Equipment statistics: rank equipment by usage count and explain the formula in documentation.
- Match history: show recent matches for a player or team with opponent, date, result, and hero picks.
- Leaderboard: rank players by win rate, level, match count, or custom score with tie handling.
- Data management: admin users manage players, teams, heroes, equipment, and
  match records; players can only edit their own profile fields.
- Authentication: simple username/password login with Admin and Player roles.

# Java Concepts Used
- Inheritance: `Player` and `Admin` extend `Person`.
- Interfaces: `Searchable` is used by players, heroes, and teams for query matching.
- Polymorphism: `Person` references hold either admin or player objects.
- Collections: `Map`, `List`, and `Set`-style data structures organize the dataset.
- Exception handling: invalid input and file errors are handled gracefully.
- File I/O: CSV-style save and load methods persist the system data.
- Enums: `Role`, `HeroType`, `EquipmentType`, and `MatchResult` define fixed categories.

# Class Design
- `Person`: abstract base class for all users.
- `Player`: owns heroes, loadouts, team membership, level, and win rate.
- `Admin`: privileged user for data management.
- `Hero`: stores hero stats and compatible equipment.
- `Equipment`: stores equipment stats and type.
- `Team`: stores team name and member player IDs.
- `MatchRecord`: stores match metadata and participant hero picks.
- `GameDataManager`: central in-memory store and search helper.
- `AuthenticationService`: validates logins.
- `SearchService`: handles lookup and history display.
- `RankingService`: computes rankings and leaderboards.
- `FileStorageService`: saves and loads CSV-style data.
- `DataInitializer`: creates the default sample dataset.
- `InputHelper`: handles safe console input.

# UML Draft
Text draft:

`Person` <- `Admin`
`Person` <- `Player`
`Player` -> `Team`
`Player` -> `Hero`
`Hero` -> `Equipment`
`Team` -> `Player`
`MatchRecord` -> `Player`
`MatchRecord` -> `Hero`
`GameDataManager` aggregates all model classes

# Data Design
- Initial dataset includes at least 3 teams, 15 players, 15 heroes,
  20 equipment items, and 10 match records. Every team has at least 5 players.
- Default data is created in code first.
- Persistent storage uses CSV-style flat files in the `data/` folder.

# AI Usage Plan
- Architect Agent: class design, responsibilities, and module boundaries.
- Implementation Agent: selected methods, parsing logic, ranking logic, and menu support.
- Testing/Reviewer Agent: bug-finding, boundary cases, and code review.

# Prompt Strategy
- Ask for small, focused tasks instead of requesting the whole program at once.
- Verify every AI suggestion against the requirement document.
- Keep prompts and responses recorded in `ai/prompts.md`.

# Development Timeline
1. Set up project skeleton and documents.
2. Implement core models and sample dataset.
3. Implement search, ranking, login, and menu flow.
4. Add persistence and admin/player actions.
5. Test, review, document, and finalize Git evidence.

# Testing Plan
- Validate each search function with valid and invalid input.
- Verify ranking output and tie handling.
- Confirm login permissions for admin and player roles.
- Check file save and load behavior.
- Ensure invalid console input does not crash the program.

# Risk Analysis
- Risk: class design becomes too procedural. Mitigation: keep domain logic in model/service classes.
- Risk: file parsing bugs. Mitigation: use simple flat-file formats and strict parsing.
- Risk: AI output may be wrong or incomplete. Mitigation: verify every suggestion manually.
- Risk: deadline pressure. Mitigation: build in small milestones and commit often.

# Final Reflection Placeholder
To be completed after implementation and testing.
