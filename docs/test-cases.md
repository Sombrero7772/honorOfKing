# Test Cases

## Current Automated Test Classes

- `CoreServicesTest`: password hashing, authentication, and searchable model
  behavior.
- `SearchServiceTest`: player, team, hero, and equipment search; equipment usage
  ranking; player and team match-history ordering.
- `DetailServiceTest`: team average level, top player, player match-team
  resolution, opponent lookup, and win/loss labels.
- `DisplayServiceTest`: entity labels, unknown and blank fallbacks, empty lists,
  hero owner ordering, and match-pick descriptions.
- `RankingServiceTest`: win-rate, level, match-count, custom-score ranking, and
  tied ranks.
- `InputHelperTest`: invalid input retry behavior.
- `AccessControlServiceTest`: administrator CRUD permissions, player self-edit
  permissions, denied access, reference validation, and invalid percentage
  rejection.
- `FileStorageServiceTest`: CSV round trip, missing data, corrupt data, write
  failure, and backup behavior.
- `MainMenuTest`: player menu flow, profile update, requirement-detail menu
  output, administrator menu flow, administrator equipment creation, and failed
  login handling.
- `PersistenceMenuTest`: first-start default persistence, saved profile changes,
  and corrupt data recovery.

## AI Review Additions

- Player lookup should display team, level, matches, win rate, owned heroes, and
  equipped items.
- Team lookup should display match count, win rate, average level, top player,
  and members.
- Hero lookup should display type, stats, compatible equipment, and owning
  players.
- Equipment menu should support blank-query usage ranking and keyword lookup.
- Match-history menu should support player and team history, sorted by recent
  match date, with opponent, result, and hero-pick details.
- Access-control validation should reject `NaN` and infinite win-rate values.

## Verification Status

The test files were updated during AI Review, but they were not executed in this
environment because no Java runtime was available. Run all test `main` classes
with a local JDK before final submission.
