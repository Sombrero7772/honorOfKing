# Test Cases

## Test Environment

- Operating system: Windows
- Java version: Eclipse Temurin JDK 17.0.19
- Compilation: `javac -Xlint:all`
- Test style: executable Java test classes with assertions
- Test data: `DataInitializer.createDefaultData()`

## Detailed Test Cases

### TC-01 - Administrator Login

- **Function:** Authenticate an administrator and return the correct role.
- **Input:** Username `admin`, password `admin123`.
- **Expected Result:** Authentication succeeds and the returned user has the
  `ADMIN` role.
- **Actual Result:** `CoreServicesTest` authenticated the administrator and
  confirmed the `ADMIN` role.
- **Status:** Pass
- **Bug Found:** None.

### TC-02 - Invalid Login

- **Function:** Reject an incorrect password.
- **Input:** Username `admin`, password `wrong`.
- **Expected Result:** Authentication fails and no user is returned.
- **Actual Result:** `CoreServicesTest` returned an empty authentication result;
  `MainMenuTest` displayed `Invalid username or password.`.
- **Status:** Pass
- **Bug Found:** None.

### TC-03 - Player, Team, Hero, and Equipment Search

- **Function:** Search core entities by ID or partial name without case
  sensitivity.
- **Input:** Player `sky`, team `dragon`, hero `ANGELA`, equipment `shadow`.
- **Expected Result:** Return `P001`, `T001`, `H002`, and `E001` respectively.
- **Actual Result:** `SearchServiceTest` returned all four expected records.
- **Status:** Pass
- **Bug Found:** None.

### TC-04 - Player Hero Equipment Relationship

- **Function:** Preserve the heroes owned by a player and the equipment assigned
  to each hero.
- **Input:** Load default player `P001`.
- **Expected Result:** The player has three hero loadouts, and each default
  loadout contains its hero-specific equipment.
- **Actual Result:** `CoreServicesTest` found three loadouts and two equipment
  items in the first loadout; `FileStorageServiceTest` also preserved the
  relationship after saving and loading.
- **Status:** Pass
- **Bug Found:** None. This test verifies the earlier shared-equipment-list
  design defect is fixed.

### TC-05 - Equipment Usage Ranking

- **Function:** Rank equipment using references in player hero loadouts.
- **Input:** Default player loadout data.
- **Expected Result:** Equipment `E020` ranks first with a usage count of `8`.
- **Actual Result:** `SearchServiceTest` returned `E020` first with usage count
  `8`.
- **Status:** Pass
- **Bug Found:** None.

### TC-06 - Player Ranking and Tied Positions

- **Function:** Rank players by level and assign equal ranks to tied scores.
- **Input:** Players `P101` and `P102` at level 20; player `P103` at level 19.
- **Expected Result:** The ranks are `1`, `1`, and `3`.
- **Actual Result:** `RankingServiceTest` produced ranks `1`, `1`, and `3`.
- **Status:** Pass
- **Bug Found:** None.

### TC-07 - Custom Ranking Formula

- **Function:** Calculate the documented custom player score.
- **Input:** Level `20`, total matches `10`, win rate `50.0`.
- **Expected Result:** Custom score is `36.5`.
- **Actual Result:** `RankingServiceTest` calculated `36.5`.
- **Status:** Pass
- **Bug Found:** None.

### TC-08 - Recent N Match History and Statistics

- **Function:** Return limited recent match histories and summarize the selected
  matches.
- **Input:** Player `P001`, team `T001`, and recent-match limits such as `2`,
  `3`, and `100`.
- **Expected Result:** Histories are sorted by descending date, limited to the
  requested count, and oversized limits return all available matches. The menu
  also displays win/loss summary and hero pick rates.
- **Actual Result:** `SearchServiceTest` confirmed ordering and limits;
  `DetailServiceTest` confirmed summary counts and hero pick totals;
  `DisplayServiceTest` confirmed pick-rate formatting; `MainMenuTest`
  confirmed menu output.
- **Status:** Pass
- **Bug Found:** None. This fixes the manual debugging finding that the original
  menu displayed all matches without statistics.

### TC-09 - Administrator Equipment CRUD

- **Function:** Allow an administrator to create, update, and delete equipment.
- **Input:** Create `E900` as `Test Blade`, rename it to `Updated Blade`, then
  delete it.
- **Expected Result:** The record is created, its name changes, and it is then
  removed.
- **Actual Result:** `AccessControlServiceTest` completed all three operations
  and confirmed the final record did not exist.
- **Status:** Pass
- **Bug Found:** None.

### TC-10 - Administrator Match Record CRUD

- **Function:** Allow an administrator to create, update, and delete a valid
  match record.
- **Input:** Match `M900` between `T001` and `T002`, then change the result to
  `DRAW` and delete it.
- **Expected Result:** The match is created, updated to `DRAW`, and removed.
- **Actual Result:** `AccessControlServiceTest` confirmed each operation;
  `MainMenuTest` also completed match creation and deletion through the menu.
- **Status:** Pass
- **Bug Found:** None.

### TC-11 - Player Permission Boundary

- **Function:** Permit a player to edit their own profile but prevent edits to
  another player.
- **Input:** `P001` changes their own display name, then attempts to change
  `P002`.
- **Expected Result:** The self-update succeeds and the cross-account update
  throws `SecurityException`.
- **Actual Result:** `AccessControlServiceTest` observed both expected outcomes.
- **Status:** Pass
- **Bug Found:** None.

### TC-12 - Invalid Team Size

- **Function:** Reject creation of a team with fewer than five players.
- **Input:** Team `T901` containing only player `P001`.
- **Expected Result:** The service throws `IllegalArgumentException`.
- **Actual Result:** `AccessControlServiceTest` rejected the team.
- **Status:** Pass
- **Bug Found:** None. This test covers the earlier insufficient-default-team
  data issue.

### TC-13 - Invalid Win Rate Consistency

- **Function:** Reject a player whose stored win rate conflicts with wins and
  losses.
- **Input:** Ten matches, five wins, five losses, stored win rate `40.0`.
- **Expected Result:** The service throws `IllegalArgumentException`.
- **Actual Result:** `AccessControlServiceTest` and `ModelInvariantTest` both
  rejected the player.
- **Status:** Pass
- **Bug Found:** None.

### TC-14 - File Save and Load Round Trip

- **Function:** Persist all entities and object relationships without losing
  data.
- **Input:** Default data with a player name containing CSV-sensitive
  characters, match hero picks, historical team links, and hero loadouts.
- **Expected Result:** Entity counts, password hashes, names, match references,
  heroes, and equipment remain equal after loading.
- **Actual Result:** `FileStorageServiceTest` confirmed every checked value
  survived the round trip.
- **Status:** Pass
- **Bug Found:** None.

### TC-15 - Corrupt Data Recovery

- **Function:** Recover safely when saved CSV data is invalid.
- **Input:** Replace `players.csv` with the invalid content `invalid`, then
  start the application.
- **Expected Result:** The application reports the error, backs up the corrupt
  directory, restores default data, and retains 15 players.
- **Actual Result:** `PersistenceMenuTest` observed both messages and loaded 15
  recovered players.
- **Status:** Pass
- **Bug Found:** None.

### TC-16 - Configurable Top X Leaderboard

- **Function:** Limit player leaderboard output to a user-specified Top X count
  while preserving tied-rank behavior.
- **Input:** Ranking mode `Win rate` with X = `5`; service-level checks for
  oversized and invalid limits.
- **Expected Result:** The menu displays only the requested number of ranked
  players, oversized limits return all available players, invalid limits are
  rejected, and tied ranks keep their original rank numbers.
- **Actual Result:** `RankingServiceTest` confirmed valid, oversized, invalid,
  and tied-rank limit behavior; `MainMenuTest` confirmed `Top 5 players:`
  appears in menu output.
- **Status:** Pass
- **Bug Found:** None. This fixes the manual debugging finding that the original
  leaderboard always displayed all players.

## Automated Test Class Index

- `CoreServicesTest`: password hashing, authentication, searchable models, and
  player hero loadouts.
- `SearchServiceTest`: entity search, equipment usage ranking, match-history
  ordering, and recent-N limits.
- `DetailServiceTest`: team averages, top player, opponents, match results, and
  match-history summaries.
- `DisplayServiceTest`: readable labels, fallbacks, hero owners, loadouts, and
  match picks, and hero pick-rate formatting.
- `RankingServiceTest`: four ranking modes, Top X limits, tied ranks, and
  custom score.
- `InputHelperTest`: invalid console input and retry behavior.
- `AccessControlServiceTest`: permissions, CRUD, references, team size, and
  statistical validation.
- `FileStorageServiceTest`: CSV round trip, corrupt data, invalid relationships,
  write failure, and backup.
- `MainMenuTest`: administrator and player workflows, management menus, detail
  output, and failed login.
- `PersistenceMenuTest`: initial save, immediate profile persistence, and
  corrupt-data recovery.
- `ModelInvariantTest`: immutable identity fields and win-rate consistency.

## Verification Summary

- Verification date: June 17, 2026
- Compilation result: Pass, with no compiler errors or warnings
- Automated test result: Pass, 11 of 11 test classes
- Test failures: None
- Runtime exceptions: None
